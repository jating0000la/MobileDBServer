package com.muxrotechnologies.muxrodatabase.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.muxrotechnologies.muxrodatabase.service.DatabaseService

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                DatabaseService.startService(context)
            }
        }
    }
}
