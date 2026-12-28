package com.example.liquidglasscalculator

import android.os.Build
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.liquidglasscalculator.data.PreferencesStore
import com.example.liquidglasscalculator.ui.main.MainScreen
import com.example.liquidglasscalculator.ui.theme.LiquidGlassCalculatorTheme
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val store = PreferencesStore(applicationContext)

    enableEdgeToEdge()
    requestOptimalRefreshRate()

    setContent {
      var preferences by remember { mutableStateOf(store.loadPreferences()) }
      var history by remember { mutableStateOf(store.loadHistory()) }

      LiquidGlassCalculatorTheme(
        themeStyle = preferences.themeStyle,
        themeMode = preferences.themeMode,
        accentPreset = preferences.accentPreset
      ) {
        val palette = LocalCalcPalette.current
        val view = LocalView.current

        // Keep status & navigation bar icons crisp for both dark and light themes
        SideEffect {
          val controller = WindowCompat.getInsetsController(window, view)
          controller.isAppearanceLightStatusBars = !palette.isDark
          controller.isAppearanceLightNavigationBars = !palette.isDark
        }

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

  /**
   * Asks the windowing system for the highest supported refresh rate (e.g. 90Hz / 120Hz)
   * that preserves the active display resolution. Never forces unsupported modes.
   */
  private fun requestOptimalRefreshRate() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
    try {
      val currentDisplay: Display? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        display
      } else {
        @Suppress("DEPRECATION")
        windowManager.defaultDisplay
      }
      val activeMode = currentDisplay?.mode ?: return
      val bestMode = currentDisplay.supportedModes
        .filter {
          it.physicalWidth == activeMode.physicalWidth &&
            it.physicalHeight == activeMode.physicalHeight
        }
        .maxByOrNull { it.refreshRate }

      if (bestMode != null && bestMode.refreshRate > 60f) {
        val params = window.attributes
        params.preferredDisplayModeId = bestMode.modeId
        params.preferredRefreshRate = bestMode.refreshRate
        window.attributes = params
      }
    } catch (_: Exception) {
      // Gracefully defer to system default refresh rate if unavailable
    }
  }
}
