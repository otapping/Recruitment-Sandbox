package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.CalibrationMatrixScreen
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
class CalibrationMatrixScreenTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun calibration_matrix_screen_renders() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = RecruitmentViewModel(application)

        composeTestRule.setContent {
            MyApplicationTheme {
                CalibrationMatrixScreen(viewModel = viewModel)
            }
        }

        // Verify screen elements are rendered correctly
        composeTestRule.onNodeWithTag("evaluation_matrix_screen").assertExists()
        composeTestRule.onNodeWithTag("reviewer_feedback_input").assertExists()
        composeTestRule.onNodeWithTag("btn_submit_scorecard").assertExists()

        // Provide reviewer evaluation feedback
        composeTestRule.onNodeWithTag("reviewer_feedback_input").performTextInput("Candidate showed outstanding understanding of concurrency and Clean Architecture.")
        composeTestRule.waitForIdle()
    }
}
