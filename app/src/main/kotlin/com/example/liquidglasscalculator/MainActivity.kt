package com.example.liquidglasscalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.liquidglasscalculator.data.HistoryEntry
import com.example.liquidglasscalculator.data.PreferencesStore
import com.example.liquidglasscalculator.ui.main.MainScreen
import com.example.liquidglasscalculator.ui.theme.LiquidGlassCalculatorTheme
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val store = PreferencesStore(applicationContext)

    enableEdgeToEdge()
    setContent {
      var preferences by remember { mutableStateOf(store.loadPreferences()) }
      var history by remember { mutableStateOf(store.loadHistory()) }

      LiquidGlassCalculatorTheme(
        themeStyle = preferences.themeStyle,
        themeMode = preferences.themeMode,
        accentPreset = preferences.accentPreset
      ) {
        val palette = LocalCalcPalette.current
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = palette.background
        ) {
          MainScreen(
            preferences = preferences,
            history = history,
            onUpdatePreferences = { updated ->
              preferences = updated
              store.savePreferences(updated)
            },
            onAddHistory = { entry ->
              val updated = (listOf(entry) + history).take(100)
              history = updated
              store.saveHistory(updated)
            },
            onDeleteHistory = { id ->
              val updated = history.filterNot { it.id == id }
              history = updated
              store.saveHistory(updated)
            },
            onClearHistory = {
              history = emptyList()
              store.saveHistory(emptyList())
            }
          )
        }
      }
    }
  }
}
