package com.example.mycomposeapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Indication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.mycomposeapplication.ui.theme.MyComposeApplicationTheme
import kotlin.math.roundToInt

/**
 * Практическая работа №36.
 * Тема: Работа с жестами.
 * 1. Разработать приложение, которое реагирует на один жест;
 * 2. Добавить реакцию на второй жест;
 * 3. Разработать приложение, которое по разному реагирует как минимум на пять различных жестов.
 */

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
        setContent {
            MyComposeApplicationTheme {
                Scaffold( modifier = Modifier.fillMaxSize() ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        MyContent()
                    }
                }
            }
        }
    }

}

@Composable
fun MyContent() {
    var cardText by remember { mutableStateOf("Текст поумолчанию") }
    val scrollState = rememberScrollState()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        Card(
            modifier = Modifier
                .animateContentSize()
                .padding(8.dp)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier.fillMaxSize().padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(cardText)
            }
        }
        MySpacer()

        ClickButton("Реакция на Click") {
            cardText = "Текст изменился от нажатия"
        }
        MySpacer()

        DoubleClickButton("Реакция на двойной клик") {
            cardText = "Текст изменился от двойного нажатия"
        }
        MySpacer()

        LongPressButton("Реакция на долгое зажатие") {
            cardText = "Текст изменился от долгого зажатия"
        }
        MySpacer()

        DraggableBox("Элемент для перетаскивания") { x, y ->
            cardText = "Таскаемый элемент сместился на x = $x и y = $y"
        }

        MySpacer()
        TransformableBox("Изменяемый элемент") { scale, offset, rotation ->
            cardText = "Изменяемый элемент масшатбировался в $scale раз, сдвинулся на $offset и повернулся на $rotation"
        }
    }
}

@Composable
fun MySpacer() = Spacer(Modifier.padding(vertical = 8.dp))

@Composable
fun ClickButton(buttonText: String, onClick: () -> Unit) {
    Button( onClick = onClick ) {
        Text(text = buttonText)
    }
}

@Composable
fun DoubleClickButton(buttonText: String, onDoubleClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(ButtonDefaults.buttonColors().containerColor, ButtonDefaults.shape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { onDoubleClick() }
                )
            }

    ) {
        Text(
            text = buttonText,
            color = ButtonDefaults.buttonColors().contentColor,
            modifier = Modifier.padding(ButtonDefaults.ContentPadding)
        )
    }
}

@Composable
fun LongPressButton(buttonText: String, onLongPress: () -> Unit) {
    Box(
        modifier = Modifier
            .background(ButtonDefaults.buttonColors().containerColor, ButtonDefaults.shape)
            .pointerInput(Unit) {
                detectTapGestures(
                    onLongPress = { onLongPress() }
                )
            }

    ) {
        Text(
            text = buttonText,
            color = ButtonDefaults.buttonColors().contentColor,
            modifier = Modifier.padding(ButtonDefaults.ContentPadding)
        )
    }
}

@Composable
fun DraggableBox(text: String, onDrag: (Float, Float) -> Unit) {
    var boxOffset by remember { mutableStateOf(Offset.Zero) }
    val animatedOffset by animateOffsetAsState(
        targetValue = boxOffset,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )

    Box(
        modifier = Modifier
            .offset { IntOffset(animatedOffset.x.roundToInt(), animatedOffset.y.roundToInt()) }
            .background(ButtonDefaults.buttonColors().containerColor, ButtonDefaults.shape)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDrag = { change, distance ->
                        change.consume()
                        boxOffset += distance
                        onDrag(boxOffset.x, boxOffset.y)
                    },
                    onDragEnd = {
                        boxOffset = Offset.Zero
                    }
                )
            }
    ) {
        Text(
            text = text,
            color = ButtonDefaults.buttonColors().contentColor,
            modifier = Modifier.padding(ButtonDefaults.ContentPadding)
        )
    }
}

@Composable
fun TransformableBox(text: String, onScale: (Float, Offset, Float) -> Unit) {
    var boxScale by remember { mutableFloatStateOf(1f) }
    var boxOffset by remember { mutableStateOf(Offset.Zero) }
    var boxRotation by remember { mutableFloatStateOf(0f) }
    val transformableState = rememberTransformableState { scale, offset, rotation ->
        boxScale = (boxScale * scale).coerceAtLeast(0.2f)
        boxOffset += offset
        boxRotation += rotation
        onScale(boxScale, boxOffset, boxRotation)
    }

    Box(
        modifier = Modifier
            .graphicsLayer(
                scaleX = boxScale,
                scaleY = boxScale
            )
            .rotate(boxRotation)
            .offset { IntOffset(boxOffset.x.roundToInt(), boxOffset.y.roundToInt()) }
            .transformable(transformableState)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        boxScale = 1f
                        boxOffset = Offset.Zero
                        boxRotation = 0f
                        onScale(boxScale, boxOffset, boxRotation)
                    }
                )
            }
            .background(ButtonDefaults.buttonColors().containerColor, ButtonDefaults.shape)

    ) {
        Text(
            text = text,
            color = ButtonDefaults.buttonColors().contentColor,
            modifier = Modifier
                .padding(ButtonDefaults.ContentPadding)
                .align(Alignment.Center)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun Preview() {
    MyComposeApplicationTheme {
        Scaffold( modifier = Modifier.fillMaxSize() ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                MyContent()
            }
        }
    }
}