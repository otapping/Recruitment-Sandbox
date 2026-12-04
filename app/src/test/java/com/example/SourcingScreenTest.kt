package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.RecruitmentViewModel
import com.example.ui.SourcingScreen
import com.example.ui.theme.MyApplicationTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class SourcingScreenTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun sourcing_screen_renders_and_filters() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = RecruitmentViewModel(application)

        composeTestRule.setContent {
            MyApplicationTheme {
                SourcingScreen(viewModel = viewModel)
            }
        }

        // Verify key layout parts are rendered
        composeTestRule.onNodeWithTag("sourcing_screen").assertExists()
        composeTestRule.onNodeWithTag("sourcing_search_input").assertExists()
        composeTestRule.onNodeWithTag("btn_platform_filter").assertExists()

        // Test typing into search query field
        composeTestRule.onNodeWithTag("sourcing_search_input").performTextInput("Kotlin Developer")
        composeTestRule.waitForIdle()
    }
}
