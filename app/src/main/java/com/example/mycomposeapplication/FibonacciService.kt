package com.example.mycomposeapplication

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import kotlinx.coroutines.*
import java.math.BigInteger

class FibonacciService : Service() {
    private var calculationJob: Job? = null
    private val coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var currentN = 0
    private var isCalculating = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                "${packageName}.STOP" -> {
                    stopCalculation()
                }
                "${packageName}.START" -> {
                    startCalculation()
                }
            }
        }
    }

    private fun startCalculation() {
        if (isCalculating) {
            stopCalculation()
        }

        isCalculating = true

        calculationJob = coroutineScope.launch {
            try {
                var a = BigInteger.ZERO  // F(0)
                var b = BigInteger.ONE   // F(1)

                sendResult(0, BigInteger.ZERO)
                for (n in 1..100000) {
                    currentN = n

                    // Вычисляем F(n) = F(n-1) + F(n-2)
                    val sum = a.add(b)
                    sendResult(n, sum)

                    // Обновляем значения для следующей итерации
                    a = b
                    b = sum

                    // Делаем паузу каждые 10000 итераций, чтобы не блокировать систему
                    if (n % 10000 == 0) {
                        delay(1) // 1 миллисекунда
                        yield()  // Даем возможность другим корутинам работать
                    }

                    // Проверяем, не отменена ли корутина
                    if (!isActive) {
                        break
                    }
                }

            } catch (e: CancellationException) {
            } catch (e: Exception) {
                sendError("Ошибка при вычислении: ${e.message}")
            } finally {
                isCalculating = false
            }
        }
    }

    private fun stopCalculation() {
        calculationJob?.cancel()
        calculationJob = null
        isCalculating = false
    }

    private fun sendResult(n: Int, result: BigInteger) {
        val intent = Intent().apply {
            action = "${packageName}.RESULT"
            // BigInteger слишком большой для putExtra, используем строку
            putExtra("RESULT_STRING", result.toString())
            setPackage(packageName)
        }
        sendBroadcast(intent)
    }

    private fun sendError(message: String) {
        val intent = Intent().apply {
            action = "${packageName}.ERROR"
            putExtra("ERROR", message)
            setPackage(packageName)
        }
        sendBroadcast(intent)
    }

    override fun onCreate() {
        super.onCreate()
        val filter = IntentFilter().apply {
            addAction("${packageName}.STOP")
            addAction("${packageName}.START")
        }
        registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopCalculation()
        coroutineScope.cancel()
        try {
            unregisterReceiver(receiver)
        } catch (e: IllegalArgumentException) {
            // Receiver уже был отрегистрирован
        }
    }

    override fun onBind(intent: Intent): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }
}