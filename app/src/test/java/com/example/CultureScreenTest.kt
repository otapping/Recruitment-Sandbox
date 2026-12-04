package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.example.ui.CultureScreen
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
class CultureScreenTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun culture_screen_renders() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = RecruitmentViewModel(application)

        composeTestRule.setContent {
            MyApplicationTheme {
                CultureScreen(viewModel = viewModel)
            }
        }

        // Verify that the gamified culture screen is rendered
        composeTestRule.onNodeWithTag("culture_screen").assertExists()
    }
}
