package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessageEntity
import com.example.ui.components.SeraphColors
import com.example.ui.components.glassmorphicCard
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AssistantScreen(
    viewModel: AppViewModel,
    isDark: Boolean
) {
    val messages by viewModel.chatMessages.collectAsState()
    val isRobotTyping by viewModel.isRobotTyping.collectAsState()
    val settingsState by viewModel.settings.collectAsState()

    var textInput by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Scroll to latest message on change
    LaunchedEffect(messages.size, isRobotTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // --- 1. ROBOT AVATAR BANNER ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphicCard(isDark),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color(0x333B82F6) else Color(0xFFDBEAFE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = "Séraphin Avatar",
                            tint = SeraphColors.ElectricBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Robot Séraphin AI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (isDark) Color.White else SeraphColors.DeepBlueBackground
                        )
                        Text(
                            text = if (isRobotTyping) "Séraphin réfléchit..." else "Prêt à vous aider",
                            fontSize = 11.sp,
                            color = if (isRobotTyping) SeraphColors.PurpleGlow else Color.Gray,
                            fontWeight = if (isRobotTyping) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                // Header tools (vocal toggle speaker, clear chat)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val speakActive = settingsState?.speakRobotResponse ?: true
                    IconButton(
                        onClick = {
                            viewModel.updateSettings(
                                darkTheme = settingsState?.darkTheme ?: true,
                                speakRobot = !speakActive,
                                dynamicColor = settingsState?.dynamicColor ?: false,
                                firebaseEnabled = settingsState?.firebaseEnabled ?: false,
                                firebaseConfigMock = settingsState?.firebaseConfigMock ?: ""
                            )
                        },
                        modifier = Modifier.testTag("speaker_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (speakActive) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Vocal Speak On/Off",
                            tint = if (speakActive) SeraphColors.PurpleGlow else Color.Gray
                        )
                    }

                    IconButton(
                        onClick = { viewModel.clearChatHistory() }
                    ) {
                        Icon(Icons.Default.DeleteOutline, "Clear Chat", tint = Color.Gray)
                    }
                }
            }
        }

        // --- 2. CHAT SCROLL WINDOW ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            if (messages.isEmpty()) {
                // Friendly AI Welcome Tip
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.AlternateEmail,
                        contentDescription = "Séraphin Welcome",
                        tint = SeraphColors.ElectricBlue.copy(alpha = 0.3f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Parlez avec Séraphin AI !",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.LightGray else Color.DarkGray
                    )
                    Text(
                        text = "Exemples de commandes :\n• \"Rappelle-moi de prendre mon sirop dans 5 minutes\"\n• \"Créer la tâche réviser la chimie\"\n• \"Touche le bouton hydratation pour rajouter de l'eau\"",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
                        lineHeight = 18.sp
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { msg ->
                        ChatBubbleWidget(msg, isDark)
                    }
                    if (isRobotTyping) {
                        item {
                            TypingIndicatorWidget(isDark)
                        }
                    }
                }
            }
        }

        // --- 3. INPUT ZONE WITH CONTROLS (Microphone & Speak Input) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .glassmorphicCard(isDark),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Microphone STT Voice command Simulator button
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDark) Color(0x33EC4899) else Color(0xFFFCE7F3)
                        )
                        .clickable {
                            // Speech to Text Simulation: fills with a random French task/reminder order
                            val voiceMockPhrases = listOf(
                                "Rappelle-moi de prendre mes vitamines dans 15 minutes",
                                "Créer la tâche réviser les examens d'informatique",
                                "Séraphin, rajoute-moi un verre d'eau",
                                "Rappelle-moi d'aller courir ce soir à 18h",
                                "Planifier mon planning de révisions demain"
                            )
                            textInput = voiceMockPhrases.random()
                            viewModel.speak("Commande vocale reçue")
                        }
                        .testTag("mic_voice_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Voice Dictation",
                        tint = SeraphColors.SoftPink,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(Modifier.width(8.dp))

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Écrivez à Séraphin...", fontSize = 14.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_text"),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SeraphColors.ElectricBlue,
                        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
                    ),
                    singleLine = true
                )

                Spacer(Modifier.width(8.dp))

                // Send button
                IconButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            viewModel.sendMessageToAssistant(textInput)
                            textInput = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(SeraphColors.ElectricBlue)
                        .testTag("chat_send_btn"),
                    colors = IconButtonDefaults.iconButtonColors(contentColor = Color.White)
                ) {
                    Icon(Icons.Default.Send, "Send chat", modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun ChatBubbleWidget(msg: ChatMessageEntity, isDark: Boolean) {
    val isMsgRobot = msg.isFromRobot
    val chatAlign = if (isMsgRobot) Alignment.CenterStart else Alignment.CenterEnd
    val bubbleBg = if (isMsgRobot) {
        if (isDark) Color(0xFF334155) else Color(0xFFE2E8F0)
    } else {
        SeraphColors.ElectricBlue
    }
    val textColor = if (isMsgRobot) {
        if (isDark) Color.White else Color.Black
    } else {
        Color.White
    }

    val bubbleShape = if (isMsgRobot) {
        RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 20.dp, topStart = 20.dp, topEnd = 20.dp)
    } else {
        RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 4.dp, topStart = 20.dp, topEnd = 20.dp)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(if (isMsgRobot) "msg_robot" else "msg_user")
    ) {
        Column(
            modifier = Modifier
                .align(chatAlign)
                .widthIn(max = 280.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(bubbleShape)
                    .background(bubbleBg)
                    .padding(12.dp)
            ) {
                Text(
                    text = msg.message,
                    color = textColor,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
            Text(
                text = SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date(msg.timestamp)),
                fontSize = 9.sp,
                color = Color.Gray,
                modifier = Modifier
                    .align(if (isMsgRobot) Alignment.Start else Alignment.End)
                    .padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun TypingIndicatorWidget(isDark: Boolean) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 20.dp, topStart = 20.dp, topEnd = 20.dp))
                .background(if (isDark) Color(0xFF1E293B) else Color(0xFFEFF6FF))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.SmartToy, "Séraphin is typing", tint = SeraphColors.PurpleGlow, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("Séraphin réfléchit...", fontSize = 12.sp, color = SeraphColors.PurpleGlow, fontWeight = FontWeight.SemiBold)
        }
    }
}
