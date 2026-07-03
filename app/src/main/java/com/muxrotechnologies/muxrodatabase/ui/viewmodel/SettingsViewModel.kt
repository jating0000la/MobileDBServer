package com.muxrotechnologies.muxrodatabase.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseConfig
import com.muxrotechnologies.muxrodatabase.domain.model.ResourceRecommendation
import com.muxrotechnologies.muxrodatabase.domain.repository.ConfigRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.MonitoringRepository
import com.muxrotechnologies.muxrodatabase.util.BiometricAuthManager
import com.muxrotechnologies.muxrodatabase.util.BiometricStatus
import com.muxrotechnologies.muxrodatabase.util.BatteryOptimizationStatus
import com.muxrotechnologies.muxrodatabase.util.ServiceManager
import com.muxrotechnologies.muxrodatabase.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    application: Application,
    private val configRepository: ConfigRepository,
    private val monitoringRepository: MonitoringRepository,
    private val biometricAuthManager: BiometricAuthManager,
    private val serviceManager: ServiceManager
) : AndroidViewModel(application) {

    private val _config = MutableStateFlow<UiState<DatabaseConfig>>(UiState.Loading)
    val config: StateFlow<UiState<DatabaseConfig>> = _config.asStateFlow()

    private val _recommendation = MutableStateFlow<UiState<ResourceRecommendation>>(UiState.Loading)
    val recommendation: StateFlow<UiState<ResourceRecommendation>> = _recommendation.asStateFlow()

    private val _biometricStatus = MutableStateFlow<BiometricStatus>(BiometricStatus.Unknown)
    val biometricStatus: StateFlow<BiometricStatus> = _biometricStatus.asStateFlow()

    private val _biometricEnabled = MutableStateFlow(false)
    val biometricEnabled: StateFlow<Boolean> = _biometricEnabled.asStateFlow()

    private val _serviceRunning = MutableStateFlow(false)
    val serviceRunning: StateFlow<Boolean> = _serviceRunning.asStateFlow()

    private val _batteryStatus = MutableStateFlow<BatteryOptimizationStatus>(BatteryOptimizationStatus.Normal)
    val batteryStatus: StateFlow<BatteryOptimizationStatus> = _batteryStatus.asStateFlow()

    private val _autoStartEnabled = MutableStateFlow(false)
    val autoStartEnabled: StateFlow<Boolean> = _autoStartEnabled.asStateFlow()

    init {
        loadConfig()
        generateRecommendation()
        loadBiometricStatus()
        loadServiceStatus()
        loadBatteryStatus()
    }

    private fun loadConfig() {
        viewModelScope.launch {
            try {
                configRepository.getConfig().collect { config ->
                    _config.value = UiState.Success(config)
                }
            } catch (e: Exception) {
                _config.value = UiState.Error(e.message ?: "Failed to load config", e)
            }
        }
    }

    private fun generateRecommendation() {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>()
                val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as android.app.ActivityManager
                val memInfo = android.app.ActivityManager.MemoryInfo()
                activityManager.getMemoryInfo(memInfo)

                val totalRam = memInfo.totalMem / (1024 * 1024)
                val recommendedPg = (totalRam * 0.15).toLong()
                val recommendedMongo = (totalRam * 0.1).toLong()
                val recommendedQdrant = (totalRam * 0.15).toLong()
                val remaining = totalRam - recommendedPg - recommendedMongo - recommendedQdrant

                _recommendation.value = UiState.Success(
                    ResourceRecommendation(
                        deviceRam = totalRam,
                        postgresqlMemory = "${recommendedPg}MB",
                        mongodbCache = "${recommendedMongo}MB",
                        qdrantMemory = "${recommendedQdrant}MB",
                        remainingMemory = "${remaining}MB"
                    )
                )
            } catch (e: Exception) {
                _recommendation.value = UiState.Error(e.message ?: "Failed to generate recommendation", e)
            }
        }
    }

    private fun loadBiometricStatus() {
        _biometricStatus.value = biometricAuthManager.getBiometricStatus()
    }

    private fun loadServiceStatus() {
        _serviceRunning.value = serviceManager.isServiceRunning()
    }

    private fun loadBatteryStatus() {
        _batteryStatus.value = serviceManager.getBatteryOptimizationStatus()
    }

    fun updateConfig(config: DatabaseConfig) {
        viewModelScope.launch {
            try {
                configRepository.updatePostgreSQLConfig(config)
                configRepository.updateMongoDBConfig(config)
                configRepository.updateQdrantConfig(config)
            } catch (e: Exception) {
                _config.value = UiState.Error(e.message ?: "Failed to update config", e)
            }
        }
    }

    fun toggleBiometric(enabled: Boolean) {
        _biometricEnabled.value = enabled
    }

    fun refreshBiometricStatus() {
        loadBiometricStatus()
    }

    fun startService() {
        serviceManager.startService()
        _serviceRunning.value = true
    }

    fun stopService() {
        serviceManager.stopService()
        _serviceRunning.value = false
    }

    fun requestBatteryOptimization(activity: ComponentActivity) {
        serviceManager.requestIgnoreBatteryOptimizations(activity)
    }

    fun openAutoStartSettings(activity: ComponentActivity) {
        serviceManager.openAutoStartSettings(activity)
    }

    fun refreshServiceStatus() {
        loadServiceStatus()
        loadBatteryStatus()
    }
}
