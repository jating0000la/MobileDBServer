package com.muxrotechnologies.muxrodatabase.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val IS_INSTALLED = booleanPreferencesKey("is_installed")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val AUTO_START = booleanPreferencesKey("auto_start")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        
        val PG_PORT = intPreferencesKey("pg_port")
        val PG_SHARED_BUFFERS = stringPreferencesKey("pg_shared_buffers")
        val PG_WORK_MEM = stringPreferencesKey("pg_work_mem")
        val PG_MAINTENANCE_WORK_MEM = stringPreferencesKey("pg_maintenance_work_mem")
        val PG_EFFECTIVE_CACHE_SIZE = stringPreferencesKey("pg_effective_cache_size")
        val PG_MAX_CONNECTIONS = intPreferencesKey("pg_max_connections")
        val PG_PARALLEL_WORKERS = intPreferencesKey("pg_parallel_workers")
        
        val MONGO_PORT = intPreferencesKey("mongo_port")
        val MONGO_CACHE_SIZE = stringPreferencesKey("mongo_cache_size")
        val MONGO_MAX_CONNECTIONS = intPreferencesKey("mongo_max_connections")
        val MONGO_WORKER_THREADS = intPreferencesKey("mongo_worker_threads")
        
        val QDRANT_PORT = intPreferencesKey("qdrant_port")
        val QDRANT_MEMORY_LIMIT = stringPreferencesKey("qdrant_memory_limit")
        val QDRANT_INDEXING_THREADS = intPreferencesKey("qdrant_indexing_threads")
        val QDRANT_SEARCH_THREADS = intPreferencesKey("qdrant_search_threads")
        
        val LAST_BACKUP_TIME = longPreferencesKey("last_backup_time")
        val AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
        val AUTO_BACKUP_INTERVAL = intPreferencesKey("auto_backup_interval")
    }

    val isInstalled: Flow<Boolean> = context.dataStore.data.map { it[Keys.IS_INSTALLED] ?: false }
    val darkMode: Flow<Boolean> = context.dataStore.data.map { it[Keys.DARK_MODE] ?: true }
    val autoStart: Flow<Boolean> = context.dataStore.data.map { it[Keys.AUTO_START] ?: true }
    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.NOTIFICATIONS_ENABLED] ?: true }

    val pgPort: Flow<Int> = context.dataStore.data.map { it[Keys.PG_PORT] ?: 5432 }
    val pgSharedBuffers: Flow<String> = context.dataStore.data.map { it[Keys.PG_SHARED_BUFFERS] ?: "128MB" }
    val pgWorkMem: Flow<String> = context.dataStore.data.map { it[Keys.PG_WORK_MEM] ?: "4MB" }
    val pgMaintenanceWorkMem: Flow<String> = context.dataStore.data.map { it[Keys.PG_MAINTENANCE_WORK_MEM] ?: "64MB" }
    val pgEffectiveCacheSize: Flow<String> = context.dataStore.data.map { it[Keys.PG_EFFECTIVE_CACHE_SIZE] ?: "512MB" }
    val pgMaxConnections: Flow<Int> = context.dataStore.data.map { it[Keys.PG_MAX_CONNECTIONS] ?: 100 }
    val pgParallelWorkers: Flow<Int> = context.dataStore.data.map { it[Keys.PG_PARALLEL_WORKERS] ?: 2 }

    val mongoPort: Flow<Int> = context.dataStore.data.map { it[Keys.MONGO_PORT] ?: 27017 }
    val mongoCacheSize: Flow<String> = context.dataStore.data.map { it[Keys.MONGO_CACHE_SIZE] ?: "256MB" }
    val mongoMaxConnections: Flow<Int> = context.dataStore.data.map { it[Keys.MONGO_MAX_CONNECTIONS] ?: 100 }
    val mongoWorkerThreads: Flow<Int> = context.dataStore.data.map { it[Keys.MONGO_WORKER_THREADS] ?: 4 }

    val qdrantPort: Flow<Int> = context.dataStore.data.map { it[Keys.QDRANT_PORT] ?: 6333 }
    val qdrantMemoryLimit: Flow<String> = context.dataStore.data.map { it[Keys.QDRANT_MEMORY_LIMIT] ?: "512MB" }
    val qdrantIndexingThreads: Flow<Int> = context.dataStore.data.map { it[Keys.QDRANT_INDEXING_THREADS] ?: 2 }
    val qdrantSearchThreads: Flow<Int> = context.dataStore.data.map { it[Keys.QDRANT_SEARCH_THREADS] ?: 2 }

    val lastBackupTime: Flow<Long> = context.dataStore.data.map { it[Keys.LAST_BACKUP_TIME] ?: 0L }
    val autoBackupEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.AUTO_BACKUP_ENABLED] ?: false }
    val autoBackupInterval: Flow<Int> = context.dataStore.data.map { it[Keys.AUTO_BACKUP_INTERVAL] ?: 24 }

    suspend fun setInstalled(value: Boolean) {
        context.dataStore.edit { it[Keys.IS_INSTALLED] = value }
    }

    suspend fun setDarkMode(value: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = value }
    }

    suspend fun setAutoStart(value: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_START] = value }
    }

    suspend fun setNotificationsEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = value }
    }

    suspend fun setPgPort(port: Int) {
        context.dataStore.edit { it[Keys.PG_PORT] = port }
    }

    suspend fun setPgSharedBuffers(value: String) {
        context.dataStore.edit { it[Keys.PG_SHARED_BUFFERS] = value }
    }

    suspend fun setPgWorkMem(value: String) {
        context.dataStore.edit { it[Keys.PG_WORK_MEM] = value }
    }

    suspend fun setPgMaintenanceWorkMem(value: String) {
        context.dataStore.edit { it[Keys.PG_MAINTENANCE_WORK_MEM] = value }
    }

    suspend fun setPgEffectiveCacheSize(value: String) {
        context.dataStore.edit { it[Keys.PG_EFFECTIVE_CACHE_SIZE] = value }
    }

    suspend fun setPgMaxConnections(value: Int) {
        context.dataStore.edit { it[Keys.PG_MAX_CONNECTIONS] = value }
    }

    suspend fun setPgParallelWorkers(value: Int) {
        context.dataStore.edit { it[Keys.PG_PARALLEL_WORKERS] = value }
    }

    suspend fun setMongoPort(port: Int) {
        context.dataStore.edit { it[Keys.MONGO_PORT] = port }
    }

    suspend fun setMongoCacheSize(value: String) {
        context.dataStore.edit { it[Keys.MONGO_CACHE_SIZE] = value }
    }

    suspend fun setMongoMaxConnections(value: Int) {
        context.dataStore.edit { it[Keys.MONGO_MAX_CONNECTIONS] = value }
    }

    suspend fun setMongoWorkerThreads(value: Int) {
        context.dataStore.edit { it[Keys.MONGO_WORKER_THREADS] = value }
    }

    suspend fun setQdrantPort(port: Int) {
        context.dataStore.edit { it[Keys.QDRANT_PORT] = port }
    }

    suspend fun setQdrantMemoryLimit(value: String) {
        context.dataStore.edit { it[Keys.QDRANT_MEMORY_LIMIT] = value }
    }

    suspend fun setQdrantIndexingThreads(value: Int) {
        context.dataStore.edit { it[Keys.QDRANT_INDEXING_THREADS] = value }
    }

    suspend fun setQdrantSearchThreads(value: Int) {
        context.dataStore.edit { it[Keys.QDRANT_SEARCH_THREADS] = value }
    }

    suspend fun setLastBackupTime(time: Long) {
        context.dataStore.edit { it[Keys.LAST_BACKUP_TIME] = time }
    }

    suspend fun setAutoBackupEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_BACKUP_ENABLED] = value }
    }

    suspend fun setAutoBackupInterval(hours: Int) {
        context.dataStore.edit { it[Keys.AUTO_BACKUP_INTERVAL] = hours }
    }
}
