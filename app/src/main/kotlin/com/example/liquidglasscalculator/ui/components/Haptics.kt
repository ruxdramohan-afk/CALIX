package com.example.liquidglasscalculator.ui.components

import android.os.Build
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * Low-latency, non-blocking haptic feedback built directly on Android's native
 * View.performHapticFeedback() API so rapid consecutive taps never drop or throttle.
 *
 * Call directly on ACTION_DOWN / PressInteraction.Press for immediate tactile response.
 */
class AppHaptics(
  private val view: View,
  private val enabled: Boolean
) {
  /** Subtle, crisp tick for digits and decimal/utility keys. */
  fun tap() {
    if (!enabled) return
    val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      HapticFeedbackConstants.KEYBOARD_PRESS
    } else {
      HapticFeedbackConstants.KEYBOARD_TAP
    }
    view.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
  }

  /** Distinct tactile click for operators, scientific keys, and tab/toggle switches. */
  fun operator() {
    if (!enabled) return
    val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      HapticFeedbackConstants.CLOCK_TICK
    } else {
      HapticFeedbackConstants.VIRTUAL_KEY
    }
    view.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
  }

  /** Slightly stronger confirmation pulse for =, AC, MC, Delete, Reset, and Share. */
  fun action() {
    if (!enabled) return
    val constant = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      HapticFeedbackConstants.CONFIRM
    } else {
      HapticFeedbackConstants.LONG_PRESS
    }
    view.performHapticFeedback(constant, HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
  }
}

@Composable
fun rememberAppHaptics(enabled: Boolean): AppHaptics {
  val view = LocalView.current
  return remember(view, enabled) {
    AppHaptics(view, enabled)
  }
}
