package com.worldclock.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.worldclock.app.AppContainer
import com.worldclock.app.ui.screens.AlarmEditScreen
import com.worldclock.app.ui.screens.AlarmListScreen
import com.worldclock.app.ui.screens.SettingsSheet
import com.worldclock.app.ui.screens.SleepScreen
import com.worldclock.app.ui.screens.StopwatchScreen
import com.worldclock.app.ui.screens.TimerScreen
import com.worldclock.app.ui.screens.WorldClockScreen

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val TABS = listOf(
    TabItem("clock", "World", Icons.Filled.Public),
    TabItem("alarms", "Alarms", Icons.Filled.Alarm),
    TabItem("stopwatch", "Stopwatch", Icons.Filled.Timer),
    TabItem("timer", "Timer", Icons.Filled.HourglassBottom),
    TabItem("sleep", "Sleep", Icons.Filled.Bedtime)
)

@Composable
fun AppRoot() {
    val context = LocalContext.current
    val container = remember { AppContainer.get(context) }
    val navController = rememberNavController()
    var showSettings by remember { mutableStateOf(false) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                TABS.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            if (currentRoute != tab.route) {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, maxLines = 1) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "clock",
            modifier = Modifier.padding(padding)
        ) {
            composable("clock") {
                WorldClockScreen(container = container, onOpenSettings = { showSettings = true })
            }
            composable("alarms") {
                AlarmListScreen(
                    container = container,
                    onEditAlarm = { id -> navController.navigate("alarm/$id") }
                )
            }
            composable("stopwatch") { StopwatchScreen() }
            composable("timer") { TimerScreen(container = container) }
            composable("sleep") { SleepScreen(container = container) }
            composable(
                route = "alarm/{alarmId}",
                arguments = listOf(navArgument("alarmId") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("alarmId") ?: -1L
                AlarmEditScreen(
                    container = container,
                    alarmId = id,
                    onDone = { navController.popBackStack() }
                )
            }
        }
    }

    if (showSettings) {
        SettingsSheet(container = container, onDismiss = { showSettings = false })
    }
}
