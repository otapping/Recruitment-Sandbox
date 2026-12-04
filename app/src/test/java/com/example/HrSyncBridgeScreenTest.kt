package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.HrSyncBridgeScreen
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
class HrSyncBridgeScreenTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun hr_sync_bridge_screen_renders() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = RecruitmentViewModel(application)

        composeTestRule.setContent {
            MyApplicationTheme {
                HrSyncBridgeScreen(viewModel = viewModel)
            }
        }

        // Verify key layout elements and inputs
        composeTestRule.onNodeWithTag("handover_screen").assertExists()
        composeTestRule.onNodeWithTag("buddy_input").assertExists()
        composeTestRule.onNodeWithTag("btn_trigger_sync").assertExists()

        // Type onboarding buddy name
        composeTestRule.onNodeWithTag("buddy_input").performTextInput("Clark Kent")
        composeTestRule.waitForIdle()
    }
}
