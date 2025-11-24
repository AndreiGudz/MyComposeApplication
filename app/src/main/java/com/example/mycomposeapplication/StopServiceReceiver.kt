package com.example.mycomposeapplication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class StopServiceReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        Log.d("StopServiceReceiver", "onReceive")
        if (intent?.action == STOP_FOREGROUND_ACTION) {
            val serviceIntent = Intent(context, ForegroundService::class.java)
            context?.stopService(serviceIntent)
            Log.d("StopServiceReceiver", "STOP_FOREGROUND_ACTION")
        }
    }

    companion object {
        val STOP_FOREGROUND_ACTION = "STOP_FOREGROUND_SERVICE"
    }
}