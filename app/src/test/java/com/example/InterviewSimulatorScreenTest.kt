package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.InterviewSimulatorScreen
import com.example.ui.RecruitmentViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w480dp-h2000dp-xhdpi")
class InterviewSimulatorScreenTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun interview_simulator_screen_renders() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = RecruitmentViewModel(application)

        composeTestRule.setContent {
            MyApplicationTheme {
                InterviewSimulatorScreen(viewModel = viewModel)
            }
        }

        // Verify top-level layout and input elements are present
        composeTestRule.onNodeWithTag("interview_simulator_screen").assertExists()
        composeTestRule.onNodeWithTag("simulator_answer_input").assertExists()

        // Input an answer in the simulator
        composeTestRule.onNodeWithTag("simulator_answer_input").performTextInput("I have 5 years of Android experience with Compose and Room.")
        composeTestRule.waitForIdle()
    }
}
