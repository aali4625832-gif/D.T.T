package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.SoundEffectsManager
import com.example.data.DragonTigerDatabase
import com.example.data.DragonTigerRepository
import com.example.ui.DragonTigerScreen
import com.example.ui.DragonTigerViewModel
import com.example.ui.theme.DragonTigerTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
    )
    setContent {
      DragonTigerTheme {
        val vm: DragonTigerViewModel = viewModel(
          factory = viewModelFactory {
            initializer {
              val app = checkNotNull(this[APPLICATION_KEY])
              val db = DragonTigerDatabase.getInstance(app)
              DragonTigerViewModel(
                repository = DragonTigerRepository(db.dao()),
                soundManager = SoundEffectsManager()
              )
            }
          }
        )
        DragonTigerScreen(viewModel = vm)
      }
    }
  }
}
