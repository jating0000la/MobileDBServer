package com.muxrotechnologies.muxrodatabase

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.muxrotechnologies.muxrodatabase.ui.navigation.Screen
import com.muxrotechnologies.muxrodatabase.ui.navigation.navigationItems
import com.muxrotechnologies.muxrodatabase.ui.screens.backup.BackupScreen
import com.muxrotechnologies.muxrodatabase.ui.screens.connection.ConnectionScreen
import com.muxrotechnologies.muxrodatabase.ui.screens.dashboard.DashboardScreen
import com.muxrotechnologies.muxrodatabase.ui.screens.logs.LogsScreen
import com.muxrotechnologies.muxrodatabase.ui.screens.mongodb.MongoDBScreen
import com.muxrotechnologies.muxrodatabase.ui.screens.network.NetworkScreen
import com.muxrotechnologies.muxrodatabase.ui.screens.postgresql.PostgreSQLScreen
import com.muxrotechnologies.muxrodatabase.ui.screens.qdrant.QdrantScreen
import com.muxrotechnologies.muxrodatabase.ui.screens.settings.SettingsScreen
import com.muxrotechnologies.muxrodatabase.ui.screens.wizard.WizardScreen
import com.muxrotechnologies.muxrodatabase.ui.theme.MobileDBServerTheme
import com.muxrotechnologies.muxrodatabase.ui.viewmodel.MainViewModel
import com.muxrotechnologies.muxrodatabase.service.DatabaseService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Start the background service when app opens
        DatabaseService.startService(this)

        setContent {
            MobileDBServerTheme {
                MainApp()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Service continues running even when activity is destroyed
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(
    viewModel: MainViewModel = hiltViewModel()
) {
    val isInstalled by viewModel.isInstalled.collectAsState()
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Auto-start service when app loads
    LaunchedEffect(Unit) {
        // Service is already started in onCreate
    }

    if (!isInstalled) {
        WizardScreen(
            onInstallationComplete = {
                viewModel.startInstallation()
            }
        )
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    Text(
                        text = "MobileDB Server",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                    navigationItems.forEach { item ->
                        NavigationDrawerItem(
                            label = { Text(item.label) },
                            selected = false,
                            onClick = {
                                scope.launch { drawerState.close() }
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = null) },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }
            }
        ) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("MobileDB Server") },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu")
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Screen.Dashboard.route,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(Screen.Dashboard.route) { DashboardScreen() }
                    composable(Screen.PostgreSQL.route) { PostgreSQLScreen() }
                    composable(Screen.MongoDB.route) { MongoDBScreen() }
                    composable(Screen.Qdrant.route) { QdrantScreen() }
                    composable(Screen.Connection.route) { ConnectionScreen() }
                    composable(Screen.Backup.route) { BackupScreen() }
                    composable(Screen.Logs.route) { LogsScreen() }
                    composable(Screen.Network.route) { NetworkScreen() }
                    composable(Screen.Settings.route) { SettingsScreen() }
                }
            }
        }
    }
}
