package com.muxrotechnologies.muxrodatabase.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseInstance
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseType
import com.muxrotechnologies.muxrodatabase.domain.model.DeviceInfo
import com.muxrotechnologies.muxrodatabase.domain.model.PerformanceMetrics
import com.muxrotechnologies.muxrodatabase.domain.repository.BackupRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.DatabaseRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.MonitoringRepository
import com.muxrotechnologies.muxrodatabase.util.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.Inet4Address
import java.net.NetworkInterface
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    application: Application,
    private val databaseRepository: DatabaseRepository,
    private val monitoringRepository: MonitoringRepository,
    private val backupRepository: BackupRepository
) : AndroidViewModel(application) {

    private val _deviceInfo = MutableStateFlow<UiState<DeviceInfo>>(UiState.Loading)
    val deviceInfo: StateFlow<UiState<DeviceInfo>> = _deviceInfo.asStateFlow()

    private val _databaseInstances = MutableStateFlow<UiState<List<DatabaseInstance>>>(UiState.Loading)
    val databaseInstances: StateFlow<UiState<List<DatabaseInstance>>> = _databaseInstances.asStateFlow()

    private val _performanceMetrics = MutableStateFlow<UiState<PerformanceMetrics>>(UiState.Loading)
    val performanceMetrics: StateFlow<UiState<PerformanceMetrics>> = _performanceMetrics.asStateFlow()

    init {
        loadDeviceInfo()
        loadDatabaseInstances()
        startMonitoring()
    }

    private fun loadDeviceInfo() {
        viewModelScope.launch {
            try {
                val context = getApplication<Application>()
                val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager

                val ip = getDeviceIp()
                val hostname = try {
                    Inet4Address.getLocalHost().hostName
                } catch (e: Exception) {
                    "localhost"
                }

                _deviceInfo.value = UiState.Success(
                    DeviceInfo(
                        deviceName = Build.MODEL,
                        androidVersion = Build.VERSION.RELEASE,
                        ipAddress = ip,
                        hostname = hostname,
                        cpuUsage = monitoringRepository.getCpuUsage(),
                        ramUsage = monitoringRepository.getRamUsage(),
                        storageUsage = monitoringRepository.getStorageUsage(),
                        batteryLevel = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY),
                        batteryTemperature = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).toFloat(),
                        uptime = System.currentTimeMillis() / 1000
                    )
                )
            } catch (e: Exception) {
                _deviceInfo.value = UiState.Error(e.message ?: "Failed to load device info", e)
            }
        }
    }

    private fun loadDatabaseInstances() {
        viewModelScope.launch {
            try {
                databaseRepository.getAllInstances().collect { instances ->
                    _databaseInstances.value = UiState.Success(instances)
                }
            } catch (e: Exception) {
                _databaseInstances.value = UiState.Error(e.message ?: "Failed to load databases", e)
            }
        }
    }

    private fun startMonitoring() {
        viewModelScope.launch {
            try {
                monitoringRepository.getPerformanceMetrics().collect { metrics ->
                    _performanceMetrics.value = UiState.Success(metrics)
                }
            } catch (e: Exception) {
                _performanceMetrics.value = UiState.Error(e.message ?: "Failed to load metrics", e)
            }
        }
    }

    private fun getDeviceIp(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val networkInterface = interfaces.nextElement()
                val addresses = networkInterface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val address = addresses.nextElement()
                    if (!address.isLoopbackAddress && address is Inet4Address) {
                        return address.hostAddress ?: "0.0.0.0"
                    }
                }
            }
        } catch (e: Exception) {
            // ignore
        }
        return "0.0.0.0"
    }

    fun restartDatabase(type: DatabaseType) {
        viewModelScope.launch {
            databaseRepository.restartDatabase(type)
        }
    }

    fun stopDatabase(type: DatabaseType) {
        viewModelScope.launch {
            databaseRepository.stopDatabase(type)
        }
    }

    fun startDatabase(type: DatabaseType) {
        viewModelScope.launch {
            databaseRepository.startDatabase(type)
        }
    }

    fun refreshData() {
        loadDeviceInfo()
        loadDatabaseInstances()
    }
}
