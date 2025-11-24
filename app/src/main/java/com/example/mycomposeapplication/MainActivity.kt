package com.example.mycomposeapplication

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.mycomposeapplication.ui.theme.MyComposeApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

val FOREGROUND_UPDATE_BROADCAST = "android.intent.action.FOREGROUND_SERVICE_UPDATE"
val BACKGROUND_UPDATE_BROADCAST = "android.intent.action.BACKGROUND_SERVICE_UPDATE"

class MainActivity : ComponentActivity() {

    private var foregroundCounter by mutableIntStateOf(0)
    private var backgroundCounter by mutableIntStateOf(0)

    private val foregroundReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val counterValue = intent?.getIntExtra("counter", 0) ?: 0
            Log.d("ReceiverInMainActivity", "Received counter: $counterValue")
            foregroundCounter = counterValue
        }
    }

    private val backgroundReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val counterValue = intent?.getIntExtra("background_counter", 0) ?: 0
            Log.d("ReceiverInMainActivity", "Received background counter: $counterValue")
            backgroundCounter = counterValue
        }
    }

    private fun registerReceivers() {
        try {
            val foregroundFilter = IntentFilter(FOREGROUND_UPDATE_BROADCAST)
            val backgroundFilter = IntentFilter(BACKGROUND_UPDATE_BROADCAST)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(foregroundReceiver, foregroundFilter, RECEIVER_NOT_EXPORTED)
                registerReceiver(backgroundReceiver, backgroundFilter, RECEIVER_NOT_EXPORTED)
            } else {
                registerReceiver(foregroundReceiver, foregroundFilter, RECEIVER_NOT_EXPORTED)
                registerReceiver(backgroundReceiver, backgroundFilter, RECEIVER_NOT_EXPORTED)
            }

            Log.d("MainActivity", "Receivers registered successfully")
        } catch (e: Exception) {
            Log.e("MainActivity", "Error registering receivers", e)
        }
    }

    private fun unregisterReceivers() {
        try {
            unregisterReceiver(foregroundReceiver)
            unregisterReceiver(backgroundReceiver)
            Log.d("MainActivity", "Receivers unregistered successfully")
        } catch (e: Exception) {
            Log.e("MainActivity", "Error unregistering receivers", e)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val permissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { permissionGranted ->
            Log.d("permissionGranted", "POST_NOTIFICATIONS permission granted: $permissionGranted")
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        enableEdgeToEdge()
        setContent {
            MyComposeApplicationTheme {
                ServiceAppContent(
                    foregroundCounter = foregroundCounter,
                    backgroundCounter = backgroundCounter,
                    onStartForegroundService = {
                        startForegroundService()
                        Log.d("MyContent", "startForegroundService")
                    },
                    onStopForegroundService = {
                        stopForegroundService()
                        Log.d("MyContent", "stopForegroundService")
                    },
                    onStartBackgroundService = {
                        startBackgroundService()
                        Log.d("MyContent", "startBackgroundService")
                    },
                    onStopBackgroundService = {
                        stopBackgroundService()
                        Log.d("MyContent", "stopBackgroundService")
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        registerReceivers()
        Log.d("MainActivity", "onResume - receivers registered")
    }

    override fun onPause() {
        super.onPause()
        unregisterReceivers()
        Log.d("MainActivity", "onPause - receivers unregistered")
    }

    override fun onDestroy() {
        super.onDestroy()
        // Дополнительная очистка на всякий случай
        try {
            unregisterReceivers()
        } catch (e: Exception) {
            // Игнорируем ошибки при повторной отмене регистрации
        }
    }

    private fun startForegroundService() {
        val intent = Intent(this, ForegroundService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun stopForegroundService() {
        val intent = Intent(this, ForegroundService::class.java)
        stopService(intent)
    }

    private fun startBackgroundService() {
        val intent = Intent(this, BackgroundService::class.java)
        startService(intent)
    }

    private fun stopBackgroundService() {
        val intent = Intent(this, BackgroundService::class.java)
        stopService(intent)
    }
}

@Composable
fun ServiceAppContent(
    foregroundCounter: Int,
    backgroundCounter: Int,
    onStartForegroundService: () -> Unit,
    onStopForegroundService: () -> Unit,
    onStartBackgroundService: () -> Unit,
    onStopBackgroundService: () -> Unit
) {
    val context = LocalContext.current

    // Логирование для отладки
    LaunchedEffect(foregroundCounter, backgroundCounter) {
        Log.d("ServiceAppContent", "UI UPDATE - foreground: $foregroundCounter, background: $backgroundCounter")
    }

    // Ваш существующий composable код остается без изменений
    MyContent(
        foregroundCounter = foregroundCounter,
        backgroundCounter = backgroundCounter,
        onStartForegroundService = onStartForegroundService,
        onStopForegroundService = onStopForegroundService,
        onStartBackgroundService = onStartBackgroundService,
        onStopBackgroundService = onStopBackgroundService
    )
}


@Composable
fun MyContent(
    foregroundCounter: Int,
    backgroundCounter: Int,
    onStartForegroundService: () -> Unit,
    onStopForegroundService: () -> Unit,
    onStartBackgroundService: () -> Unit,
    onStopBackgroundService: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        coroutineScope.launch {
            while (true) {
                delay(5000)
                Log.d("MyContent", "foregroundCounter: $foregroundCounter, backgroundCounter: $backgroundCounter")
            }
        }
    }
    LaunchedEffect(foregroundCounter, backgroundCounter) {
        Log.d("MyContent", "UI UPDATE - foreground: $foregroundCounter, background: $backgroundCounter")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Работа с сервисами",
            style = MaterialTheme.typography.headlineMedium,
        )

        Spacer(modifier = Modifier.height(32.dp))

        ForegroundServiceCard(foregroundCounter, onStartForegroundService, onStopForegroundService)

        Spacer(modifier = Modifier.height(24.dp))

        BackgroundServiceCard(backgroundCounter, onStartBackgroundService, onStopBackgroundService)
    }
}

@Composable
private fun BackgroundServiceCard(
    backgroundCounter: Int,
    onStartBackgroundService: () -> Unit,
    onStopBackgroundService: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Background Service",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Счетчик: $backgroundCounter",
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "Сервис работает в фоне без уведомления",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = onStartBackgroundService) {
                    Text("Запустить")
                }

                Button(
                    onClick = onStopBackgroundService,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Остановить")
                }
            }
        }
    }
}

@Composable
private fun ForegroundServiceCard(
    foregroundCounter: Int,
    onStartForegroundService: () -> Unit,
    onStopForegroundService: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Foreground Service",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Счетчик: $foregroundCounter секунд",
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "Сервис показывает уведомление",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(onClick = onStartForegroundService) {
                    Text("Запустить")
                }

                Button(
                    onClick = onStopForegroundService,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Остановить")
                }
            }
        }
    }
}