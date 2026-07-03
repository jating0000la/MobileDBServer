package com.muxrotechnologies.muxrodatabase.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.muxrotechnologies.muxrodatabase.data.local.dao.BackupDao
import com.muxrotechnologies.muxrodatabase.data.local.dao.CredentialDao
import com.muxrotechnologies.muxrodatabase.data.local.dao.DatabaseInstanceDao
import com.muxrotechnologies.muxrodatabase.data.local.dao.LogDao
import com.muxrotechnologies.muxrodatabase.data.model.BackupEntity
import com.muxrotechnologies.muxrodatabase.data.model.CredentialEntity
import com.muxrotechnologies.muxrodatabase.data.model.DatabaseInstanceEntity
import com.muxrotechnologies.muxrodatabase.data.model.LogEntity

@Database(
    entities = [
        DatabaseInstanceEntity::class,
        BackupEntity::class,
        LogEntity::class,
        CredentialEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MobileDBServerDatabase : RoomDatabase() {
    abstract fun databaseInstanceDao(): DatabaseInstanceDao
    abstract fun backupDao(): BackupDao
    abstract fun logDao(): LogDao
    abstract fun credentialDao(): CredentialDao

    companion object {
        const val DATABASE_NAME = "mobiledb_server.db"
    }
}
