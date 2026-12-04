package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.NegotiationPlaygroundScreen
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
class NegotiationPlaygroundScreenTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun negotiation_playground_screen_renders() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = RecruitmentViewModel(application)

        composeTestRule.setContent {
            MyApplicationTheme {
                NegotiationPlaygroundScreen(viewModel = viewModel)
            }
        }

        // Verify top-level elements are present
        composeTestRule.onNodeWithTag("negotiation_screen").assertExists()
        composeTestRule.onNodeWithTag("salary_slider").assertExists()
        composeTestRule.onNodeWithTag("equity_slider").assertExists()
        composeTestRule.onNodeWithTag("counter_offer_input").assertExists()
        composeTestRule.onNodeWithTag("btn_save_package_pipeline").assertExists()

        // Input an AI simulation scenario
        composeTestRule.onNodeWithTag("counter_offer_input").performTextInput("Can you increase the stock shares by 5,000?")
        composeTestRule.waitForIdle()
    }
}
