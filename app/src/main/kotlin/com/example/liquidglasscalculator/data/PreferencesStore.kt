package com.example.liquidglasscalculator.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.liquidglasscalculator.AngleUnit
import org.json.JSONArray
import org.json.JSONObject

enum class AppThemeStyle(val displayName: String, val subtitle: String) {
  LIQUID_GLASS("Liquid Glass", "Translucent orbs & frosted glass"),
  AMOLED_BLACK("AMOLED Black", "True black high-contrast"),
  MATERIAL_YOU("Material", "Expressive M3 tonal + accent"),
  PASTEL("Pastel", "Airy dreamy pastel tones"),
  MINIMAL("Mono", "Strictly monochrome precision"),
  DYNAMIC("Dynamic", "Wallpaper M3 colors, zero shadows")
}

enum class ThemeMode(val displayName: String) {
  DARK("Dark"),
  LIGHT("Light"),
  SYSTEM("System")
}

enum class AccentPreset(val displayName: String, val darkColor: Color, val lightColor: Color) {
  CYAN("Cyan", Color(0xFF00E5FF), Color(0xFF006978)),
  INDIGO("Indigo", Color(0xFF9B82FF), Color(0xFF4C28A8)),
  EMERALD("Emerald", Color(0xFF00E676), Color(0xFF0A6E43)),
  CORAL("Coral", Color(0xFFFF7A52), Color(0xFFBF360C)),
  ROSE("Rose", Color(0xFFFF5C93), Color(0xFFB01550)),
  AMBER("Amber", Color(0xFFFFD54F), Color(0xFFB45309)),
  SKY("Sky", Color(0xFF5FA3FF), Color(0xFF1350A8))
}

@Immutable
data class HistoryEntry(
  val id: Long,
  val expression: String,
  val result: String,
  val timestampMillis: Long,
  val isFavorite: Boolean = false
)

@Immutable
data class AppPreferences(
  val themeStyle: AppThemeStyle = AppThemeStyle.LIQUID_GLASS,
  val themeMode: ThemeMode = ThemeMode.DARK,
  val accentPreset: AccentPreset = AccentPreset.CYAN,
  val hapticsEnabled: Boolean = true,
  val livePreviewEnabled: Boolean = true,
  val angleUnit: AngleUnit = AngleUnit.DEG,
  val currencySymbol: String = "₹",
  val memoryValue: Double = 0.0,
  val hasMemory: Boolean = false
)

class PreferencesStore(context: Context) {

  private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun loadPreferences(): AppPreferences {
    val styleName = prefs.getString(KEY_THEME_STYLE, AppThemeStyle.LIQUID_GLASS.name)
    val modeName = prefs.getString(KEY_THEME_MODE, ThemeMode.DARK.name)
    val accentName = prefs.getString(KEY_ACCENT, AccentPreset.CYAN.name)
    val angleName = prefs.getString(KEY_ANGLE_UNIT, AngleUnit.DEG.name)

    return AppPreferences(
      themeStyle = AppThemeStyle.entries.find { it.name == styleName } ?: AppThemeStyle.LIQUID_GLASS,
      themeMode = ThemeMode.entries.find { it.name == modeName } ?: ThemeMode.DARK,
      accentPreset = AccentPreset.entries.find { it.name == accentName } ?: AccentPreset.CYAN,
      hapticsEnabled = prefs.getBoolean(KEY_HAPTICS, true),
      livePreviewEnabled = prefs.getBoolean(KEY_LIVE_PREVIEW, true),
      angleUnit = AngleUnit.entries.find { it.name == angleName } ?: AngleUnit.DEG,
      currencySymbol = prefs.getString(KEY_CURRENCY, "₹") ?: "₹",
      memoryValue = prefs.getString(KEY_MEMORY, "0")?.toDoubleOrNull() ?: 0.0,
      hasMemory = prefs.getBoolean(KEY_HAS_MEMORY, false)
    )
  }

  fun savePreferences(p: AppPreferences) {
    prefs.edit()
      .putString(KEY_THEME_STYLE, p.themeStyle.name)
      .putString(KEY_THEME_MODE, p.themeMode.name)
      .putString(KEY_ACCENT, p.accentPreset.name)
      .putBoolean(KEY_HAPTICS, p.hapticsEnabled)
      .putBoolean(KEY_LIVE_PREVIEW, p.livePreviewEnabled)
      .putString(KEY_ANGLE_UNIT, p.angleUnit.name)
      .putString(KEY_CURRENCY, p.currencySymbol)
      .putString(KEY_MEMORY, p.memoryValue.toString())
      .putBoolean(KEY_HAS_MEMORY, p.hasMemory)
      .apply()
  }

  fun loadHistory(): List<HistoryEntry> {
    val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
    return try {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          try {
            val obj = arr.getJSONObject(i)
            add(
              HistoryEntry(
                id = obj.optLong("id", System.nanoTime() + i),
                expression = obj.getString("expr"),
                result = obj.getString("res"),
                timestampMillis = obj.optLong("ts", System.currentTimeMillis()),
                isFavorite = obj.optBoolean("fav", false)
              )
            )
          } catch (_: Exception) {
            // Skip malformed single entry instead of losing entire history
          }
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  fun saveHistory(entries: List<HistoryEntry>) {
    val capped = entries.take(MAX_HISTORY)
    val arr = JSONArray()
    capped.forEach { entry ->
      arr.put(
        JSONObject()
          .put("id", entry.id)
          .put("expr", entry.expression)
          .put("res", entry.result)
          .put("ts", entry.timestampMillis)
          .put("fav", entry.isFavorite)
      )
    }
    prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
  }

  companion object {
    private const val PREFS_NAME = "liquid_glass_calc_prefs"
    private const val KEY_THEME_STYLE = "theme_style"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_ACCENT = "accent_preset"
    private const val KEY_HAPTICS = "haptics_enabled"
    private const val KEY_LIVE_PREVIEW = "live_preview_enabled"
    private const val KEY_ANGLE_UNIT = "angle_unit"
    private const val KEY_CURRENCY = "currency_symbol"
    private const val KEY_MEMORY = "memory_value"
    private const val KEY_HAS_MEMORY = "has_memory"
    private const val KEY_HISTORY = "calc_history"
    private const val MAX_HISTORY = 100
  }
}
