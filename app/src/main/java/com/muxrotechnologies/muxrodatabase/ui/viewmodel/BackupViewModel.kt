package com.muxrotechnologies.muxrodatabase.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muxrotechnologies.muxrodatabase.domain.model.BackupInfo
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseType
import com.muxrotechnologies.muxrodatabase.domain.repository.BackupRepository
import com.muxrotechnologies.muxrodatabase.util.OperationState
import com.muxrotechnologies.muxrodatabase.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BackupViewModel @Inject constructor(
    private val backupRepository: BackupRepository
) : ViewModel() {

    private val _backups = MutableStateFlow<UiState<List<BackupInfo>>>(UiState.Loading)
    val backups: StateFlow<UiState<List<BackupInfo>>> = _backups.asStateFlow()

    private val _operationState = MutableStateFlow<OperationState>(OperationState.Idle)
    val operationState: StateFlow<OperationState> = _operationState.asStateFlow()

    init {
        loadBackups()
    }

    private fun loadBackups() {
        viewModelScope.launch {
            try {
                backupRepository.getAllBackups().collect { backups ->
                    _backups.value = UiState.Success(backups)
                }
            } catch (e: Exception) {
                _backups.value = UiState.Error(e.message ?: "Failed to load backups", e)
            }
        }
    }

    fun createBackup(type: DatabaseType) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            backupRepository.createBackup(type)
                .onSuccess {
                    _operationState.value = OperationState.Success
                    loadBackups()
                }
                .onFailure {
                    _operationState.value = OperationState.Error(it.message ?: "Backup failed")
                }
        }
    }

    fun restoreBackup(backupId: String) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            backupRepository.restoreBackup(backupId)
                .onSuccess {
                    _operationState.value = OperationState.Success
                }
                .onFailure {
                    _operationState.value = OperationState.Error(it.message ?: "Restore failed")
                }
        }
    }

    fun deleteBackup(backupId: String) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            backupRepository.deleteBackup(backupId)
                .onSuccess {
                    _operationState.value = OperationState.Success
                    loadBackups()
                }
                .onFailure {
                    _operationState.value = OperationState.Error(it.message ?: "Delete failed")
                }
        }
    }

    fun exportBackup(backupId: String) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            backupRepository.exportBackup(backupId)
                .onSuccess {
                    _operationState.value = OperationState.Success
                }
                .onFailure {
                    _operationState.value = OperationState.Error(it.message ?: "Export failed")
                }
        }
    }

    fun importBackup(filePath: String) {
        viewModelScope.launch {
            _operationState.value = OperationState.Loading
            backupRepository.importBackup(filePath)
                .onSuccess {
                    _operationState.value = OperationState.Success
                    loadBackups()
                }
                .onFailure {
                    _operationState.value = OperationState.Error(it.message ?: "Import failed")
                }
        }
    }

    fun resetOperationState() {
        _operationState.value = OperationState.Idle
    }
}
