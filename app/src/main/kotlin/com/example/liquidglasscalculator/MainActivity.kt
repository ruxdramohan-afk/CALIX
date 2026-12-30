package com.example.liquidglasscalculator

import android.os.Build
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    val initialPrefs = store.loadPreferences()
    val initialHistory = store.loadHistory()

    enableEdgeToEdge()
    requestOptimalRefreshRate()

    setContent {
      var preferences by remember { mutableStateOf(initialPrefs) }
      var history by remember { mutableStateOf(initialHistory) }

      LiquidGlassCalculatorTheme(
        themeStyle = preferences.themeStyle,
        themeMode = preferences.themeMode,
        accentPreset = preferences.accentPreset
      ) {
        val palette = LocalCalcPalette.current
        val view = LocalView.current

        LaunchedEffect(palette.isDark) {
          val controller = WindowCompat.getInsetsController(window, view)
          controller.isAppearanceLightStatusBars = !palette.isDark
          controller.isAppearanceLightNavigationBars = !palette.isDark
        }

        MainScreen(
          preferences = preferences,
          history = history,
          onUpdatePreferences = remember(store) {
            { updated ->
              preferences = updated
              store.savePreferences(updated)
            }
          },
          onAddHistory = remember(store) {
            { entry ->
              val updated = (listOf(entry) + history).take(100)
              history = updated
              store.saveHistory(updated)
            }
          },
          onToggleFavoriteHistory = remember(store) {
            { id ->
              val updated = history.map { item ->
                if (item.id == id) item.copy(isFavorite = !item.isFavorite) else item
              }
              history = updated
              store.saveHistory(updated)
            }
          },
          onDeleteHistory = remember(store) {
            { id ->
              val updated = history.filterNot { it.id == id }
              history = updated
              store.saveHistory(updated)
            }
          },
          onClearHistory = remember(store) {
            {
              history = emptyList()
              store.saveHistory(emptyList())
            }
          }
        )
      }
    }
  }

  /**
   * Asks the windowing system for the highest supported refresh rate (e.g. 90Hz / 120Hz / 144Hz)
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
