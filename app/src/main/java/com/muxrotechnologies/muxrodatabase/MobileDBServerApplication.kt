package com.muxrotechnologies.muxrodatabase

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.muxrotechnologies.muxrodatabase.service.DatabaseService
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class MobileDBServerApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        startBackgroundService()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    private fun createNotificationChannels() {
        val notificationManager = getSystemService(NotificationManager::class.java)

        // Main service channel
        val serviceChannel = NotificationChannel(
            DatabaseService.CHANNEL_ID,
            "Database Server Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Keeps MobileDB Server running in background"
            setShowBadge(false)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }
        notificationManager.createNotificationChannel(serviceChannel)

        // Backup notification channel
        val backupChannel = NotificationChannel(
            "backup_channel",
            "Backup Notifications",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifications for backup operations"
        }
        notificationManager.createNotificationChannel(backupChannel)

        // Alert notification channel
        val alertChannel = NotificationChannel(
            "alert_channel",
            "Alert Notifications",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Important alerts and errors"
        }
        notificationManager.createNotificationChannel(alertChannel)
    }

    private fun startBackgroundService() {
        DatabaseService.startService(this)
    }
}
