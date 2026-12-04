package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ui.ComplianceScreen
import com.example.ui.RecruitmentViewModel
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w480dp-h2000dp-xhdpi")
class ComplianceScreenTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun compliance_screen_renders_and_interacts() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = RecruitmentViewModel(application)

        composeTestRule.setContent {
            MyApplicationTheme {
                ComplianceScreen(viewModel = viewModel)
            }
        }

        // Verify the main interactive components of Compliance Portal exist
        composeTestRule.onNodeWithTag("rbac_role_selector_btn").assertExists()
        composeTestRule.onNodeWithTag("pii_masking_switch").assertExists()

        // Toggle PII Masking
        val initialMaskingState = viewModel.piiMaskingEnabled.value
        composeTestRule.onNodeWithTag("pii_masking_switch").performClick()
        composeTestRule.waitForIdle()
        assertEquals(!initialMaskingState, viewModel.piiMaskingEnabled.value)
    }
}
