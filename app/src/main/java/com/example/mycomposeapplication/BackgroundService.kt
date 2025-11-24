package com.example.mycomposeapplication

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object BackgroundServiceManager {
    private val _counterFlow = MutableStateFlow(0)
    val counterFlow = _counterFlow.asStateFlow()

    private var _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    fun updateValue(count: Int) {
        _counterFlow.value = count
    }

    fun setRunning(running: Boolean) {
        _isRunning.value = running
        if (!isRunning.value) {
            _counterFlow.value = 0
        }
    }
}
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
        BackgroundServiceManager.setRunning(true)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob?.cancel()
        BackgroundServiceManager.setRunning(false)
        Log.d(TAG, "BackgroundService остановлен")
    }

    private fun startBackgroundWork() {
        serviceJob = CoroutineScope(Dispatchers.IO).launch {
            while (true) {
                delay(5000) // Работаем каждые 5 секунд
                backgroundCounter++
                Log.d(TAG, "Background сервис работает: $backgroundCounter")
                BackgroundServiceManager.updateValue(backgroundCounter)
            }
        }
    }
}