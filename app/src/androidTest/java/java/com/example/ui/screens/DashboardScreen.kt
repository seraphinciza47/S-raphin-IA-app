package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TaskEntity
import com.example.ui.components.SeraphColors
import com.example.ui.components.glassmorphicCard
import com.example.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun DashboardScreen(
    viewModel: AppViewModel,
    isDark: Boolean,
    onNavigateToChat: () -> Unit
) {
    val tasksState by viewModel.tasks.collectAsState()
    val goalsState by viewModel.goals.collectAsState()
    val remindersState by viewModel.reminders.collectAsState()
    val statsState by viewModel.statistics.collectAsState()
    val userState by viewModel.currentUser.collectAsState()

    val currentLat by viewModel.simulatedLatitude.collectAsState()
    val currentLng by viewModel.simulatedLongitude.collectAsState()

    var selectedCalendarDate by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(Date())) }
    var showAddTaskDialog by remember { mutableStateOf(false) }

    // Task attributes for dialog
    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskCategory by remember { mutableStateOf("Général") }
    var newTaskPriority by remember { mutableStateOf("Moyenne") }

    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(Date())

    // Filter tasks for today or selected calendar day
    val filteredTasks = tasksState.filter { it.dueDate == selectedCalendarDate }
    val todayStats = statsState.firstOrNull { it.date == todayStr }

    // Calculate goals %
    val waterGoal = goalsState.find { it.category == "Santé" }
    val taskGoal = goalsState.find { it.category == "Productivité" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. WELCOME HEADER AND LOGO SPACE ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Séraphin AI",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color.White else SeraphColors.DeepBlueBackground
                    )
                    Text(
                        text = "Bonjour, ${userState?.name ?: "Visiteur"}",
                        fontSize = 16.sp,
                        color = if (isDark) Color.LightGray else Color.DarkGray
                    )
                }

                // AI Robot Avatar Placeholder Logo (with glowing elements)
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            if (isDark) Color(0x333B82F6) else Color(0xFFDBEAFE),
                            CircleShape
                        )
                        .clickable { onNavigateToChat() }
                        .testTag("avatar_robot_header"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.SmartToy,
                        contentDescription = "Robot Avatar",
                        tint = SeraphColors.ElectricBlue,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        // --- 2. PROGRESS HEALTH & PRODUCTIVITY CHIPS ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Task goal progress
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .glassmorphicCard(isDark)
                        .testTag("task_progress_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, "Tasks done", tint = SeraphColors.SoftEmerald, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tâches", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        val progressPct = if (taskGoal != null && taskGoal.targetValue > 0) {
                            (taskGoal.currentValue / taskGoal.targetValue).coerceIn(0f, 1f)
                        } else 0f
                        
                        LinearProgressIndicator(
                            progress = progressPct,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                            color = SeraphColors.SoftEmerald,
                            trackColor = Color.LightGray.copy(alpha = 0.3f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${taskGoal?.currentValue?.toInt() ?: 0}/${taskGoal?.targetValue?.toInt() ?: 3} Faites",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Water log progress
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .glassmorphicCard(isDark)
                        .testTag("water_progress_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.WaterDrop, "Water cups", tint = SeraphColors.ElectricBlue, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Hydratation", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            IconButton(
                                onClick = { viewModel.logWaterIntake() },
                                modifier = Modifier.size(22.dp).testTag("quick_water_btn")
                            ) {
                                Icon(Icons.Default.Add, "Add water cup", tint = SeraphColors.ElectricBlue)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val progressPct = if (waterGoal != null && waterGoal.targetValue > 0) {
                            (waterGoal.currentValue / waterGoal.targetValue).coerceIn(0f, 1f)
                        } else 0f

                        LinearProgressIndicator(
                            progress = progressPct,
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)),
                            color = SeraphColors.ElectricBlue,
                            trackColor = Color.LightGray.copy(alpha = 0.3f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${todayStats?.waterIntakeCups ?: 0}/${waterGoal?.targetValue?.toInt() ?: 8} Verres",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        // --- 3. INTERACTIVE CALENDAR CALENDAR ROWS ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphicCard(isDark)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Calendrier Interactif",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = SimpleDateFormat("MMMM yyyy", Locale.FRANCE).format(Date()).replaceFirstChar { it.uppercase() },
                        fontSize = 13.sp,
                        color = SeraphColors.PurpleGlow
                    )
                }
                Spacer(Modifier.height(10.dp))

                // Scrollable calendar week row
                val calendar = Calendar.getInstance()
                // Set first day of week to Monday
                calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                val daysOfWeek = mutableListOf<Date>()
                for (i in 0 until 14) { // show next 14 days
                    daysOfWeek.add(calendar.time)
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(daysOfWeek) { date ->
                        val dateFormatted = SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(date)
                        val isSelected = dateFormatted == selectedCalendarDate
                        val dayNum = SimpleDateFormat("dd", Locale.FRANCE).format(date)
                        val dayName = SimpleDateFormat("EEE", Locale.FRANCE).format(date).replace(".", "")

                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(72.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (isSelected) SeraphColors.PurpleGlow else if (isDark) Color(0x1AFFFFFF) else Color(0x1F000000)
                                )
                                .clickable { selectedCalendarDate = dateFormatted }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = dayName.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (isSelected) Color.White else Color.Gray
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = dayNum,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else if (isDark) Color.White else Color.Black
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- 4. TODAY'S TASKS LIST HEADER & DIALOG TRIGGER ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tâches du jour : ${if (selectedCalendarDate == todayStr) "Aujourd'hui" else "Sélection"}",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = if (isDark) Color.White else SeraphColors.DeepBlueBackground
                )

                Button(
                    onClick = { showAddTaskDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = SeraphColors.SoftPink),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, "add icon", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ajouter", fontSize = 12.sp)
                    }
                }
            }
        }

        // List tasks
        if (filteredTasks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Inbox,
                            contentDescription = "Empty tasks",
                            tint = Color.Gray.copy(alpha = 0.5f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Aucune tâche enregistrée.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(filteredTasks) { task ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_item_${task.id}"),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isDark) Color(0xFF1E293B) else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { viewModel.toggleTaskCompletion(task) },
                                colors = CheckboxDefaults.colors(checkedColor = SeraphColors.SoftEmerald)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = task.title,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (task.isCompleted) Color.Gray else if (isDark) Color.White else Color.Black,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                                    fontSize = 15.sp
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val pillColor = when (task.priority) {
                                        "Haute" -> SeraphColors.SoftPink
                                        "Moyenne" -> SeraphColors.AmberWarm
                                        else -> SeraphColors.ElectricBlue
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(pillColor.copy(alpha = 0.15f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(task.priority, color = pillColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text(task.category, color = Color.Gray, fontSize = 11.sp)
                                }
                            }
                        }

                        IconButton(onClick = { viewModel.deleteTask(task) }) {
                            Icon(Icons.Default.Delete, "Delete task", tint = Color.LightGray)
                        }
                    }
                }
            }
        }

        // --- 5. GPS SIMULATION CONTROLLER ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphicCard(isDark)
                    .padding(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, "GPS", tint = SeraphColors.SoftPink, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Simulateur GPS (Géolocalisation)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (isDark) Color.White else SeraphColors.DeepBlueBackground
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Séraphin AI déclenche vos rappels basés sur votre position. Simulez l'entrée dans un point géofencé :",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Simuler Latitude : ${String.format("%.4f", currentLat)}", fontSize = 11.sp, color = Color.LightGray)
                        Text("Simuler Longitude : ${String.format("%.4f", currentLng)}", fontSize = 11.sp, color = Color.LightGray)
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                // Simulates moving towards a typical position, trigger first active geolocated reminder!
                                val matchingRem = remindersState.find { it.isGeolocated && it.isActive }
                                if (matchingRem != null) {
                                    viewModel.updateSimulatedGPS(matchingRem.latitude, matchingRem.longitude)
                                } else {
                                    // Simulated coordinates for Paris center
                                    viewModel.updateSimulatedGPS(48.8566, 2.3522)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SeraphColors.ElectricBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("gps_simulation_btn")
                        ) {
                            Text("Déplacer vers Rappel GPS", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                // Move far away
                                viewModel.updateSimulatedGPS(45.0, 5.0)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Gray),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("S'éloigner", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG FOR QUICK ADD TASK ---
    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Créer une tâche") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        label = { Text("Titre de la tâche") },
                        modifier = Modifier.fillMaxWidth().testTag("add_task_title_input")
                    )

                    // Categories options
                    Text("Catégorie :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    val categories = listOf("Général", "Personnel", "Travail", "Études", "Santé")
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        categories.forEach { cat ->
                            AssistChip(
                                onClick = { newTaskCategory = cat },
                                label = { Text(cat) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (newTaskCategory == cat) SeraphColors.ElectricBlue.copy(alpha = 0.2f) else Color.Transparent
                                )
                            )
                        }
                    }

                    // Priorities
                    Text("Priorité :", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    val priorities = listOf("Basse", "Moyenne", "Haute")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        priorities.forEach { prio ->
                            InputChip(
                                selected = newTaskPriority == prio,
                                onClick = { newTaskPriority = prio },
                                label = { Text(prio) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTaskTitle.isNotBlank()) {
                            viewModel.addTask(
                                title = newTaskTitle,
                                category = newTaskCategory,
                                priority = newTaskPriority,
                                dueDate = selectedCalendarDate
                            )
                            showAddTaskDialog = false
                            // reset fields
                            newTaskTitle = ""
                        }
                    },
                    modifier = Modifier.testTag("add_task_confirm")
                ) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}
