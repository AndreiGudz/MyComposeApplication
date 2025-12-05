package com.example.mycomposeapplication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mycomposeapplication.ui.theme.MyComposeApplicationTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private lateinit var receiver: BroadcastReceiver
    private val results = mutableStateListOf<String>() // Используем Long

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    "${packageName}.RESULT" -> {
                        val result = intent.getStringExtra("RESULT_STRING") ?: "-1" // -1 как маркер ошибки
                        lifecycleScope.launch(Dispatchers.Main) {
                            results.add(result)
                        }
                    }
                    "${packageName}.ERROR" -> {
                        val error = intent.getStringExtra("ERROR") ?: "Ошибка"
                        if (error == "stop")
                        {
                            Toast.makeText(context, "Вычисление остановлено", Toast.LENGTH_SHORT).show()
                        } else {
                            lifecycleScope.launch(Dispatchers.Main) {
                                results.add(error) // -1 как маркер ошибки
                            }
                        }
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction("${packageName}.RESULT")
            addAction("${packageName}.ERROR")
        }
        registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED)
        startService(Intent(this, FibonacciService::class.java))

        setContent {
            MyComposeApplicationTheme {
                MyContent(results)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(receiver)
        stopService(Intent(this, FibonacciService::class.java))
    }
}

@Composable
fun MyContent(results: SnapshotStateList<String>) {
    var calculationStart by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            calculationStart = true
                            results.clear()
                            val intent = Intent().apply {
                                action = "${context.packageName}.START"
                                setPackage(context.packageName)
                            }
                            context.sendBroadcast(intent)
                        },
                        enabled = !calculationStart
                    ) {
                        Text("START")
                    }

                    Button(
                        onClick = {
                            calculationStart = false
                            val intent = Intent().apply {
                                action = "${context.packageName}.STOP"
                                setPackage(context.packageName)
                            }
                            context.sendBroadcast(intent)
                        },
                        enabled = calculationStart
                    ) {
                        Text("STOP")
                    }
                }

                Spacer(Modifier.padding(8.dp))

                Text("Результаты вычисления Фибоначчи:")

                FibResultColumn(results)
            }
        }
    }
}

@Composable
private fun FibResultColumn(results: SnapshotStateList<String>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        itemsIndexed(results) { index, result ->
            Card(
                modifier = Modifier.padding(4.dp)
            ) {
                if (result == "-1") {
                    Text(
                        "Ошибка вычисления",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(4.dp)
                    )
                } else {
                    Text("F(${index + 1}) = $result", modifier = Modifier.padding(4.dp))
                }
            }
        }
    }
}