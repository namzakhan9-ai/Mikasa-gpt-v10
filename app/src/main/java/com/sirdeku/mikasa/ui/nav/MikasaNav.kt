package com.sirdeku.mikasa.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sirdeku.mikasa.ui.screens.*
import com.sirdeku.mikasa.ui.theme.MikasaColors

private data class Destination(val route: String, val label: String)

private val destinations = listOf(
    Destination("home", "Home"),
    Destination("chat", "Chat"),
    Destination("brain", "BrainCore"),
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF171020), MikasaColors.Background)
                        )
                    )
                    .padding(top = 10.dp)
            ) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(Color(0x33202A3A), CircleShape)
                            .border(1.dp, MikasaColors.NeonPurple, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("M", color = MikasaColors.Cyan, fontSize = 20.sp,
                            fontWeight = FontWeight.Black)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("MIKASA", color = MikasaColors.TextPrimary,
                            fontSize = 17.sp, fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp)
                        Text("PERSONAL AI SYSTEM", color = MikasaColors.TextSecondary,
                            fontSize = 9.sp, letterSpacing = 1.5.sp)
                    }

                    androidx.compose.foundation.layout.Row(
                        modifier = Modifier
                            .background(Color(0x1A54E39B), CircleShape)
                            .border(1.dp, MikasaColors.Success.copy(alpha = 0.45f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            Modifier.size(6.dp).background(MikasaColors.Success, CircleShape)
                        )
                        Text("LOCAL", color = MikasaColors.Success,
                            fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                ScrollableTabRow(
                    selectedTabIndex = destinations.indexOfFirst {
                        it.route == currentRoute
                    }.coerceAtLeast(0),
                    containerColor = Color.Transparent,
                    contentColor = MikasaColors.TextPrimary,
                    edgePadding = 12.dp,
                    divider = {}
                ) {
                    destinations.forEach { destination ->
                        val selected = currentRoute == destination.route
                        Tab(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(destination.route) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            text = {
                                Text(
                                    destination.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold
                                        else FontWeight.Medium,
                                    color = if (selected) MikasaColors.NeonPurple
                                        else MikasaColors.TextSecondary
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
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
