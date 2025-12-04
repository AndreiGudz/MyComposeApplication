package com.example.mycomposeapplication

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.delay

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import org.junit.Rule

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.mycomposeapplication", appContext.packageName)
    }

    @Test
    fun myTest() {
        composeTestRule.setContent {
            var buttonEnabled by remember { mutableStateOf(true) }
            LaunchedEffect(buttonEnabled) {
                if (!buttonEnabled) {
                    delay(1000)
                    buttonEnabled = true
                }
            }
            Button(
                onClick = { buttonEnabled = !buttonEnabled },
                enabled = buttonEnabled
            ) {
                Text("Кнопка единственного нажатия (её отпустит через секунду)")
            }
        }

        val buttonText = "Кнопка единственного нажатия (её отпустит через секунду)"

        composeTestRule.onNodeWithText(buttonText).performClick()
        composeTestRule.onNodeWithText(buttonText).assertIsNotEnabled()
        composeTestRule.waitUntil(1500) {
            !composeTestRule.onNodeWithText(buttonText)
                .fetchSemanticsNode()
                .config
                .contains(SemanticsProperties.Disabled)
        }
        composeTestRule.onNodeWithText(buttonText).assertIsEnabled()
    }

    @Test
    fun ForegroundCardTest() {
        var onStartClicked = 0
        var onStopClicked = 0
        val onStart = { onStartClicked++; Unit }
        val onStop = { onStopClicked++; Unit }
        val counter = 12

        composeTestRule.setContent {
            ForegroundServiceCard(counter, onStart, onStop)
        }

        composeTestRule.onNodeWithText("Запустить").performClick()
        composeTestRule.onNodeWithText("Остановить").performClick()

        assertEquals(1, onStartClicked)
        assertEquals(0, onStopClicked)

        composeTestRule.onNodeWithText("Счетчик: $counter секунд").assertExists()
    }
}