package com.sirdeku.mikasa.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sirdeku.mikasa.ui.screens.BrainCoreScreen
import com.sirdeku.mikasa.ui.screens.ChatScreen
import com.sirdeku.mikasa.ui.screens.FilesScreen
import com.sirdeku.mikasa.ui.screens.HomeScreen
import com.sirdeku.mikasa.ui.screens.MemoryScreen
import com.sirdeku.mikasa.ui.screens.ModelManagerScreen
import com.sirdeku.mikasa.ui.screens.PrivacyScreen
import com.sirdeku.mikasa.ui.screens.ProjectsScreen
import com.sirdeku.mikasa.ui.screens.SettingsScreen
import com.sirdeku.mikasa.ui.screens.SkillsScreen
import com.sirdeku.mikasa.ui.screens.ToolsScreen
import com.sirdeku.mikasa.ui.screens.VoiceScreen
import com.sirdeku.mikasa.ui.theme.MikasaColors

private data class Destination(val route: String, val label: String)

private val destinations = listOf(
    Destination("home", "Home"),
    Destination("chat", "Chat"),
    Destination("brain", "Brain"),
    Destination("memory", "Memory"),
    Destination("tools", "Tools"),
    Destination("skills", "Skills"),
    Destination("projects", "Projects"),
    Destination("files", "Files"),
    Destination("voice", "Voice"),
    Destination("models", "Models"),
    Destination("settings", "Settings"),
    Destination("privacy", "Privacy")
)

@Composable
fun MikasaRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: "home"

    Scaffold(
        containerColor = MikasaColors.Background,
        topBar = {
            ScrollableTabRow(
                selectedTabIndex = destinations.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0),
                containerColor = MikasaColors.Background,
                contentColor = MikasaColors.TextPrimary,
                edgePadding = 8.dp,
                divider = {}
            ) {
                destinations.forEach { destination ->
                    Tab(
                        selected = currentRoute == destination.route,
                        onClick = {
                            if (currentRoute != destination.route) {
                                navController.navigate(destination.route) {
                                    popUpTo("home")
                                    launchSingleTop = true
                                }
                            }
                        },
                        text = {
                            Text(
                                text = destination.label,
                                fontSize = 12.sp,
                                color = if (currentRoute == destination.route) MikasaColors.NeonPurple
                                else MikasaColors.TextSecondary
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            NavHost(navController = navController, startDestination = "home") {
                composable("home") { HomeScreen(onOpenChat = { navController.navigate("chat") }) }
                composable("chat") { ChatScreen() }
                composable("brain") { BrainCoreScreen() }
                composable("memory") { MemoryScreen() }
                composable("tools") { ToolsScreen() }
                composable("skills") { SkillsScreen() }
                composable("projects") { ProjectsScreen() }
                composable("files") { FilesScreen() }
                composable("voice") { VoiceScreen() }
                composable("models") { ModelManagerScreen() }
                composable("settings") { SettingsScreen() }
                composable("privacy") { PrivacyScreen() }
            }
        }
    }
}
