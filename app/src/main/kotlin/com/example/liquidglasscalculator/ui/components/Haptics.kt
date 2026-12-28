package com.example.liquidglasscalculator.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

class AppHaptics(
  private val context: Context,
  private val view: View,
  private val enabled: Boolean
) {
  private val vibrator: Vibrator? by lazy {
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
      } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
      }
    } catch (_: Exception) {
      null
    }
  }

  fun tap() {
    if (!enabled) return
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && vibrator?.hasVibrator() == true) {
        vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
      } else {
        view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
      }
    } catch (_: Exception) {
      view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
    }
  }

  fun operator() {
    if (!enabled) return
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && vibrator?.hasVibrator() == true) {
        vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
      } else {
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
      }
    } catch (_: Exception) {
      view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }
  }

  fun action() {
    if (!enabled) return
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && vibrator?.hasVibrator() == true) {
        vibrator?.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK))
      } else {
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
      }
    } catch (_: Exception) {
      view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    }
  }
}

@Composable
fun rememberAppHaptics(enabled: Boolean): AppHaptics {
  val context = LocalContext.current
  val view = LocalView.current
  return remember(context, view, enabled) {
    AppHaptics(context, view, enabled)
  }
}
