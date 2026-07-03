package com.muxrotechnologies.muxrodatabase.di

import android.content.Context
import androidx.room.Room
import com.muxrotechnologies.muxrodatabase.data.local.dao.BackupDao
import com.muxrotechnologies.muxrodatabase.data.local.dao.CredentialDao
import com.muxrotechnologies.muxrodatabase.data.local.dao.DatabaseInstanceDao
import com.muxrotechnologies.muxrodatabase.data.local.dao.LogDao
import com.muxrotechnologies.muxrodatabase.data.local.database.MobileDBServerDatabase
import com.muxrotechnologies.muxrodatabase.data.local.datastore.SettingsDataStore
import com.muxrotechnologies.muxrodatabase.data.repository.BackupRepositoryImpl
import com.muxrotechnologies.muxrodatabase.data.repository.ConfigRepositoryImpl
import com.muxrotechnologies.muxrodatabase.data.repository.DatabaseRepositoryImpl
import com.muxrotechnologies.muxrodatabase.data.repository.InstallationRepositoryImpl
import com.muxrotechnologies.muxrodatabase.data.repository.LogRepositoryImpl
import com.muxrotechnologies.muxrodatabase.data.repository.MonitoringRepositoryImpl
import com.muxrotechnologies.muxrodatabase.domain.repository.BackupRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.ConfigRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.DatabaseRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.InstallationRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.LogRepository
import com.muxrotechnologies.muxrodatabase.domain.repository.MonitoringRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MobileDBServerDatabase {
        return Room.databaseBuilder(
            context,
            MobileDBServerDatabase::class.java,
            MobileDBServerDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideDatabaseInstanceDao(database: MobileDBServerDatabase): DatabaseInstanceDao {
        return database.databaseInstanceDao()
    }

    @Provides
    fun provideBackupDao(database: MobileDBServerDatabase): BackupDao {
        return database.backupDao()
    }

    @Provides
    fun provideLogDao(database: MobileDBServerDatabase): LogDao {
        return database.logDao()
    }

    @Provides
    fun provideCredentialDao(database: MobileDBServerDatabase): CredentialDao {
        return database.credentialDao()
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDatabaseRepository(impl: DatabaseRepositoryImpl): DatabaseRepository

    @Binds
    @Singleton
    abstract fun bindConfigRepository(impl: ConfigRepositoryImpl): ConfigRepository

    @Binds
    @Singleton
    abstract fun bindBackupRepository(impl: BackupRepositoryImpl): BackupRepository

    @Binds
    @Singleton
    abstract fun bindLogRepository(impl: LogRepositoryImpl): LogRepository

    @Binds
    @Singleton
    abstract fun bindMonitoringRepository(impl: MonitoringRepositoryImpl): MonitoringRepository

    @Binds
    @Singleton
    abstract fun bindInstallationRepository(impl: InstallationRepositoryImpl): InstallationRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSettingsDataStore(@ApplicationContext context: Context): SettingsDataStore {
        return SettingsDataStore(context)
    }
}
