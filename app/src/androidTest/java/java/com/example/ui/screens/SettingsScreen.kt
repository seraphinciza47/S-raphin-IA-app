package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.components.SeraphColors
import com.example.ui.components.glassmorphicCard
import com.example.viewmodel.AppViewModel

@Composable
fun SettingsScreen(
    viewModel: AppViewModel,
    isDark: Boolean,
    onToggleTheme: (Boolean) -> Unit
) {
    val userState by viewModel.currentUser.collectAsState()
    val settingsState by viewModel.settings.collectAsState()

    var showGoogleLoginDialog by remember { mutableStateOf(false) }
    var mockGName by remember { mutableStateOf("Jean Dupont") }
    var mockGEmail by remember { mutableStateOf("jean.dupont@gmail.com") }

    val speakResponseActive = settingsState?.speakRobotResponse ?: true
    val firebaseConfigEnabled = settingsState?.firebaseEnabled ?: false
    var showFirebaseDetailsDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. GOOGLE AUTHENTICATION MODULE ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphicCard(isDark)
                    .testTag("google_auth_card"),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Compte & Authentification", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(10.dp))

                    val isLoggedIn = userState?.isLoggedIn == true
                    if (isLoggedIn) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SeraphColors.ElectricBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, null, tint = Color.White)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(userState?.name ?: "Utilisateur", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(userState?.email ?: "seraphin@gmail.com", fontSize = 11.sp, color = Color.Gray)
                            }
                            Button(
                                onClick = { viewModel.logout() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.15f), contentColor = Color.Red),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp)
                            ) {
                                Text("Déconnexion", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Column {
                            Text("Connectez-vous via Google pour synchroniser vos tâches, rappels et statistiques.", fontSize = 12.sp, color = Color.Gray)
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { showGoogleLoginDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = SeraphColors.ElectricBlue),
                                modifier = Modifier.fillMaxWidth().testTag("google_login_trigger_btn")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AccountCircle, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Se connecter avec Google")
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 2. THEME AND PREFERENCES MULTI TOGGLE ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphicCard(isDark),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Prédictions & Thème", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(12.dp))

                    // Dark/light mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DarkMode, null, tint = SeraphColors.PurpleGlow)
                            Spacer(Modifier.width(8.dp))
                            Text("Mode Sombre", fontSize = 13.sp)
                        }
                        Switch(
                            checked = isDark,
                            onCheckedChange = { onToggleTheme(it) },
                            modifier = Modifier.testTag("dark_mode_switch")
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color.Gray.copy(alpha = 0.2f))

                    // Voice responses Speak output toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.VolumeUp, null, tint = SeraphColors.SoftPink)
                            Spacer(Modifier.width(8.dp))
                            Text("Lecture Vocale du Robot", fontSize = 13.sp)
                        }
                        Switch(
                            checked = speakResponseActive,
                            onCheckedChange = { b ->
                                viewModel.updateSettings(
                                    darkTheme = isDark,
                                    speakRobot = b,
                                    dynamicColor = settingsState?.dynamicColor ?: false,
                                    firebaseEnabled = firebaseConfigEnabled,
                                    firebaseConfigMock = settingsState?.firebaseConfigMock ?: ""
                                )
                            },
                            modifier = Modifier.testTag("vocal_speech_switch")
                        )
                    }
                }
            }
        }

        // --- 3. FIREBASE INTEGRATION CARD ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphicCard(isDark),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Synchronisation Firebase Engine", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (firebaseConfigEnabled) SeraphColors.SoftEmerald.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (firebaseConfigEnabled) "En Ligne" else "Offline Local",
                                color = if (firebaseConfigEnabled) SeraphColors.SoftEmerald else Color.Gray,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Synchronisez vos collections (Users, Tasks, Reminders, Goals, Notifications) sur Firestore et Realtime Backup.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Activer Firestore Sync ?", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Switch(
                            checked = firebaseConfigEnabled,
                            onCheckedChange = { b ->
                                viewModel.updateSettings(
                                    darkTheme = isDark,
                                    speakRobot = speakResponseActive,
                                    dynamicColor = settingsState?.dynamicColor ?: false,
                                    firebaseEnabled = b,
                                    firebaseConfigMock = settingsState?.firebaseConfigMock ?: ""
                                )
                            },
                            modifier = Modifier.testTag("firebase_toggle_switch")
                        )
                    }

                    if (firebaseConfigEnabled) {
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { showFirebaseDetailsDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = SeraphColors.PurpleGlow),
                            modifier = Modifier.fillMaxWidth().testTag("config_firestore_btn")
                        ) {
                            Text("Configurer ID Projet Firestore")
                        }
                    }
                }
            }
        }

        // --- 4. EXPLICATIONS D'INSTALLATION & FIRESTORE SECURITY RULES ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .glassmorphicCard(isDark),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Guide d'installation & Sécurité", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "1. Déploiement GitHub Pages & PWA\nCompilez ce projet grâce aux scripts du répertoire, puis glissez les assets du dossier de construction vers votre dépôt GitHub en activant l'embranchement gh-pages.\n\n" +
                               "2. Règles de Sécurité Firestore\nPour protéger votre base de données, copiez ces règles l'onglet Security Rules dans la console Firebase :\n\n" +
                               "rules_version = '2';\n" +
                               "service cloud.firestore {\n" +
                               "  match /databases/{database}/documents {\n" +
                               "    match /users/{userId} {\n" +
                               "      allow read, write: if request.auth != null && request.auth.uid == userId;\n" +
                               "    }\n" +
                               "    match /{document=**} {\n" +
                               "      allow read, write: if request.auth != null;\n" +
                               "    }\n" +
                               "  }\n" +
                               "}",
                        fontSize = 11.sp,
                        color = Color.LightGray,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }

    // --- MOCK GOOGLE LOGIN DETAILS DIALOG ---
    if (showGoogleLoginDialog) {
        AlertDialog(
            onDismissRequest = { showGoogleLoginDialog = false },
            title = { Text("Connexion Google") },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Entrez vos paramètres Google Profil pour cette application :", fontSize = 13.sp)
                    OutlinedTextField(
                        value = mockGName,
                        onValueChange = { mockGName = it },
                        label = { Text("Votre Nom") },
                        modifier = Modifier.fillMaxWidth().testTag("google_name_input")
                    )
                    OutlinedTextField(
                        value = mockGEmail,
                        onValueChange = { mockGEmail = it },
                        label = { Text("Votre Adresse Mail") },
                        modifier = Modifier.fillMaxWidth().testTag("google_email_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mockGName.isNotBlank() && mockGEmail.isNotBlank()) {
                            viewModel.loginWithGoogle(mockGName, mockGEmail, "")
                            showGoogleLoginDialog = false
                        }
                    },
                    modifier = Modifier.testTag("google_login_confirm")
                ) {
                    Text("Se connecter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoogleLoginDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // --- FIREBASE CREDENTIAL CONFIGURATION DIALOG ---
    if (showFirebaseDetailsDialog) {
        var firebaseConfig by remember { mutableStateOf(settingsState?.firebaseConfigMock ?: "") }
        AlertDialog(
            onDismissRequest = { showFirebaseDetailsDialog = false },
            title = { Text("Firestore Configuration") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Spécifiez de façon brute le fichier de configuration Json ou les variables Firestore correspondantes :", fontSize = 12.sp)
                    OutlinedTextField(
                        value = firebaseConfig,
                        onValueChange = { firebaseConfig = it },
                        label = { Text("MOCK_JSON_CONFIG") },
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateSettings(
                            darkTheme = isDark,
                            speakRobot = speakResponseActive,
                            dynamicColor = settingsState?.dynamicColor ?: false,
                            firebaseEnabled = true,
                            firebaseConfigMock = firebaseConfig
                        )
                        showFirebaseDetailsDialog = false
                    }
                ) {
                    Text("Sauvegarder")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFirebaseDetailsDialog = false }) {
                    Text("Fermer")
                }
            }
        )
    }
}
