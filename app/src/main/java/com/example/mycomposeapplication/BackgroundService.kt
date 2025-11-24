package com.example.mycomposeapplication

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class BackgroundService : Service() {

    private val TAG = "BackgroundService"
    private var serviceJob: Job? = null
    private var backgroundCounter = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "BackgroundService создан")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "BackgroundService запущен")

        startBackgroundWork()

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob?.cancel()
        Log.d(TAG, "BackgroundService остановлен")
    }

    private fun startBackgroundWork() {
        serviceJob = CoroutineScope(Dispatchers.IO).launch {
            while (true) {
                delay(5000) // Работаем каждые 5 секунд
                backgroundCounter++

                Log.d(TAG, "Background сервис работает: $backgroundCounter")

                // Отправляем broadcast с обновленными данными
                sendBroadcast(
                    Intent(BACKGROUND_UPDATE_BROADCAST).apply {
                        putExtra("background_counter", backgroundCounter)
                    }
                )
            }
        }
    }
}