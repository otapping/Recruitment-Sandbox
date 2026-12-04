package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.RecruitmentApp
import com.example.ui.RecruitmentViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    com.example.data.FirebaseService.initialize(applicationContext)
    enableEdgeToEdge()
    setContent {
      val viewModel: RecruitmentViewModel = viewModel()
      val themeIndex by viewModel.selectedThemeAccent.collectAsState()
      MyApplicationTheme(themeIndex = themeIndex) {
        RecruitmentApp(viewModel = viewModel)
      }
    }
  }
}
