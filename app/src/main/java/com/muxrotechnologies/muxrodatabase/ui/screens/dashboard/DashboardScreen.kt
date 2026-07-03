package com.muxrotechnologies.muxrodatabase.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.muxrotechnologies.muxrodatabase.ui.components.DatabaseStatusCard
import com.muxrotechnologies.muxrodatabase.ui.components.MetricCard
import com.muxrotechnologies.muxrodatabase.ui.components.StatusCard
import com.muxrotechnologies.muxrodatabase.ui.theme.PostgresBlue
import com.muxrotechnologies.muxrodatabase.ui.theme.MongoGreen
import com.muxrotechnologies.muxrodatabase.ui.theme.QdrantPurple
import com.muxrotechnologies.muxrodatabase.ui.viewmodel.DashboardViewModel
import com.muxrotechnologies.muxrodatabase.util.UiState
import com.muxrotechnologies.muxrodatabase.util.getDataOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val deviceInfoState by viewModel.deviceInfo.collectAsState()
    val databaseInstancesState by viewModel.databaseInstances.collectAsState()
    val performanceMetricsState by viewModel.performanceMetrics.collectAsState()

    val deviceInfo = deviceInfoState.getDataOrNull()
    val databaseInstances = databaseInstancesState.getDataOrNull()
    val performanceMetrics = performanceMetricsState.getDataOrNull()

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "MobileDB Server",
                    fontWeight = FontWeight.Bold
                )
            },
            actions = {
                IconButton(onClick = { viewModel.refreshData() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )

        when {
            deviceInfoState is UiState.Loading || databaseInstancesState is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            deviceInfoState is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Error loading data",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = (deviceInfoState as UiState.Error).message,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = { viewModel.refreshData() }) {
                            Text("Retry")
                        }
                    }
                }
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(150.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Device Info Section
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Device Information",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    deviceInfo?.let { info ->
                        item {
                            StatusCard(
                                title = "Device",
                                value = info.deviceName,
                                icon = Icons.Default.Memory,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        item {
                            StatusCard(
                                title = "Android",
                                value = info.androidVersion,
                                icon = Icons.Default.Memory,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        item {
                            StatusCard(
                                title = "IP Address",
                                value = info.ipAddress,
                                icon = Icons.Default.Memory,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        item {
                            StatusCard(
                                title = "Battery",
                                value = "${info.batteryLevel}%",
                                icon = Icons.Default.BatteryChargingFull,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Performance Section
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Performance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    performanceMetrics?.let { metrics ->
                        item {
                            MetricCard(
                                title = "CPU Usage",
                                value = metrics.cpuUsage,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        item {
                            MetricCard(
                                title = "RAM Usage",
                                value = metrics.ramUsage,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        item {
                            MetricCard(
                                title = "Active Connections",
                                value = metrics.activeConnections.toFloat(),
                                maxValue = 100f,
                                unit = "",
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }

                    // Database Status Section
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Database Status",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    item {
                        DatabaseStatusCard(
                            name = "PostgreSQL",
                            status = databaseInstances?.find { it.type.name == "POSTGRESQL" }?.status?.name ?: "STOPPED",
                            port = 5432,
                            color = PostgresBlue
                        )
                    }
                    item {
                        DatabaseStatusCard(
                            name = "MongoDB",
                            status = databaseInstances?.find { it.type.name == "MONGODB" }?.status?.name ?: "STOPPED",
                            port = 27017,
                            color = MongoGreen
                        )
                    }
                    item {
                        DatabaseStatusCard(
                            name = "Qdrant",
                            status = databaseInstances?.find { it.type.name == "QDRANT" }?.status?.name ?: "STOPPED",
                            port = 6333,
                            color = QdrantPurple
                        )
                    }

                    // Storage Section
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Storage",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    deviceInfo?.let { info ->
                        item {
                            MetricCard(
                                title = "Storage Usage",
                                value = info.storageUsage,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        item {
                            StatusCard(
                                title = "Uptime",
                                value = formatUptime(info.uptime),
                                icon = Icons.Default.Timer,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    // Network Stats
                    performanceMetrics?.let { metrics ->
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                text = "Network",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        item {
                            StatusCard(
                                title = "Downloaded",
                                value = formatBytes(metrics.networkIn),
                                icon = Icons.Default.TrendingDown,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        item {
                            StatusCard(
                                title = "Uploaded",
                                value = formatBytes(metrics.networkOut),
                                icon = Icons.Default.TrendingUp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatUptime(seconds: Long): String {
    val days = seconds / 86400
    val hours = (seconds % 86400) / 3600
    val minutes = (seconds % 3600) / 60
    return when {
        days > 0 -> "${days}d ${hours}h"
        hours > 0 -> "${hours}h ${minutes}m"
        else -> "${minutes}m"
    }
}

private fun formatBytes(bytes: Long): String {
    val kb = bytes / 1024
    val mb = kb / 1024
    val gb = mb / 1024
    return when {
        gb > 0 -> "%.1f GB".format(gb.toFloat())
        mb > 0 -> "%.1f MB".format(mb.toFloat())
        kb > 0 -> "%.1f KB".format(kb.toFloat())
        else -> "$bytes B"
    }
}
