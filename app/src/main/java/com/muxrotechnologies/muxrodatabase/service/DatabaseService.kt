package com.muxrotechnologies.muxrodatabase.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.muxrotechnologies.muxrodatabase.MainActivity
import com.muxrotechnologies.muxrodatabase.R
import com.muxrotechnologies.muxrodatabase.domain.model.DatabaseType
import com.muxrotechnologies.muxrodatabase.domain.repository.DatabaseRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DatabaseService : Service() {

    @Inject
    lateinit var databaseRepository: DatabaseRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var wakeLock: PowerManager.WakeLock? = null
    private var monitoringJob: Job? = null

    companion object {
        const val CHANNEL_ID = "mobiledb_service_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START = "com.muxrotechnologies.muxrodatabase.START_SERVICE"
        const val ACTION_STOP = "com.muxrotechnologies.muxrodatabase.STOP_SERVICE"
        const val ACTION_RESTART = "com.muxrotechnologies.muxrodatabase.RESTART_SERVICE"
        const val ACTION_START_DATABASES = "com.muxrotechnologies.muxrodatabase.START_DATABASES"
        const val ACTION_STOP_DATABASES = "com.muxrotechnologies.muxrodatabase.STOP_DATABASES"
        const val ACTION_STATUS = "com.muxrotechnologies.muxrodatabase.STATUS"

        private const val WAKELOCK_TAG = "MobileDBServer::ServiceWakeLock"
        private const val NOTIFICATION_UPDATE_INTERVAL = 30_000L

        fun startService(context: Context) {
            val intent = Intent(context, DatabaseService::class.java).apply {
                action = ACTION_START
            }
            context.startForegroundService(intent)
        }

        fun stopService(context: Context) {
            val intent = Intent(context, DatabaseService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }

        fun startDatabases(context: Context) {
            val intent = Intent(context, DatabaseService::class.java).apply {
                action = ACTION_START_DATABASES
            }
            context.startService(intent)
        }

        fun stopDatabases(context: Context) {
            val intent = Intent(context, DatabaseService::class.java).apply {
                action = ACTION_STOP_DATABASES
            }
            context.startService(intent)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        acquireWakeLock()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                startForeground(NOTIFICATION_ID, createNotification("Service starting..."), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
                startMonitoring()
                startDatabaseServices()
            }
            ACTION_STOP -> {
                stopMonitoring()
                stopDatabaseServices()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_RESTART -> {
                stopMonitoring()
                stopDatabaseServices()
                serviceScope.launch {
                    delay(1000)
                    startDatabaseServices()
                    startMonitoring()
                }
            }
            ACTION_START_DATABASES -> {
                startDatabaseServices()
            }
            ACTION_STOP_DATABASES -> {
                stopDatabaseServices()
            }
            ACTION_STATUS -> {
                updateNotification()
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        stopMonitoring()
        releaseWakeLock()
        serviceScope.cancel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Database Server Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Keeps MobileDB Server running in background"
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(contentText: String): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val startDatabasesPendingIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, DatabaseService::class.java).apply { action = ACTION_START_DATABASES },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopDatabasesPendingIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, DatabaseService::class.java).apply { action = ACTION_STOP_DATABASES },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val restartPendingIntent = PendingIntent.getService(
            this,
            3,
            Intent(this, DatabaseService::class.java).apply { action = ACTION_RESTART },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("MobileDB Server")
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .addAction(R.drawable.ic_launcher_foreground, "Start", startDatabasesPendingIntent)
            .addAction(R.drawable.ic_launcher_foreground, "Stop", stopDatabasesPendingIntent)
            .addAction(R.drawable.ic_launcher_foreground, "Restart", restartPendingIntent)
            .build()
    }

    private fun startMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = serviceScope.launch {
            while (isActive) {
                try {
                    updateNotification()
                } catch (e: Exception) {
                    // Ignore notification errors
                }
                delay(NOTIFICATION_UPDATE_INTERVAL)
            }
        }
    }

    private fun stopMonitoring() {
        monitoringJob?.cancel()
        monitoringJob = null
    }

    private fun startDatabaseServices() {
        serviceScope.launch {
            try {
                databaseRepository.startDatabase(DatabaseType.POSTGRESQL)
                databaseRepository.startDatabase(DatabaseType.MONGODB)
                databaseRepository.startDatabase(DatabaseType.QDRANT)
                updateNotification()
            } catch (e: Exception) {
                updateNotification("Error starting databases: ${e.message}")
            }
        }
    }

    private fun stopDatabaseServices() {
        serviceScope.launch {
            try {
                databaseRepository.stopDatabase(DatabaseType.POSTGRESQL)
                databaseRepository.stopDatabase(DatabaseType.MONGODB)
                databaseRepository.stopDatabase(DatabaseType.QDRANT)
                updateNotification()
            } catch (e: Exception) {
                updateNotification("Error stopping databases: ${e.message}")
            }
        }
    }

    private fun updateNotification(text: String? = null) {
        val notificationManager = getSystemService(NotificationManager::class.java)
        val notification = createNotification(text ?: "Database server running")
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            WAKELOCK_TAG
        ).apply {
            acquire(10 * 60 * 1000L)
        }
    }

    private fun releaseWakeLock() {
        wakeLock?.let {
            if (it.isHeld) {
                it.release()
            }
        }
        wakeLock = null
    }
}
