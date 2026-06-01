package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SeraphColors
import com.example.ui.components.glassmorphicCard
import com.example.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun StatsScreen(
    viewModel: AppViewModel,
    isDark: Boolean
) {
    val statisticsState by viewModel.statistics.collectAsState()
    val goalsState by viewModel.goals.collectAsState()

    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(Date())
    val todayStats = statisticsState.firstOrNull { it.date == todayStr }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. HEALTH AND PERFORMANCE METRICS TITLE ---
        item {
            Column {
                Text(
                    text = "Suivi de Performance",
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = if (isDark) Color.White else SeraphColors.DeepBlueBackground
                )
                Text(
                    text = "Statistiques de productivité & santé",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        // --- 2. MULTI-BAR CHART SUMMARY PANEL ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphicCard(isDark),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Vue d'ensemble d'aujourd'hui", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(14.dp))

                    // 1. Water Intake Cups bar
                    StatBarProgress(
                        label = "Eau consommée (verres)",
                        current = (todayStats?.waterIntakeCups ?: 0).toFloat(),
                        target = 8f,
                        color = SeraphColors.ElectricBlue,
                        unit = "verres"
                    )
                    Spacer(Modifier.height(12.dp))

                    // 2. Study Period Focus Minutes bar
                    StatBarProgress(
                        label = "Temps de révision (minutes)",
                        current = (todayStats?.studyMinutes ?: 0).toFloat(),
                        target = 90f,
                        color = SeraphColors.PurpleGlow,
                        unit = "min"
                    )
                    Spacer(Modifier.height(12.dp))

                    // 3. Sleep Diary Log hours bar
                    StatBarProgress(
                        label = "Sommeil cumulé",
                        current = (todayStats?.sleepMinutes ?: 0).toFloat() / 60f,
                        target = 8f,
                        color = SeraphColors.AmberWarm,
                        unit = "h"
                    )
                    Spacer(Modifier.height(12.dp))

                    // 4. Pomodoros Done ratio
                    StatBarProgress(
                        label = "Pomodoros terminés",
                        current = (todayStats?.pomodorosCompleted ?: 0).toFloat(),
                        target = 4f,
                        color = SeraphColors.SoftPink,
                        unit = ""
                    )
                }
            }
        }

        // --- 3. HEALTH TRACKERS (MEDICINES, SLEEP LOG DIALOGS) ---
        item {
            Text(
                text = "Journal d'activité santé",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (isDark) Color.White else SeraphColors.DeepBlueBackground
            )
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphicCard(isDark),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ajouter une mesure physique", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))

                    // Sleep logger row action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Loguer du Sommeil", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text("Ajouter une nuit de repos", fontSize = 11.sp, color = Color.Gray)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Button(
                                onClick = { viewModel.logSleep(480) }, // 8 hours
                                colors = ButtonDefaults.buttonColors(containerColor = SeraphColors.AmberWarm),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text("+8h de Sommeil", fontSize = 11.sp)
                            }
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color.Gray.copy(alpha = 0.2f))

                    // Medicine logger row action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Traitement & Pharmacie", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text("Confirmer la prise de sirop / pilule", fontSize = 11.sp, color = Color.Gray)
                        }
                        Button(
                            onClick = { viewModel.recordMedicationTaken("Paracétamol Dose Matin") },
                            colors = ButtonDefaults.buttonColors(containerColor = SeraphColors.SoftPink),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("med_action_btn")
                        ) {
                            Text("Prendre Dose", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // --- 4. BADGES AND AWARDS CABIN ---
        item {
            Text(
                text = "Salle des Trophées & Badges",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (isDark) Color.White else SeraphColors.DeepBlueBackground
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphicCard(isDark)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                // Badge 1: Hydro hero
                val waterUnlocked = (todayStats?.waterIntakeCups ?: 0) >= 8
                BadgeItemCard(
                    title = "Hydro-Héros",
                    description = "8 verres d'eau",
                    icon = Icons.Default.WaterDrop,
                    unlocked = waterUnlocked,
                    color = SeraphColors.ElectricBlue
                )

                // Badge 2: Productivity champ
                val tasksUnlocked = (todayStats?.tasksCompleted ?: 0) >= 3
                BadgeItemCard(
                    title = "Maître Tâches",
                    description = "3 tâches complétées",
                    icon = Icons.Default.Check,
                    unlocked = tasksUnlocked,
                    color = SeraphColors.SoftEmerald
                )

                // Badge 3: Study expert
                val studyUnlocked = (todayStats?.studyMinutes ?: 0) >= 90
                BadgeItemCard(
                    title = "Savant Fou",
                    description = "90 min de révision",
                    icon = Icons.Default.School,
                    unlocked = studyUnlocked,
                    color = SeraphColors.PurpleGlow
                )
            }
        }
    }
}

@Composable
fun StatBarProgress(
    label: String,
    current: Float,
    target: Float,
    color: Color,
    unit: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
            Text("${current.toInt()} / ${target.toInt()} $unit", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        val ratio = (current / target).coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = ratio,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = Color.LightGray.copy(alpha = 0.2f)
        )
    }
}

@Composable
fun BadgeItemCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    unlocked: Boolean,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(90.dp)
    ) {
        val ambientColor = if (unlocked) color else Color.Gray.copy(alpha = 0.4f)
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(ambientColor.copy(alpha = 0.15f))
                .background(
                    if (unlocked) Brush.radialGradient(listOf(color.copy(alpha = 0.3f), Color.Transparent)) else Brush.radialGradient(listOf(Color.Transparent, Color.Transparent))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (unlocked) color else Color.Gray.copy(alpha = 0.5f),
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (unlocked) Color.Unspecified else Color.Gray
        )
        Text(
            text = description,
            fontSize = 9.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
