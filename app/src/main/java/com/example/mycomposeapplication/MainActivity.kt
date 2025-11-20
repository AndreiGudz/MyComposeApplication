package com.example.mycomposeapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*
import kotlin.random.Random

// Data класс для сообщения
data class Message(
    val id: Int,
    val text: String,
    val isFromUser: Boolean, // true - от пользователя, false - от "бота"
    val timestamp: Long = System.currentTimeMillis()
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MessengerAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MessengerScreen()
                }
            }
        }
    }
}

@Composable
fun MessengerScreen() {
    // Состояние для списка сообщений
    val messages = remember { mutableStateListOf<Message>() }
    // Состояние для текста ввода
    var inputText by remember { mutableStateOf("") }
    // Состояние для прокрутки
    val scrollState = rememberLazyListState()
    // Coroutine scope для асинхронных операций
    val coroutineScope = rememberCoroutineScope()

    // Функция для отправки сообщения пользователем
    fun addMessage(text: String, isFromUser: Boolean) {
        val newMessage = Message(
            id = messages.size + 1,
            text = text,
            isFromUser = isFromUser
        )
        messages.add(newMessage)

        coroutineScope.launch {
            if (messages.isNotEmpty()) {
                scrollState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    // Эффект для бота
    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(1000, 2000))
            if (messages.isEmpty() || Random.nextBoolean()) {
                addMessage(generateRandomMessage(), false)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Заголовок
        Text(
            text = "Мессенджер",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Список сообщений
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            state = scrollState,
            verticalArrangement = Arrangement.Bottom
        ) {
            items(messages) { message ->
                MessageBubble(
                    message = message,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }

        // Поле ввода и кнопка отправки
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Введите сообщение...") },
                singleLine = false,
                maxLines = 3
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = {
                    if (inputText.isNotBlank())
                    {
                        addMessage(inputText, true)
                        inputText = ""
                    }
                },
                enabled = inputText.isNotBlank()
            ) {
                Text("Отправить")
            }
        }
    }
}

@Composable
fun MessageBubble(message: Message, modifier: Modifier = Modifier) {
    val color = if (message.isFromUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = if (message.isFromUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = color)
        ) {
            Text(
                text = message.text,
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

// Генератор случайных сообщений
private fun generateRandomMessage(): String {
    val messages = listOf(
        "Привет! Как дела?",
        "Что нового?",
        "Ты видел последние новости?",
        "Давай встретимся завтра",
        "Я получил твое сообщение",
        "Отличная идея!",
        "Спасибо за информацию",
        "Как прошел твой день?",
        "У тебя есть планы на выходные?",
        "Посмотри это видео, оно интересное"
    )
    return messages.random()
}

@Preview(showBackground = true)
@Composable
fun PreviewMessengerScreen() {
    MessengerAppTheme {
        MessengerScreen()
    }
}

@Composable
fun MessengerAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        content = content
    )
}