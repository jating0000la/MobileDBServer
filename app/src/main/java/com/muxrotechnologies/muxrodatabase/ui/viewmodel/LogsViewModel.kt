package com.muxrotechnologies.muxrodatabase.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muxrotechnologies.muxrodatabase.domain.model.LogEntry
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
class LogsViewModel @Inject constructor(
    private val logRepository: LogRepository
) : ViewModel() {

    private val _logs = MutableStateFlow<UiState<List<LogEntry>>>(UiState.Loading)
    val logs: StateFlow<UiState<List<LogEntry>>> = _logs.asStateFlow()

    private val _selectedSource = MutableStateFlow<String?>(null)
    val selectedSource: StateFlow<String?> = _selectedSource.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState.asStateFlow()

    init {
        loadLogs()
    }

    private fun loadLogs() {
        viewModelScope.launch {
            try {
                logRepository.getRecentLogs().collect { logs ->
                    _logs.value = UiState.Success(logs)
                }
            } catch (e: Exception) {
                _logs.value = UiState.Error(e.message ?: "Failed to load logs", e)
            }
        }
    }

    fun filterBySource(source: String?) {
        _selectedSource.value = source
        viewModelScope.launch {
            try {
                if (source == null) {
                    logRepository.getRecentLogs().collect { logs ->
                        _logs.value = UiState.Success(logs)
                    }
                } else {
                    logRepository.getLogsBySource(source).collect { logs ->
                        _logs.value = UiState.Success(logs)
                    }
                }
            } catch (e: Exception) {
                _logs.value = UiState.Error(e.message ?: "Failed to filter logs", e)
            }
        }
    }

    fun search(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            try {
                if (query.isBlank()) {
                    logRepository.getRecentLogs().collect { logs ->
                        _logs.value = UiState.Success(logs)
                    }
                } else {
                    logRepository.searchLogs(query).collect { logs ->
                        _logs.value = UiState.Success(logs)
                    }
                }
            } catch (e: Exception) {
                _logs.value = UiState.Error(e.message ?: "Failed to search logs", e)
            }
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            try {
                logRepository.clearLogs()
                _operationState.value = OperationState.Success
            } catch (e: Exception) {
                _operationState.value = OperationState.Error(e.message ?: "Failed to clear logs")
            }
        }
    }

    fun resetOperationState() {
        _operationState.value = OperationState.Idle
    }
}
