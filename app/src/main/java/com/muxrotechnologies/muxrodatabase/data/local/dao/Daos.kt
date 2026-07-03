package com.muxrotechnologies.muxrodatabase.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.muxrotechnologies.muxrodatabase.data.model.BackupEntity
import com.muxrotechnologies.muxrodatabase.data.model.CredentialEntity
import com.muxrotechnologies.muxrodatabase.data.model.DatabaseInstanceEntity
import com.muxrotechnologies.muxrodatabase.data.model.LogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DatabaseInstanceDao {
    @Query("SELECT * FROM database_instances")
    fun getAllInstances(): Flow<List<DatabaseInstanceEntity>>

    @Query("SELECT * FROM database_instances WHERE id = :id")
    suspend fun getInstanceById(id: String): DatabaseInstanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstance(instance: DatabaseInstanceEntity)

    @Update
    suspend fun updateInstance(instance: DatabaseInstanceEntity)

    @Delete
    suspend fun deleteInstance(instance: DatabaseInstanceEntity)

    @Query("UPDATE database_instances SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)
}

@Dao
interface BackupDao {
    @Query("SELECT * FROM backups ORDER BY createdAt DESC")
    fun getAllBackups(): Flow<List<BackupEntity>>

    @Query("SELECT * FROM backups WHERE databaseType = :type ORDER BY createdAt DESC")
    fun getBackupsByType(type: String): Flow<List<BackupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackup(backup: BackupEntity)

    @Delete
    suspend fun deleteBackup(backup: BackupEntity)

    @Query("DELETE FROM backups WHERE id = :id")
    suspend fun deleteBackupById(id: String)
}

@Dao
interface LogDao {
    @Query("SELECT * FROM logs ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 100): Flow<List<LogEntity>>

    @Query("SELECT * FROM logs WHERE source = :source ORDER BY timestamp DESC")
    fun getLogsBySource(source: String): Flow<List<LogEntity>>

    @Query("SELECT * FROM logs WHERE level = :level ORDER BY timestamp DESC")
    fun getLogsByLevel(level: String): Flow<List<LogEntity>>

    @Query("SELECT * FROM logs WHERE message LIKE '%' || :query || '%' ORDER BY timestamp DESC")
    fun searchLogs(query: String): Flow<List<LogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: LogEntity)

    @Query("DELETE FROM logs WHERE timestamp < :timestamp")
    suspend fun deleteOldLogs(timestamp: Long)

    @Query("DELETE FROM logs")
    suspend fun clearLogs()
}

@Dao
interface CredentialDao {
    @Query("SELECT * FROM database_credentials")
    fun getAllCredentials(): Flow<List<CredentialEntity>>

    @Query("SELECT * FROM database_credentials WHERE databaseType = :type")
    suspend fun getCredentialByType(type: String): CredentialEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCredential(credential: CredentialEntity)

    @Update
    suspend fun updateCredential(credential: CredentialEntity)

    @Delete
    suspend fun deleteCredential(credential: CredentialEntity)
}
