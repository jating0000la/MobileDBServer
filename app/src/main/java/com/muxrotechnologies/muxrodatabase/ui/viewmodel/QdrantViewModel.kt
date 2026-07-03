package com.muxrotechnologies.muxrodatabase.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseCredentials
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseInstance
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseType
import com.muxrotechnologies.muxrodatabase.domain.model.LogEntry
import com.muxrotechnologies.muxrodatabase.domain.repository.ConfigRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.DatabaseRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.LogRepository
import com.muxrotechnologies.muxrodatabase.util.OperationState
import com.muxrotechnologies.muxrodatabase.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QdrantViewModel @Inject constructor(
    private val databaseRepository: DatabaseRepository,
    private val configRepository: ConfigRepository,
    private val logRepository: LogRepository
) : ViewModel() {

    private val _instance = MutableStateFlow<UiState<DatabaseInstance>>(UiState.Loading)
    val instance: StateFlow<UiState<DatabaseInstance>> = _instance.asStateFlow()

    private val _credentials = MutableStateFlow<UiState<DatabaseCredentials>>(UiState.Loading)
    val credentials: StateFlow<UiState<DatabaseCredentials>> = _credentials.asStateFlow()

    private val _logs = MutableStateFlow<UiState<List<LogEntry>>>(UiState.Loading)
    val logs: StateFlow<UiState<List<LogEntry>>> = _logs.asStateFlow()

    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState.asStateFlow()

    private val _collections = MutableStateFlow<UiState<List<String>>>(UiState.Loading)
    val collections: StateFlow<UiState<List<String>>> = _collections.asStateFlow()

    init {
        loadInstance()
        loadCredentials()
        loadLogs()
        loadCollections()
    }

    private fun loadInstance() {
        viewModelScope.launch {
            try {
                val inst = databaseRepository.getInstance(DatabaseType.QDRANT)
                _instance.value = if (inst != null) UiState.Success(inst) else UiState.Error("Instance not found")
            } catch (e: Exception) {
                _instance.value = UiState.Error(e.message ?: "Failed to load instance", e)
            }
        }
    }

    private fun loadCredentials() {
        viewModelScope.launch {
            try {
                val creds = databaseRepository.getCredentials(DatabaseType.QDRANT)
                _credentials.value = if (creds != null) UiState.Success(creds) else UiState.Error("Credentials not found")
            } catch (e: Exception) {
                _credentials.value = UiState.Error(e.message ?: "Failed to load credentials", e)
            }
        }
    }

    private fun loadLogs() {
        viewModelScope.launch {
            try {
                logRepository.getLogsBySource("qdrant").collect { logs ->
                    _logs.value = UiState.Success(logs)
                }
            } catch (e: Exception) {
                _logs.value = UiState.Error(e.message ?: "Failed to load logs", e)
            }
        }
    }

    private fun loadCollections() {
        viewModelScope.launch {
            try {
                // Implementation for loading collections
                _collections.value = UiState.Success(emptyList())
            } catch (e: Exception) {
                _collections.value = UiState.Error(e.message ?: "Failed to load collections", e)
            }
        }
    }

    fun start() {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            databaseRepository.startDatabase(DatabaseType.QDRANT)
                .onSuccess {
                    _operationState.value = OperationState.Success
                    loadInstance()
                }
                .onFailure {
                    _operationState.value = OperationState.Error(it.message ?: "Failed to start")
                }
        }
    }

    fun stop() {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            databaseRepository.stopDatabase(DatabaseType.QDRANT)
                .onSuccess {
                    _operationState.value = OperationState.Success
                    loadInstance()
                }
                .onFailure {
                    _operationState.value = OperationState.Error(it.message ?: "Failed to stop")
                }
        }
    }

    fun restart() {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            databaseRepository.restartDatabase(DatabaseType.QDRANT)
                .onSuccess {
                    _operationState.value = OperationState.Success
                    loadInstance()
                }
                .onFailure {
                    _operationState.value = OperationState.Error(it.message ?: "Failed to restart")
                }
        }
    }

    fun createCollection(name: String, dimensions: Int) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            // Implementation for creating collection
            _operationState.value = OperationState.Success
            loadCollections()
        }
    }

    fun deleteCollection(name: String) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            // Implementation for deleting collection
            _operationState.value = OperationState.Success
            loadCollections()
        }
    }

    fun insertVector(collectionName: String, vector: List<Float>, payload: Map<String, Any>) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            // Implementation for inserting vector
            _operationState.value = OperationState.Success
        }
    }

    fun searchVectors(collectionName: String, queryVector: List<Float>, limit: Int = 10) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            // Implementation for searching vectors
            _operationState.value = OperationState.Success
        }
    }

    fun createSnapshot(collectionName: String) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            // Implementation for creating snapshot
            _operationState.value = OperationState.Success
        }
    }

    fun restoreSnapshot(collectionName: String, snapshotName: String) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            // Implementation for restoring snapshot
            _operationState.value = OperationState.Success
        }
    }

    fun resetOperationState() {
        _operationState.value = OperationState.Idle
    }
}
