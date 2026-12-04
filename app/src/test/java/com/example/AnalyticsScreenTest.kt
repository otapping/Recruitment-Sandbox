package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.ui.AnalyticsScreen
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
class AnalyticsScreenTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun analytics_screen_renders() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = RecruitmentViewModel(application)

        composeTestRule.setContent {
            MyApplicationTheme {
                AnalyticsScreen(viewModel = viewModel)
            }
        }

        // Verify the screen layout exists
        composeTestRule.onNodeWithTag("analytics_screen").assertExists()
    }
}
