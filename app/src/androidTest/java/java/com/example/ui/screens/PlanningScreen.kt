package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.data.ReminderEntity
import com.example.ui.components.SeraphColors
import com.example.ui.components.glassmorphicCard
import com.example.viewmodel.AppViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PlanningScreen(
    viewModel: AppViewModel,
    isDark: Boolean
) {
    val remindersState by viewModel.reminders.collectAsState()

    var showAddReminderDialog by remember { mutableStateOf(false) }

    // New reminder fields
    var remTitle by remember { mutableStateOf("") }
    var remCategory by remember { mutableStateOf("Rappel") }
    var remPriority by remember { mutableStateOf("Moyenne") }
    var remRecurrence by remember { mutableStateOf("Aucune") }
    
    // GPS Geofence fields
    var remIsGeolocated by remember { mutableStateOf(false) }
    var remAddress by remember { mutableStateOf("Bibliothèque Centre") }
    var remLatitude by remember { mutableStateOf(48.8566) }
    var remLongitude by remember { mutableStateOf(2.3522) }

    // --- POMODORO TIMER LOCAL STATE ---
    var pTimeRemaining by remember { mutableStateOf(25 * 60) } // 25 minutes
    var pIsRunning by remember { mutableStateOf(false) }

    LaunchedEffect(pIsRunning, pTimeRemaining) {
        if (pIsRunning && pTimeRemaining > 0) {
            delay(1000)
            pTimeRemaining -= 1
            if (pTimeRemaining == 0) {
                pIsRunning = false
                viewModel.logPomodoroFinished()
                pTimeRemaining = 25 * 60 // reset
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. POMODORO CONCENTRATION TIMER WIDGET ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphicCard(isDark)
                    .testTag("pomodoro_card"),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.HourglassEmpty, "Timer", tint = SeraphColors.SoftPink)
                            Spacer(Modifier.width(8.dp))
                            Text("Minuteur Pomodoro (Études)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(SeraphColors.SoftPink.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Focus 25 min", color = SeraphColors.SoftPink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Big Countdown text
                    val minutes = pTimeRemaining / 60
                    val seconds = pTimeRemaining % 60
                    Text(
                        text = String.format("%02d:%02d", minutes, seconds),
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        color = if (isDark) Color.White else SeraphColors.DeepBlueBackground,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Play/Pause button
                        Button(
                            onClick = { pIsRunning = !pIsRunning },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (pIsRunning) Color.Gray else SeraphColors.SoftPink
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("pomodoro_start_pause")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(if (pIsRunning) Icons.Default.Pause else Icons.Default.PlayArrow, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (pIsRunning) "Pause" else "Démarrer", fontSize = 13.sp)
                            }
                        }

                        // Reset button
                        Button(
                            onClick = {
                                pIsRunning = false
                                pTimeRemaining = 25 * 60
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Réinitialiser", color = if (isDark) Color.White else Color.Black, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // --- 2. ACTIVE REMINDERS SECTION ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Rappels et Alertes",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = if (isDark) Color.White else SeraphColors.DeepBlueBackground
                    )
                    Text(
                        text = "Santé, Révisions et Position GPS",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Button(
                    onClick = { showAddReminderDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SeraphColors.PurpleGlow),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_reminder_trigger")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Créer", fontSize = 12.sp)
                    }
                }
            }
        }

        if (remindersState.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.AlarmOff,
                            contentDescription = "No alerts",
                            tint = Color.Gray.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Aucun rappel actif configuré.", color = Color.Gray, fontSize = 13.sp)
                        Text("Demandez à Séraphin de le faire par commande vocale !", color = Color.Gray.copy(alpha = 0.8f), fontSize = 11.sp)
                    }
                }
            }
        } else {
            items(remindersState) { rem ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reminder_item_${rem.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF1E293B) else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            // Category Icon
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (rem.category) {
                                            "Médicaments" -> Color(0xFFFEE2E2)
                                            "Hydratation" -> Color(0xFFDBEAFE)
                                            "Révision" -> Color(0xFFF3E8FF)
                                            else -> Color(0xFFFEF3C7)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (rem.category) {
                                        "Médicaments" -> Icons.Default.MedicalServices
                                        "Hydratation" -> Icons.Default.WaterDrop
                                        "Révision" -> Icons.Default.MenuBook
                                        else -> if (rem.isGeolocated) Icons.Default.LocationOn else Icons.Default.Timer
                                    },
                                    contentDescription = "Rem category",
                                    tint = when (rem.category) {
                                        "Médicaments" -> Color.Red
                                        "Hydratation" -> SeraphColors.ElectricBlue
                                        "Révision" -> SeraphColors.PurpleGlow
                                        else -> SeraphColors.AmberWarm
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = rem.title,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = if (isDark) Color.White else Color.Black
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val timeStr = SimpleDateFormat("HH:mm", Locale.FRANCE).format(Date(rem.timeMillis))
                                    Text(
                                        text = if (rem.isGeolocated) "📍 ${rem.address}" else "⏱️ $timeStr (${rem.recurrence})",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when (rem.priority) {
                                                    "Haute" -> SeraphColors.SoftPink.copy(alpha = 0.1f)
                                                    else -> Color.Gray.copy(alpha = 0.1f)
                                                }
                                            )
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(rem.priority, color = if (rem.priority == "Haute") SeraphColors.SoftPink else Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        IconButton(onClick = { viewModel.deleteReminder(rem) }) {
                            Icon(Icons.Default.Delete, "Delete reminder", tint = Color.LightGray)
                        }
                    }
                }
            }
        }
    }

    // --- DETAILED ALERTIMAGE DIALOG CREATE NEW REMINDER ---
    if (showAddReminderDialog) {
        AlertDialog(
            onDismissRequest = { showAddReminderDialog = false },
            title = { Text("Planifier un rappel") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = remTitle,
                        onValueChange = { remTitle = it },
                        label = { Text("Intitulé du rappel") },
                        modifier = Modifier.fillMaxWidth().testTag("add_reminder_title_input")
                    )

                    // Categories
                    Text("Type / Catégorie :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    val reminderCategories = listOf("Médicaments", "Hydratation", "Révision", "Général")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        reminderCategories.forEach { cat ->
                            AssistChip(
                                onClick = { remCategory = cat },
                                label = { Text(cat) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (remCategory == cat) SeraphColors.PurpleGlow.copy(alpha = 0.2f) else Color.Transparent
                                )
                            )
                        }
                    }

                    // Recurrence
                    Text("Fréquence :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    val recurrences = listOf("Aucune", "Quotidienne", "Hebdomadaire")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        recurrences.forEach { rec ->
                            InputChip(
                                selected = remRecurrence == rec,
                                onClick = { remRecurrence = rec },
                                label = { Text(rec) }
                            )
                        }
                    }

                    // Position (Geofencing) toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Activer la géolocalisation GPS ?", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Switch(
                            checked = remIsGeolocated,
                            onCheckedChange = { remIsGeolocated = it },
                            modifier = Modifier.testTag("geolocated_switch")
                        )
                    }

                    if (remIsGeolocated) {
                        OutlinedTextField(
                            value = remAddress,
                            onValueChange = { remAddress = it },
                            label = { Text("Adresse cible") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = remLatitude.toString(),
                                onValueChange = { remLatitude = it.toDoubleOrNull() ?: 48.8566 },
                                label = { Text("Lat (ex: 48.8)") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = remLongitude.toString(),
                                onValueChange = { remLongitude = it.toDoubleOrNull() ?: 2.3522 },
                                label = { Text("Lng (ex: 2.3)") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (remTitle.isNotBlank()) {
                            // Standard timing offset for prototype (triggers in 10 minutes)
                            val triggerTime = System.currentTimeMillis() + 10 * 60 * 1000
                            viewModel.addReminder(
                                title = remTitle,
                                category = remCategory,
                                priority = remPriority,
                                timeMillis = triggerTime,
                                recurrence = remRecurrence,
                                isGeolocated = remIsGeolocated,
                                latitude = remLatitude,
                                longitude = remLongitude,
                                address = remAddress
                            )
                            showAddReminderDialog = false
                            remTitle = ""
                        }
                    },
                    modifier = Modifier.testTag("add_reminder_confirm")
                ) {
                    Text("Planifier")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddReminderDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}
