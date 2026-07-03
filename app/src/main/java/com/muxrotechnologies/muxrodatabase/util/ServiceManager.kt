package com.muxrotechnologies.muxrodatabase.util

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServiceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun isIgnoringBatteryOptimizations(): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    fun requestIgnoreBatteryOptimizations(activity: Activity) {
        if (!isIgnoringBatteryOptimizations()) {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:${context.packageName}")
                }
                activity.startActivity(intent)
            } catch (e: Exception) {
                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                activity.startActivity(intent)
            }
        }
    }

    fun isAutoStartEnabled(): Boolean {
        return try {
            val intent = Intent()
            val componentName = ComponentName(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity"
            )
            intent.component = componentName
            true
        } catch (e: Exception) {
            false
        }
    }

    fun openAutoStartSettings(activity: Activity) {
        try {
            // Try Xiaomi auto-start
            val intent = Intent()
            val componentName = ComponentName(
                "com.miui.securitycenter",
                "com.miui.permcenter.autostart.AutoStartManagementActivity"
            )
            intent.component = componentName
            activity.startActivity(intent)
        } catch (e: Exception) {
            try {
                // Try Huawei auto-start
                val intent = Intent()
                val componentName = ComponentName(
                    "com.huawei.systemmanager",
                    "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"
                )
                intent.component = componentName
                activity.startActivity(intent)
            } catch (e2: Exception) {
                // Open battery optimization settings as fallback
                val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                activity.startActivity(intent)
            }
        }
    }

    fun isServiceRunning(): Boolean {
        return try {
            val intent = Intent(context, com.muxrotechnologies.muxrodatabase.service.DatabaseService::class.java)
            val pendingIntent = android.app.PendingIntent.getService(
                context, 0, intent,
                android.app.PendingIntent.FLAG_NO_CREATE or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            pendingIntent != null
        } catch (e: Exception) {
            false
        }
    }

    fun startService() {
        com.muxrotechnologies.muxrodatabase.service.DatabaseService.startService(context)
    }

    fun stopService() {
        com.muxrotechnologies.muxrodatabase.service.DatabaseService.stopService(context)
    }

    fun getBatteryOptimizationStatus(): BatteryOptimizationStatus {
        return when {
            isIgnoringBatteryOptimizations() -> BatteryOptimizationStatus.Exempted
            Build.MANUFACTURER.lowercase().contains("xiaomi") ||
            Build.MANUFACTURER.lowercase().contains("huawei") ||
            Build.MANUFACTURER.lowercase().contains("oppo") ||
            Build.MANUFACTURER.lowercase().contains("vivo") ||
            Build.MANUFACTURER.lowercase().contains("samsung") -> BatteryOptimizationStatus.Restricted
            else -> BatteryOptimizationStatus.Normal
        }
    }
}

sealed class BatteryOptimizationStatus {
    data object Exempted : BatteryOptimizationStatus()
    data object Normal : BatteryOptimizationStatus()
    data object Restricted : BatteryOptimizationStatus()

    val displayName: String
        get() = when (this) {
            is Exempted -> "Battery optimization disabled"
            is Normal -> "Normal"
            is Restricted -> "May be restricted by manufacturer"
        }

    val isExempted: Boolean
        get() = this is Exempted
}
