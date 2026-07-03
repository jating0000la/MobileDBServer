package com.muxrotechnologies.muxrodatabase.domain.repository

import com.muxrotechnologies.muxrodatabase.domain.model.BackupInfo
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseConfig
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseCredentials
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseInstance
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseType
import com.muxrotechnologies.muxrodatabase.domain.model.LogEntry
import com.muxrotechnologies.muxrodatabase.domain.model.PerformanceMetrics
import kotlinx.coroutines.flow.Flow

interface DatabaseRepository {
    fun getAllInstances(): Flow<List<DatabaseInstance>>
    suspend fun getInstance(type: DatabaseType): DatabaseInstance?
    suspend fun startDatabase(type: DatabaseType): Result<Unit>
    suspend fun stopDatabase(type: DatabaseType): Result<Unit>
    suspend fun restartDatabase(type: DatabaseType): Result<Unit>
    suspend fun getCredentials(type: DatabaseType): DatabaseCredentials?
    suspend fun getConnectionString(type: DatabaseType): String
}

interface ConfigRepository {
    fun getConfig(): Flow<DatabaseConfig>
    suspend fun updatePostgreSQLConfig(config: DatabaseConfig)
    suspend fun updateMongoDBConfig(config: DatabaseConfig)
    suspend fun updateQdrantConfig(config: DatabaseConfig)
}

interface BackupRepository {
    fun getAllBackups(): Flow<List<BackupInfo>>
    fun getBackupsByType(type: DatabaseType): Flow<List<BackupInfo>>
    suspend fun createBackup(type: DatabaseType): Result<BackupInfo>
    suspend fun restoreBackup(backupId: String): Result<Unit>
    suspend fun deleteBackup(backupId: String): Result<Unit>
    suspend fun exportBackup(backupId: String): Result<String>
    suspend fun importBackup(filePath: String): Result<BackupInfo>
}

interface LogRepository {
    fun getRecentLogs(limit: Int = 100): Flow<List<LogEntry>>
    fun getLogsBySource(source: String): Flow<List<LogEntry>>
    fun searchLogs(query: String): Flow<List<LogEntry>>
    suspend fun addLog(entry: LogEntry)
    suspend fun clearLogs()
}

interface MonitoringRepository {
    fun getPerformanceMetrics(): Flow<PerformanceMetrics>
    suspend fun getCpuUsage(): Float
    suspend fun getRamUsage(): Float
    suspend fun getStorageUsage(): Float
    suspend fun getNetworkStats(): Pair<Long, Long>
}

interface InstallationRepository {
    fun isInstalled(): Flow<Boolean>
    suspend fun installRuntime(): Result<Unit>
    suspend fun installDatabases(): Result<Unit>
    suspend fun generateCredentials(): Result<Unit>
    suspend fun configureServices(): Result<Unit>
    suspend fun startServices(): Result<Unit>
}
