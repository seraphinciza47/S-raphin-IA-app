package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.ui.components.AnimatedAmbientGlow
import com.example.ui.components.SeraphColors
import com.example.ui.components.seraphinBackground
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Instantiate ViewModel
        val viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[AppViewModel::class.java]

        setContent {
            val settingsState by viewModel.settings.collectAsState()
            
            // Retrieve default, or settings saved dark theme state
            var isDarkThemeLocal by remember { mutableStateOf(true) }
            
            LaunchedEffect(settingsState) {
                settingsState?.let {
                    isDarkThemeLocal = it.darkTheme
                }
            }

            MyApplicationTheme(darkTheme = isDarkThemeLocal) {
                var currentTabIndex by remember { mutableStateOf(0) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar(
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .testTag("main_bottom_nav"),
                            containerColor = if (isDarkThemeLocal) Color(0xFF0F172A) else Color(0xFFF1F5F9),
                            tonalElevation = 8.dp
                        ) {
                            NavigationBarItem(
                                selected = currentTabIndex == 0,
                                onClick = { currentTabIndex = 0 },
                                icon = { Icon(Icons.Default.Dashboard, "Dashboard") },
                                label = { Text("Dashboard", fontSize = 11.sp) },
                                modifier = Modifier.testTag("nav_tab_dashboard")
                            )
                            NavigationBarItem(
                                selected = currentTabIndex == 1,
                                onClick = { currentTabIndex = 1 },
                                icon = { Icon(Icons.Default.SmartToy, "Séraphin Assistant IA") },
                                label = { Text("Séraphin AI", fontSize = 11.sp) },
                                modifier = Modifier.testTag("nav_tab_ai")
                            )
                            NavigationBarItem(
                                selected = currentTabIndex == 2,
                                onClick = { currentTabIndex = 2 },
                                icon = { Icon(Icons.Default.Timer, "Planning Pomodoro") },
                                label = { Text("Planning", fontSize = 11.sp) },
                                modifier = Modifier.testTag("nav_tab_planning")
                            )
                            NavigationBarItem(
                                selected = currentTabIndex == 3,
                                onClick = { currentTabIndex = 3 },
                                icon = { Icon(Icons.Default.Insights, "Performances") },
                                label = { Text("Suivi", fontSize = 11.sp) },
                                modifier = Modifier.testTag("nav_tab_stats")
                            )
                            NavigationBarItem(
                                selected = currentTabIndex == 4,
                                onClick = { currentTabIndex = 4 },
                                icon = { Icon(Icons.Default.Settings, "Paramètres") },
                                label = { Text("Paramètres", fontSize = 11.sp) },
                                modifier = Modifier.testTag("nav_tab_settings")
                            )
                        }
                    },
                    contentWindowInsets = WindowInsets.statusBars
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .seraphinBackground(isDarkThemeLocal)
                    ) {
                        // Ambient luminous particles background glows
                        AnimatedAmbientGlow(isDarkThemeLocal)

                        // Render Screens based on active bottom navigation index
                        Crossfade(targetState = currentTabIndex, label = "tabs") { index ->
                            when (index) {
                                0 -> DashboardScreen(
                                    viewModel = viewModel,
                                    isDark = isDarkThemeLocal,
                                    onNavigateToChat = { currentTabIndex = 1 }
                                )
                                1 -> AssistantScreen(
                                    viewModel = viewModel,
                                    isDark = isDarkThemeLocal
                                )
                                2 -> PlanningScreen(
                                    viewModel = viewModel,
                                    isDark = isDarkThemeLocal
                                )
                                3 -> StatsScreen(
                                    viewModel = viewModel,
                                    isDark = isDarkThemeLocal
                                )
                                4 -> SettingsScreen(
                                    viewModel = viewModel,
                                    isDark = isDarkThemeLocal,
                                    onToggleTheme = { dark ->
                                        isDarkThemeLocal = dark
                                        viewModel.updateSettings(
                                            darkTheme = dark,
                                            speakRobot = settingsState?.speakRobotResponse ?: true,
                                            dynamicColor = settingsState?.dynamicColor ?: false,
                                            firebaseEnabled = settingsState?.firebaseEnabled ?: false,
                                            firebaseConfigMock = settingsState?.firebaseConfigMock ?: ""
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
