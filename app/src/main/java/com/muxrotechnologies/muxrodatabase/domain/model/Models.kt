package com.muxrotechnologies.muxrodatabase.domain.model

enum class DatabaseType {
    POSTGRESQL,
    MONGODB,
    QDRANT
}

enum class DatabaseStatus {
    STOPPED,
    STARTING,
    RUNNING,
    STOPPING,
    ERROR
}

data class DatabaseInstance(
    val type: DatabaseType,
    val status: DatabaseStatus,
    val port: Int,
    val pid: Int? = null,
    val uptime: Long = 0L,
    val memoryUsage: Long = 0L,
    val cpuUsage: Float = 0f,
    val activeConnections: Int = 0,
    val errorMessage: String? = null
)

data class DatabaseCredentials(
    val host: String = "127.0.0.1",
    val port: Int,
    val database: String,
    val username: String,
    val password: String,
    val apiKey: String? = null
) {
    val postgresConnectionString: String
        get() = "postgresql://$username:$password@$host:$port/$database"

    val mongoConnectionString: String
        get() = "mongodb://$username:$password@$host:$port/$database"

    val qdrantUrl: String
        get() = "http://$host:$port"
}

data class DatabaseConfig(
    val postgresql: PostgreSQLConfig = PostgreSQLConfig(),
    val mongodb: MongoDBConfig = MongoDBConfig(),
    val qdrant: QdrantConfig = QdrantConfig()
)

data class PostgreSQLConfig(
    val port: Int = 5432,
    val sharedBuffers: String = "128MB",
    val workMem: String = "4MB",
    val maintenanceWorkMem: String = "64MB",
    val effectiveCacheSize: String = "512MB",
    val maxConnections: Int = 100,
    val parallelWorkers: Int = 2
)

data class MongoDBConfig(
    val port: Int = 27017,
    val wiredTigerCacheSize: String = "256MB",
    val maxConnections: Int = 100,
    val workerThreads: Int = 4
)

data class QdrantConfig(
    val port: Int = 6333,
    val memoryLimit: String = "512MB",
    val indexingThreads: Int = 2,
    val searchThreads: Int = 2,
    val apiKey: String = ""
)

data class DeviceInfo(
    val deviceName: String,
    val androidVersion: String,
    val ipAddress: String,
    val hostname: String,
    val cpuUsage: Float,
    val ramUsage: Float,
    val storageUsage: Float,
    val batteryLevel: Int,
    val batteryTemperature: Float,
    val uptime: Long
)

data class BackupInfo(
    val id: String,
    val databaseType: DatabaseType,
    val fileName: String,
    val filePath: String,
    val fileSize: Long,
    val createdAt: Long,
    val isAutomatic: Boolean
)

data class LogEntry(
    val timestamp: Long,
    val level: LogLevel,
    val source: String,
    val message: String
)

enum class LogLevel {
    DEBUG, INFO, WARNING, ERROR
}

data class NetworkInfo(
    val localIp: String,
    val hostname: String,
    val wifiStatus: Boolean,
    val ethernetStatus: Boolean,
    val ports: List<PortInfo>
)

data class PortInfo(
    val port: Int,
    val service: String,
    val isActive: Boolean
)

data class PerformanceMetrics(
    val cpuUsage: Float,
    val ramUsage: Float,
    val readSpeed: Long,
    val writeSpeed: Long,
    val networkIn: Long,
    val networkOut: Long,
    val activeConnections: Int,
    val slowQueries: Int,
    val errors: Int
)

data class ResourceRecommendation(
    val deviceRam: Long,
    val postgresqlMemory: String,
    val mongodbCache: String,
    val qdrantMemory: String,
    val remainingMemory: String
)
