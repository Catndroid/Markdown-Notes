package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.ui.screens.MainScreen
import com.example.ui.screens.NoteEditScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.NoteViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {
  private val viewModel: NoteViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val themeMode = viewModel.currentThemeMode
      val dynamicColor = viewModel.isDynamicColor
      // Read active language code to trigger composition updates on in-app locale switches
      val currentLanguage = viewModel.currentLanguage

      MyApplicationTheme(themeMode = themeMode, dynamicColor = dynamicColor) {
        when (val screen = viewModel.currentScreen) {
          is Screen.Welcome -> WelcomeScreen(viewModel)
          is Screen.Home -> MainScreen(viewModel)
          is Screen.EditNote -> NoteEditScreen(viewModel, screen.noteId)
          else -> MainScreen(viewModel)
        }
      }
    }
  }
}
