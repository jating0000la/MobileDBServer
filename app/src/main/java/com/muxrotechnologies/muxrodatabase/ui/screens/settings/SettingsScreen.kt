package com.muxrotechnologies.muxrodatabase.ui.screens.settings

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.muxrotechnologies.muxrodatabase.ui.components.InfoRow
import com.muxrotechnologies.muxrodatabase.ui.viewmodel.SettingsViewModel
import com.muxrotechnologies.muxrodatabase.util.BatteryOptimizationStatus
import com.muxrotechnologies.muxrodatabase.util.UiState
import com.muxrotechnologies.muxrodatabase.util.getDataOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val configState by viewModel.config.collectAsState()
    val recommendationState by viewModel.recommendation.collectAsState()
    val biometricStatus by viewModel.biometricStatus.collectAsState()
    val biometricEnabled by viewModel.biometricEnabled.collectAsState()
    val serviceRunning by viewModel.serviceRunning.collectAsState()
    val batteryStatus by viewModel.batteryStatus.collectAsState()

    val config = configState.getDataOrNull()
    val recommendation = recommendationState.getDataOrNull()

    val context = LocalContext.current
    val activity = context as? ComponentActivity

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = "Settings",
                    fontWeight = FontWeight.Bold
                )
            },
            actions = {
                IconButton(onClick = { viewModel.refreshServiceStatus() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )

        when {
            configState is UiState.Loading -> {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Background Service
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (serviceRunning)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.PowerSettingsNew,
                                            contentDescription = null,
                                            tint = if (serviceRunning)
                                                MaterialTheme.colorScheme.primary
                                            else
                                                MaterialTheme.colorScheme.error
                                        )
                                        Column(modifier = Modifier.padding(start = 12.dp)) {
                                            Text("Background Service", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                if (serviceRunning) "Running" else "Stopped",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (serviceRunning)
                                                    MaterialTheme.colorScheme.primary
                                                else
                                                    MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = serviceRunning,
                                        onCheckedChange = {
                                            if (it) viewModel.startService() else viewModel.stopService()
                                        }
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Keeps database servers running in background. Required for always-on access.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Battery Optimization
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = when (batteryStatus) {
                                    is BatteryOptimizationStatus.Exempted -> MaterialTheme.colorScheme.primaryContainer
                                    is BatteryOptimizationStatus.Restricted -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.BatteryAlert,
                                            contentDescription = null,
                                            tint = when (batteryStatus) {
                                                is BatteryOptimizationStatus.Exempted -> MaterialTheme.colorScheme.primary
                                                is BatteryOptimizationStatus.Restricted -> MaterialTheme.colorScheme.error
                                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                        Column(modifier = Modifier.padding(start = 12.dp)) {
                                            Text("Battery Optimization", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                batteryStatus.displayName,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = when (batteryStatus) {
                                                    is BatteryOptimizationStatus.Exempted -> MaterialTheme.colorScheme.primary
                                                    is BatteryOptimizationStatus.Restricted -> MaterialTheme.colorScheme.error
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { activity?.let { viewModel.requestBatteryOptimization(it) } }
                                    ) {
                                        Text("Disable")
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Disabling battery optimization ensures the service runs continuously.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Auto-Start Settings
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Settings,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Column(modifier = Modifier.padding(start = 12.dp)) {
                                            Text("Auto-Start", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(
                                                "Configure manufacturer-specific settings",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { activity?.let { viewModel.openAutoStartSettings(it) } }
                                    ) {
                                        Text("Configure")
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Some manufacturers (Xiaomi, Huawei, Samsung) may kill background services. Enable auto-start for reliable operation.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Biometric Security
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Security", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Biometric Lock", style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            biometricStatus.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = biometricEnabled,
                                        onCheckedChange = { viewModel.toggleBiometric(it) },
                                        enabled = biometricStatus.isAvailable
                                    )
                                }
                            }
                        }
                    }

                    // Resource Recommendations
                    recommendation?.let { rec ->
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Resource Recommendations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    InfoRow("Device RAM", "${rec.deviceRam} MB")
                                    InfoRow("PostgreSQL Memory", rec.postgresqlMemory)
                                    InfoRow("MongoDB Cache", rec.mongodbCache)
                                    InfoRow("Qdrant Memory", rec.qdrantMemory)
                                    InfoRow("Remaining", rec.remainingMemory)
                                }
                            }
                        }
                    }

                    // Configuration
                    config?.let { cfg ->
                        item {
                            ConfigSection(
                                title = "PostgreSQL Settings",
                                items = listOf(
                                    "Port" to cfg.postgresql.port.toString(),
                                    "Shared Buffers" to cfg.postgresql.sharedBuffers,
                                    "Work Mem" to cfg.postgresql.workMem,
                                    "Max Connections" to cfg.postgresql.maxConnections.toString()
                                )
                            )
                        }

                        item {
                            ConfigSection(
                                title = "MongoDB Settings",
                                items = listOf(
                                    "Port" to cfg.mongodb.port.toString(),
                                    "Cache Size" to cfg.mongodb.wiredTigerCacheSize,
                                    "Max Connections" to cfg.mongodb.maxConnections.toString(),
                                    "Worker Threads" to cfg.mongodb.workerThreads.toString()
                                )
                            )
                        }

                        item {
                            ConfigSection(
                                title = "Qdrant Settings",
                                items = listOf(
                                    "Port" to cfg.qdrant.port.toString(),
                                    "Memory Limit" to cfg.qdrant.memoryLimit,
                                    "Indexing Threads" to cfg.qdrant.indexingThreads.toString(),
                                    "Search Threads" to cfg.qdrant.searchThreads.toString()
                                )
                            )
                        }
                    }

                    // Environment Variables
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Environment Variables", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                EnvVarRow("POSTGRES_HOST", "127.0.0.1")
                                EnvVarRow("POSTGRES_PORT", "5432")
                                EnvVarRow("MONGO_HOST", "127.0.0.1")
                                EnvVarRow("MONGO_PORT", "27017")
                                EnvVarRow("QDRANT_HOST", "127.0.0.1")
                                EnvVarRow("QDRANT_PORT", "6333")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfigSection(title: String, items: List<Pair<String, String>>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            items.forEach { (label, value) ->
                InfoRow(label, value)
            }
        }
    }
}

@Composable
private fun EnvVarRow(key: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(key, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}
