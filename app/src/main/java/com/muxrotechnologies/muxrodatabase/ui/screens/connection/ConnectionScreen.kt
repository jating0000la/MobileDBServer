package com.muxrotechnologies.muxrodatabase.ui.screens.connection

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseType
import com.muxrotechnologies.muxrodatabase.ui.components.InfoRow
import com.muxrotechnologies.muxrodatabase.ui.theme.PostgresBlue
import com.muxrotechnologies.muxrodatabase.ui.theme.MongoGreen
import com.muxrotechnologies.muxrodatabase.ui.theme.QdrantPurple
import com.muxrotechnologies.muxrodatabase.ui.viewmodel.ConnectionViewModel
import com.muxrotechnologies.muxrodatabase.util.UiState
import com.muxrotechnologies.muxrodatabase.util.getDataOrNull

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionScreen(
    viewModel: ConnectionViewModel = hiltViewModel()
) {
    val credentialsState by viewModel.credentials.collectAsState()
    val connectionStringsState by viewModel.connectionStrings.collectAsState()
    val qrCodesState by viewModel.qrCodes.collectAsState()
    val context = LocalContext.current

    val credentials = credentialsState.getDataOrNull()
    val connectionStrings = connectionStringsState.getDataOrNull()
    val qrCodes = qrCodesState.getDataOrNull()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = "Connection Info",
                    fontWeight = FontWeight.Bold
                )
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )

        when {
            credentialsState is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            credentialsState is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Error loading connection info",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // PostgreSQL
                    credentials?.get(DatabaseType.POSTGRESQL)?.let { creds ->
                        val connStr = connectionStrings?.get(DatabaseType.POSTGRESQL) ?: ""
                        val qrBitmap = qrCodes?.get(DatabaseType.POSTGRESQL)
                        item {
                            ConnectionCard(
                                title = "PostgreSQL",
                                color = PostgresBlue,
                                host = creds.host,
                                port = creds.port.toString(),
                                database = creds.database,
                                username = creds.username,
                                password = creds.password,
                                connectionString = connStr,
                                qrBitmap = qrBitmap,
                                context = context
                            )
                        }
                    }

                    // MongoDB
                    credentials?.get(DatabaseType.MONGODB)?.let { creds ->
                        val connStr = connectionStrings?.get(DatabaseType.MONGODB) ?: ""
                        val qrBitmap = qrCodes?.get(DatabaseType.MONGODB)
                        item {
                            ConnectionCard(
                                title = "MongoDB",
                                color = MongoGreen,
                                host = creds.host,
                                port = creds.port.toString(),
                                database = creds.database,
                                username = creds.username,
                                password = creds.password,
                                connectionString = connStr,
                                qrBitmap = qrBitmap,
                                context = context
                            )
                        }
                    }

                    // Qdrant
                    credentials?.get(DatabaseType.QDRANT)?.let { creds ->
                        val connStr = connectionStrings?.get(DatabaseType.QDRANT) ?: ""
                        val qrBitmap = qrCodes?.get(DatabaseType.QDRANT)
                        item {
                            QdrantConnectionCard(
                                host = creds.host,
                                port = creds.port.toString(),
                                apiKey = creds.apiKey ?: "",
                                restUrl = connStr,
                                qrBitmap = qrBitmap,
                                context = context
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConnectionCard(
    title: String,
    color: androidx.compose.ui.graphics.Color,
    host: String,
    port: String,
    database: String,
    username: String,
    password: String,
    connectionString: String,
    qrBitmap: android.graphics.Bitmap?,
    context: Context
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
            Spacer(modifier = Modifier.height(12.dp))
            InfoRow("Host", host)
            InfoRow("Port", port)
            InfoRow("Database", database)
            InfoRow("Username", username)
            InfoRow("Password", "••••••••")
            Spacer(modifier = Modifier.height(8.dp))
            Text("Connection URL:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            CopyableText(connectionString, context)

            qrBitmap?.let { bitmap ->
                Spacer(modifier = Modifier.height(12.dp))
                Text("QR Code:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "QR Code for $title connection",
                    modifier = Modifier
                        .size(150.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun QdrantConnectionCard(
    host: String,
    port: String,
    apiKey: String,
    restUrl: String,
    qrBitmap: android.graphics.Bitmap?,
    context: Context
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = QdrantPurple.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Qdrant", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = QdrantPurple)
            Spacer(modifier = Modifier.height(12.dp))
            InfoRow("Host", host)
            InfoRow("Port", port)
            InfoRow("API Key", apiKey)
            Spacer(modifier = Modifier.height(8.dp))
            Text("REST URL:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            CopyableText(restUrl, context)

            qrBitmap?.let { bitmap ->
                Spacer(modifier = Modifier.height(12.dp))
                Text("QR Code:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "QR Code for Qdrant connection",
                    modifier = Modifier
                        .size(150.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

@Composable
private fun CopyableText(text: String, context: Context) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("Connection String", text)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        }) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
        }
    }
}
