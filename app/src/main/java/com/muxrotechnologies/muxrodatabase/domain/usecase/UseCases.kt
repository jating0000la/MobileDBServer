package com.muxrotechnologies.muxrodatabase.domain.usecase

import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseType
import com.muxrotechnologies.muxrodatabase.domain.repository.BackupRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.ConfigRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.DatabaseRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.InstallationRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.LogRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.MonitoringRepository
import javax.inject.Inject

class GetDatabaseInstancesUseCase @Inject constructor(
    private val repository: DatabaseRepository
) {
    operator fun invoke() = repository.getAllInstances()
}

class StartDatabaseUseCase @Inject constructor(
    private val repository: DatabaseRepository
) {
    suspend operator fun invoke(type: DatabaseType) = repository.startDatabase(type)
}

class StopDatabaseUseCase @Inject constructor(
    private val repository: DatabaseRepository
) {
    suspend operator fun invoke(type: DatabaseType) = repository.stopDatabase(type)
}

class RestartDatabaseUseCase @Inject constructor(
    private val repository: DatabaseRepository
) {
    suspend operator fun invoke(type: DatabaseType) = repository.restartDatabase(type)
}

class GetConnectionStringUseCase @Inject constructor(
    private val repository: DatabaseRepository
) {
    suspend operator fun invoke(type: DatabaseType) = repository.getConnectionString(type)
}

class GetConfigUseCase @Inject constructor(
    private val repository: ConfigRepository
) {
    operator fun invoke() = repository.getConfig()
}

class UpdateConfigUseCase @Inject constructor(
    private val repository: ConfigRepository
) {
    suspend operator fun invoke(config: com.muxrotechnologies.muxrodatabase.domain.model.DatabaseConfig) {
        repository.updatePostgreSQLConfig(config)
        repository.updateMongoDBConfig(config)
        repository.updateQdrantConfig(config)
    }
}

class CreateBackupUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(type: DatabaseType) = repository.createBackup(type)
}

class RestoreBackupUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    suspend operator fun invoke(backupId: String) = repository.restoreBackup(backupId)
}

class GetBackupsUseCase @Inject constructor(
    private val repository: BackupRepository
) {
    operator fun invoke(type: DatabaseType? = null) = if (type != null) {
        repository.getBackupsByType(type)
    } else {
        repository.getAllBackups()
    }
}

class GetLogsUseCase @Inject constructor(
    private val repository: LogRepository
) {
    operator fun invoke(source: String? = null, query: String? = null) = when {
        query != null -> repository.searchLogs(query)
        source != null -> repository.getLogsBySource(source)
        else -> repository.getRecentLogs()
    }
}

class GetPerformanceMetricsUseCase @Inject constructor(
    private val repository: MonitoringRepository
) {
    operator fun invoke() = repository.getPerformanceMetrics()
}

class InstallSystemUseCase @Inject constructor(
    private val repository: InstallationRepository
) {
    fun isInstalled() = repository.isInstalled()
    suspend fun installRuntime() = repository.installRuntime()
    suspend fun installDatabases() = repository.installDatabases()
    suspend fun generateCredentials() = repository.generateCredentials()
    suspend fun configureServices() = repository.configureServices()
    suspend fun startServices() = repository.startServices()
}
