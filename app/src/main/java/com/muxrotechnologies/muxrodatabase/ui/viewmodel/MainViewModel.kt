package com.muxrotechnologies.muxrodatabase.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muxrotechnologies.muxrodatabase.domain.repository.InstallationRepository
import com.muxrotechnologies.muxrodatabase.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    application: Application,
    private val installationRepository: InstallationRepository
) : AndroidViewModel(application) {

    private val _isInstalled = MutableStateFlow(false)
    val isInstalled: StateFlow<Boolean> = _isInstalled.asStateFlow()

    private val _installationStep = MutableStateFlow(0)
    val installationStep: StateFlow<Int> = _installationStep.asStateFlow()

    private val _installationProgress = MutableStateFlow(0f)
    val installationProgress: StateFlow<Float> = _installationProgress.asStateFlow()

    private val _installationState = MutableStateFlow<UiState<Unit>>(UiState.Loading)
    val installationState: StateFlow<UiState<Unit>> = _installationState.asStateFlow()

    init {
        viewModelScope.launch {
            installationRepository.isInstalled().collect { installed ->
                _isInstalled.value = installed
            }
        }
    }

    fun startInstallation() {
        viewModelScope.launch {
            _installationState.value = UiState.Loading
            try {
                _installationStep.value = 1
                _installationProgress.value = 0.1f
                installationRepository.installRuntime().getOrElse { throw it }

                _installationStep.value = 2
                _installationProgress.value = 0.3f
                installationRepository.installDatabases().getOrElse { throw it }

                _installationStep.value = 3
                _installationProgress.value = 0.5f
                installationRepository.generateCredentials().getOrElse { throw it }

                _installationStep.value = 4
                _installationProgress.value = 0.7f
                installationRepository.configureServices().getOrElse { throw it }

                _installationStep.value = 5
                _installationProgress.value = 0.9f
                installationRepository.startServices().getOrElse { throw it }

                _installationStep.value = 6
                _installationProgress.value = 1.0f
                _installationState.value = UiState.Success(Unit)
            } catch (e: Exception) {
                _installationStep.value = -1
                _installationState.value = UiState.Error(e.message ?: "Installation failed", e)
            }
        }
    }
}
