package com.muxrotechnologies.muxrodatabase.worker

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.muxrotechnologies.muxrodatabase.service.DatabaseService

class CrashReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        DatabaseService.startService(context)
    }
}

class ConnectivityReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        DatabaseService.startService(context)
    }
}
