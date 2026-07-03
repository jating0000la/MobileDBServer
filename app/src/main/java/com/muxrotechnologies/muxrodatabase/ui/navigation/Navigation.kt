package com.muxrotechnologies.muxrodatabase.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object PostgreSQL : Screen("postgresql")
    data object MongoDB : Screen("mongodb")
    data object Qdrant : Screen("qdrant")
    data object Settings : Screen("settings")
    data object Backup : Screen("backup")
    data object Logs : Screen("logs")
    data object Connection : Screen("connection")
    data object Network : Screen("network")
    data object Monitoring : Screen("monitoring")
    data object Wizard : Screen("wizard")
}

data class NavigationItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val navigationItems = listOf(
    NavigationItem(Screen.Dashboard, "Dashboard", Icons.Default.Dashboard),
    NavigationItem(Screen.PostgreSQL, "PostgreSQL", Icons.Default.Memory),
    NavigationItem(Screen.MongoDB, "MongoDB", Icons.Default.Memory),
    NavigationItem(Screen.Qdrant, "Qdrant", Icons.Default.Memory),
    NavigationItem(Screen.Connection, "Connection", Icons.Default.Link),
    NavigationItem(Screen.Backup, "Backup", Icons.Default.Backup),
    NavigationItem(Screen.Logs, "Logs", Icons.Default.Description),
    NavigationItem(Screen.Network, "Network", Icons.Default.NetworkCheck),
    NavigationItem(Screen.Settings, "Settings", Icons.Default.Settings),
)
