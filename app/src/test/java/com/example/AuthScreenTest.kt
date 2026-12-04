package com.example

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ui.AuthScreen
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
@Config(sdk = [36])
class AuthScreenTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun auth_screen_renders_and_accepts_input() {
    val application = ApplicationProvider.getApplicationContext<Application>()
    val viewModel = RecruitmentViewModel(application)

    composeTestRule.setContent {
      MyApplicationTheme {
        AuthScreen(
          viewModel = viewModel,
          avatarColors = listOf(Color.Red, Color.Blue),
          usersList = emptyList()
        )
      }
    }

    // Verify critical elements are rendered on the screen
    composeTestRule.onNodeWithTag("auth_email_input").assertExists()
    composeTestRule.onNodeWithTag("auth_password_input").assertExists()
    composeTestRule.onNodeWithTag("google_sso_button").assertExists()

    // Test text input entry
    composeTestRule.onNodeWithTag("auth_email_input").performTextInput("sarah.jenkins@google.com")
    composeTestRule.onNodeWithTag("auth_password_input").performTextInput("supersecure99")

    // Test submit trigger
    composeTestRule.onNodeWithTag("auth_submit_button").performClick()
  }
}
