package com.example.mycomposeapplication

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object ForegroundServiceManager {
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

class ForegroundService : Service() {

    companion object {
        private const val TAG = "ForegroundService"
        private const val NOTIFICATION_ID = 130
        private const val CHANNEL_ID = "foreground_service_channel"
    }

    private var serviceJob: Job? = null
    private var counter = 0

    override fun onBind(intent: Intent?): IBinder? {
        Log.d(TAG, "onBind() called")
        return null
    }

    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "onCreate() - создание сервиса")
        ForegroundServiceManager.setRunning(true)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.i(TAG, "onStartCommand() - запуск сервиса")

        try {
            val notification = createNotification("Сервис запущен", "Счетчик: 0")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, notification)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }

            Log.i(TAG, "Сервис успешно запущен в foreground режиме")
            startBackgroundWork()

        } catch (e: Exception) {
            Log.e(TAG, "Ошибка при запуске foreground сервиса", e)
            return START_NOT_STICKY
        }

        return START_STICKY
    }

    override fun onDestroy() {
        Log.i(TAG, "onDestroy() - уничтожение сервиса")
        serviceJob?.cancel()
        ForegroundServiceManager.setRunning(false)
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Foreground Service Channel",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Канал для foreground сервиса"
                }

                val manager = getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(channel)
                Log.i(TAG, "Канал уведомлений успешно создан")
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка при создании канала уведомлений", e)
            }
        }
    }

    private fun createNotification(title: String, content: String): Notification {
        return try {
            // Создаем Intent для остановки сервиса
            val stopIntent = Intent(this, StopServiceReceiver::class.java).apply {
                action = StopServiceReceiver.STOP_FOREGROUND_ACTION
            }

            val stopPendingIntent = PendingIntent.getBroadcast(
                this,
                0,
                stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )

            NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle(title)
                .setContentText(content)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .addAction(
                    android.R.drawable.ic_media_pause,
                    "Остановить",
                    stopPendingIntent
                )
                .build()
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка при создании уведомления", e)
            // Базовое уведомление в случае ошибки
            NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Foreground Service")
                .setContentText(content)
                .setSmallIcon(android.R.drawable.ic_media_play)
                .build()
        }
    }

    private fun startBackgroundWork() {
        Log.i(TAG, "Запуск фоновой работы")

        serviceJob = CoroutineScope(Dispatchers.Default).launch { // Используем Default вместо Main
            Log.d(TAG, "Корутина запущена")

            try {
                while (true) {
                    delay(1000)
                    counter++

                    Log.v(TAG, "Обновление счетчика: $counter секунд")

                    // Обновляем уведомление
                    try {
                        val updatedNotification = createNotification(
                            "Foreground сервис работает",
                            "Счетчик: $counter секунд"
                        )
                        val notificationManager = getSystemService(NotificationManager::class.java)
                        notificationManager.notify(NOTIFICATION_ID, updatedNotification)
                    } catch (e: Exception) {
                        Log.e(TAG, "Ошибка при обновлении уведомления", e)
                    }

                    // Отправляем broadcast с обновленными данными
                    try {
                        ForegroundServiceManager.updateValue(counter)
                        Log.v(TAG, "Broadcast отправлен: $counter")
                    } catch (e: Exception) {
                        Log.e(TAG, "Ошибка при отправке broadcast", e)
                    }

                    if (counter % 10 == 0) {
                        Log.i(TAG, "Сервис работает уже $counter секунд")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Исключение в корутине сервиса", e)
            }
        }
    }
}