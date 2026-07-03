package com.muxrotechnologies.muxrodatabase.ui.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseCredentials
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseType
import com.muxrotechnologies.muxrodatabase.domain.repository.DatabaseRepository
import com.muxrotechnologies.muxrodatabase.util.QRCodeGenerator
import com.muxrotechnologies.muxrodatabase.util.UiState
import com.muxrotechnologies.muxrodatabase.util.getDataOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConnectionViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val qrCodeGenerator: QRCodeGenerator
) : ViewModel() {

    private val _connectionStrings = MutableStateFlow<UiState<Map<DatabaseType, String>>>(UiState.Loading)
    val connectionStrings: StateFlow<UiState<Map<DatabaseType, String>>> = _connectionStrings.asStateFlow()

    private val _credentials = MutableStateFlow<UiState<Map<DatabaseType, DatabaseCredentials>>>(UiState.Loading)
    val credentials: StateFlow<UiState<Map<DatabaseType, DatabaseCredentials>>> = _credentials.asStateFlow()

    private val _qrCodes = MutableStateFlow<UiState<Map<DatabaseType, Bitmap>>>(UiState.Loading)
    val qrCodes: StateFlow<UiState<Map<DatabaseType, Bitmap>>> = _qrCodes.asStateFlow()

    init {
        loadConnectionInfo()
    }

    private fun loadConnectionInfo() {
        viewModelScope.launch {
            try {
                val connStrings = mutableMapOf<DatabaseType, String>()
                val creds = mutableMapOf<DatabaseType, DatabaseCredentials>()

                DatabaseType.entries.forEach { type ->
                    val credential = databaseRepository.getCredentials(type)
                    if (credential != null) {
                        creds[type] = credential
                        connStrings[type] = databaseRepository.getConnectionString(type)
                    }
                }

                _credentials.value = UiState.Success(creds)
                _connectionStrings.value = UiState.Success(connStrings)

                generateQRCodes(creds)
            } catch (e: Exception) {
                _credentials.value = UiState.Error(e.message ?: "Failed to load credentials", e)
                _connectionStrings.value = UiState.Error(e.message ?: "Failed to load connection strings", e)
            }
        }
    }

    private fun generateQRCodes(credentials: Map<DatabaseType, DatabaseCredentials>) {
        viewModelScope.launch {
            try {
                val qrCodesMap = mutableMapOf<DatabaseType, Bitmap>()

                credentials.forEach { (type, creds) ->
                    val bitmap = qrCodeGenerator.getConnectionStringQRCode(
                        type = when (type) {
                            DatabaseType.POSTGRESQL -> com.muxrotechnologies.muxrodatabase.util.DatabaseQRType.POSTGRESQL
                            DatabaseType.MONGODB -> com.muxrotechnologies.muxrodatabase.util.DatabaseQRType.MONGODB
                            DatabaseType.QDRANT -> com.muxrotechnologies.muxrodatabase.util.DatabaseQRType.QDRANT
                        },
                        host = creds.host,
                        port = creds.port,
                        database = creds.database,
                        username = creds.username,
                        password = creds.password,
                        apiKey = creds.apiKey
                    )
                    if (bitmap != null) {
                        qrCodesMap[type] = bitmap
                    }
                }

                _qrCodes.value = UiState.Success(qrCodesMap)
            } catch (e: Exception) {
                _qrCodes.value = UiState.Error(e.message ?: "Failed to generate QR codes", e)
            }
        }
    }

    fun getConnectionString(type: DatabaseType): String {
        return _connectionStrings.value.getDataOrNull()?.get(type) ?: ""
    }

    fun getCredentials(type: DatabaseType): DatabaseCredentials? {
        return _credentials.value.getDataOrNull()?.get(type)
    }

    fun getQRCode(type: DatabaseType): Bitmap? {
        return _qrCodes.value.getDataOrNull()?.get(type)
    }

    fun refresh() {
        loadConnectionInfo()
    }
}
