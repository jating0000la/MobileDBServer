package com.muxrotechnologies.muxrodatabase.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "database_instances")
data class DatabaseInstanceEntity(
    @PrimaryKey
    val id: String,
    val type: String,
    val status: String,
    val port: Int,
    val pid: Int? = null,
    val uptime: Long = 0L,
    val memoryUsage: Long = 0L,
    val cpuUsage: Float = 0f,
    val activeConnections: Int = 0,
    val errorMessage: String? = null
)

@Entity(tableName = "backups")
data class BackupEntity(
    @PrimaryKey
    val id: String,
    val databaseType: String,
    val fileName: String,
    val filePath: String,
    val fileSize: Long,
    val createdAt: Long,
    val isAutomatic: Boolean
)

@Entity(tableName = "logs")
data class LogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val level: String,
    val source: String,
    val message: String
)

@Entity(tableName = "database_credentials")
data class CredentialEntity(
    @PrimaryKey
    val id: String,
    val databaseType: String,
    val host: String,
    val port: Int,
    val database: String,
    val username: String,
    val password: String,
    val apiKey: String? = null
)
