package com.example.liquidglasscalculator.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.liquidglasscalculator.data.AccentPreset
import com.example.liquidglasscalculator.data.AppThemeStyle
import com.example.liquidglasscalculator.data.ThemeMode

@Immutable
data class CalculatorPalette(
  val isDark: Boolean,
  val style: AppThemeStyle,
  val background: Color,
  val showAmbientOrbs: Boolean,
  val orbColors: List<Color>,
  val panelFillTop: Color,
  val panelFillBottom: Color,
  val panelBorderTop: Color,
  val panelBorderBottom: Color,
  val panelBorderWidth: Dp,
  val numberKeyFillTop: Color,
  val numberKeyFillBottom: Color,
  val functionKeyFillTop: Color,
  val functionKeyFillBottom: Color,
  val operatorKeyFillTop: Color,
  val operatorKeyFillBottom: Color,
  val equalsKeyFillTop: Color,
  val equalsKeyFillBottom: Color,
  val keyBorderTop: Color,
  val keyBorderBottom: Color,
  val keyBorderWidth: Dp,
  val textPrimary: Color,
  val textSecondary: Color,
  val textMuted: Color,
  val textOperator: Color,
  val textFunction: Color,
  val textOnEquals: Color,
  val accent: Color,
  val accentSecondary: Color,
  val accentSoft: Color,
  val sheetBackground: Color,
  val sheetSurface: Color,
  val pillTrack: Color,
  val pillActive: Color,
  val pillTextActive: Color,
  val pillTextInactive: Color,
  val divider: Color,
  val danger: Color,
  val keyCornerRadius: Dp,
  val panelCornerRadius: Dp
)

val LocalCalcPalette = staticCompositionLocalOf<CalculatorPalette> {
  buildPalette(AppThemeStyle.LIQUID_GLASS, true, AccentPreset.CYAN, null)
}

fun Color.contrastContent(): Color =
  if (luminance() > 0.45f) Color(0xFF0A1220) else Color(0xFFFFFFFF)

private fun buildPalette(
  style: AppThemeStyle,
  isDark: Boolean,
  accentPreset: AccentPreset,
  dynamicScheme: ColorScheme?
): CalculatorPalette {
  val chosenAccent = if (isDark) accentPreset.darkColor else accentPreset.lightColor

  return when (style) {
    AppThemeStyle.LIQUID_GLASS -> {
      if (isDark) {
        CalculatorPalette(
          isDark = true,
          style = style,
          background = Color(0xFF070B19),
          showAmbientOrbs = true,
          orbColors = listOf(chosenAccent, Color(0xFF7C4DFF), Color(0xFFFF4081)),
          panelFillTop = Color.White.copy(alpha = 0.14f),
          panelFillBottom = Color.White.copy(alpha = 0.05f),
          panelBorderTop = Color.White.copy(alpha = 0.45f),
          panelBorderBottom = chosenAccent.copy(alpha = 0.22f),
          panelBorderWidth = 1.2.dp,
          numberKeyFillTop = Color.White.copy(alpha = 0.15f),
          numberKeyFillBottom = Color.White.copy(alpha = 0.06f),
          functionKeyFillTop = chosenAccent.copy(alpha = 0.20f),
          functionKeyFillBottom = Color.White.copy(alpha = 0.08f),
          operatorKeyFillTop = chosenAccent.copy(alpha = 0.30f),
          operatorKeyFillBottom = chosenAccent.copy(alpha = 0.12f),
          equalsKeyFillTop = chosenAccent.copy(alpha = 0.95f),
          equalsKeyFillBottom = chosenAccent.copy(alpha = 0.72f),
          keyBorderTop = Color.White.copy(alpha = 0.45f),
          keyBorderBottom = Color.White.copy(alpha = 0.10f),
          keyBorderWidth = 1.dp,
          textPrimary = Color.White,
          textSecondary = Color.White.copy(alpha = 0.72f),
          textMuted = Color.White.copy(alpha = 0.48f),
          textOperator = chosenAccent,
          textFunction = Color(0xFFE3F2FD),
          textOnEquals = chosenAccent.contrastContent(),
          accent = chosenAccent,
          accentSecondary = Color(0xFFB388FF),
          accentSoft = chosenAccent.copy(alpha = 0.18f),
          sheetBackground = Color(0xFF10162B),
          sheetSurface = Color.White.copy(alpha = 0.08f),
          pillTrack = Color.White.copy(alpha = 0.09f),
          pillActive = chosenAccent.copy(alpha = 0.25f),
          pillTextActive = Color.White,
          pillTextInactive = Color.White.copy(alpha = 0.62f),
          divider = Color.White.copy(alpha = 0.12f),
          danger = Color(0xFFFF6B81),
          keyCornerRadius = 24.dp,
          panelCornerRadius = 32.dp
        )
      } else {
        CalculatorPalette(
          isDark = false,
          style = style,
          background = Color(0xFFDCE5F0),
          showAmbientOrbs = true,
          orbColors = listOf(chosenAccent.copy(alpha = 0.48f), Color(0xFF8AB9EC), Color(0xFFE5A4BE)),
          panelFillTop = Color(0xFFF0F4FA).copy(alpha = 0.88f),
          panelFillBottom = Color(0xFFE3EAF4).copy(alpha = 0.78f),
          panelBorderTop = Color(0xFFF8FAFC).copy(alpha = 0.82f),
          panelBorderBottom = Color(0xFF1E293B).copy(alpha = 0.14f),
          panelBorderWidth = 1.1.dp,
          numberKeyFillTop = Color(0xFFF2F5FA).copy(alpha = 0.90f),
          numberKeyFillBottom = Color(0xFFE6ECF4).copy(alpha = 0.82f),
          functionKeyFillTop = Color(0xFFD7E2F0).copy(alpha = 0.92f),
          functionKeyFillBottom = Color(0xFFCBD8EA).copy(alpha = 0.88f),
          operatorKeyFillTop = chosenAccent.copy(alpha = 0.24f),
          operatorKeyFillBottom = chosenAccent.copy(alpha = 0.16f),
          equalsKeyFillTop = chosenAccent,
          equalsKeyFillBottom = chosenAccent.copy(alpha = 0.86f),
          keyBorderTop = Color(0xFFF8FAFC).copy(alpha = 0.75f),
          keyBorderBottom = Color(0xFF0F172A).copy(alpha = 0.12f),
          keyBorderWidth = 0.9.dp,
          textPrimary = Color(0xFF111827),
          textSecondary = Color(0xFF334155),
          textMuted = Color(0xFF526075),
          textOperator = chosenAccent,
          textFunction = Color(0xFF1E293B),
          textOnEquals = chosenAccent.contrastContent(),
          accent = chosenAccent,
          accentSecondary = Color(0xFF5B3FD9),
          accentSoft = chosenAccent.copy(alpha = 0.16f),
          sheetBackground = Color(0xFFE8EEF6),
          sheetSurface = Color(0xFFF3F6FB),
          pillTrack = Color(0xFF0F172A).copy(alpha = 0.09f),
          pillActive = Color(0xFFF4F7FB),
          pillTextActive = Color(0xFF0F172A),
          pillTextInactive = Color(0xFF475569),
          divider = Color(0xFF0F172A).copy(alpha = 0.12f),
          danger = Color(0xFFC62828),
          keyCornerRadius = 24.dp,
          panelCornerRadius = 32.dp
        )
      }
    }

    AppThemeStyle.AMOLED_BLACK -> {
      if (isDark) {
        CalculatorPalette(
          isDark = true,
          style = style,
          background = Color(0xFF000000),
          showAmbientOrbs = false,
          orbColors = emptyList(),
          panelFillTop = Color(0xFF0A0A0A),
          panelFillBottom = Color(0xFF050505),
          panelBorderTop = Color(0xFF262626),
          panelBorderBottom = Color(0xFF1A1A1A),
          panelBorderWidth = 1.dp,
          numberKeyFillTop = Color(0xFF141414),
          numberKeyFillBottom = Color(0xFF0E0E0E),
          functionKeyFillTop = Color(0xFF222222),
          functionKeyFillBottom = Color(0xFF1A1A1A),
          operatorKeyFillTop = chosenAccent.copy(alpha = 0.22f),
          operatorKeyFillBottom = chosenAccent.copy(alpha = 0.16f),
          equalsKeyFillTop = chosenAccent,
          equalsKeyFillBottom = chosenAccent,
          keyBorderTop = Color(0xFF2A2A2A),
          keyBorderBottom = Color(0xFF171717),
          keyBorderWidth = 0.9.dp,
          textPrimary = Color.White,
          textSecondary = Color(0xFFB5B5B5),
          textMuted = Color(0xFF707070),
          textOperator = chosenAccent,
          textFunction = Color(0xFFE0E0E0),
          textOnEquals = chosenAccent.contrastContent(),
          accent = chosenAccent,
          accentSecondary = Color(0xFFFFFFFF),
          accentSoft = chosenAccent.copy(alpha = 0.18f),
          sheetBackground = Color(0xFF080808),
          sheetSurface = Color(0xFF151515),
          pillTrack = Color(0xFF141414),
          pillActive = Color(0xFF282828),
          pillTextActive = Color.White,
          pillTextInactive = Color(0xFF8A8A8A),
          divider = Color(0xFF222222),
          danger = Color(0xFFFF5252),
          keyCornerRadius = 26.dp,
          panelCornerRadius = 28.dp
        )
      } else {
        // High contrast light fallback
        buildPalette(AppThemeStyle.MINIMAL, false, accentPreset, dynamicScheme)
      }
    }

    AppThemeStyle.MATERIAL_YOU -> {
      if (dynamicScheme != null) {
        val bg = if (isDark) dynamicScheme.surfaceContainerLowest else dynamicScheme.surfaceContainerLow
        val panelTop = if (isDark) dynamicScheme.surfaceContainerHigh else dynamicScheme.surfaceContainerHigh
        val panelBot = dynamicScheme.surfaceContainer
        CalculatorPalette(
          isDark = isDark,
          style = style,
          background = bg,
          showAmbientOrbs = false,
          orbColors = emptyList(),
          panelFillTop = panelTop,
          panelFillBottom = panelBot,
          panelBorderTop = dynamicScheme.outlineVariant.copy(alpha = if (isDark) 0.55f else 0.70f),
          panelBorderBottom = dynamicScheme.primary.copy(alpha = if (isDark) 0.22f else 0.16f),
          panelBorderWidth = 1.dp,
          numberKeyFillTop = dynamicScheme.surfaceContainerHigh,
          numberKeyFillBottom = dynamicScheme.surfaceContainer,
          functionKeyFillTop = dynamicScheme.secondaryContainer,
          functionKeyFillBottom = dynamicScheme.secondaryContainer.copy(alpha = 0.90f),
          operatorKeyFillTop = dynamicScheme.tertiaryContainer,
          operatorKeyFillBottom = dynamicScheme.tertiaryContainer.copy(alpha = 0.90f),
          equalsKeyFillTop = dynamicScheme.primary,
          equalsKeyFillBottom = dynamicScheme.primary.copy(alpha = 0.88f),
          keyBorderTop = dynamicScheme.outlineVariant.copy(alpha = if (isDark) 0.35f else 0.50f),
          keyBorderBottom = dynamicScheme.outlineVariant.copy(alpha = 0.12f),
          keyBorderWidth = 0.8.dp,
          textPrimary = dynamicScheme.onSurface,
          textSecondary = dynamicScheme.onSurfaceVariant,
          textMuted = dynamicScheme.onSurfaceVariant.copy(alpha = 0.72f),
          textOperator = dynamicScheme.onTertiaryContainer,
          textFunction = dynamicScheme.onSecondaryContainer,
          textOnEquals = dynamicScheme.onPrimary,
          accent = dynamicScheme.primary,
          accentSecondary = dynamicScheme.tertiary,
          accentSoft = dynamicScheme.primaryContainer.copy(alpha = 0.60f),
          sheetBackground = dynamicScheme.surfaceContainerLow,
          sheetSurface = dynamicScheme.surfaceContainerHigh,
          pillTrack = dynamicScheme.surfaceContainerHighest,
          pillActive = dynamicScheme.primaryContainer,
          pillTextActive = dynamicScheme.onPrimaryContainer,
          pillTextInactive = dynamicScheme.onSurfaceVariant,
          divider = dynamicScheme.outlineVariant.copy(alpha = 0.50f),
          danger = dynamicScheme.error,
          keyCornerRadius = 28.dp,
          panelCornerRadius = 32.dp
        )
      } else {
        // Expressive tonal fallback for Android < 12 derived cleanly from chosenAccent
        val bg = if (isDark) Color(0xFF0E1117) else Color(0xFFE6EAF2)
        val panelTop = if (isDark) Color(0xFF1A202C) else Color(0xFFF3F6FA)
        val panelBot = if (isDark) Color(0xFF151A24) else Color(0xFFE9EEF6)
        val keyNumTop = if (isDark) Color(0xFF202736) else Color(0xFFF2F5FA)
        val keyNumBot = if (isDark) Color(0xFF1A202D) else Color(0xFFE4E9F2)
        val keyFuncTop = if (isDark) Color(0xFF2C364A) else Color(0xFFD5DDEC)
        val keyFuncBot = if (isDark) Color(0xFF252E3F) else Color(0xFFC8D2E5)
        val keyOpTop = chosenAccent.copy(alpha = if (isDark) 0.34f else 0.24f)
        val keyOpBot = chosenAccent.copy(alpha = if (isDark) 0.24f else 0.16f)
        CalculatorPalette(
          isDark = isDark,
          style = style,
          background = bg,
          showAmbientOrbs = false,
          orbColors = emptyList(),
          panelFillTop = panelTop,
          panelFillBottom = panelBot,
          panelBorderTop = if (isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.72f),
          panelBorderBottom = chosenAccent.copy(alpha = if (isDark) 0.22f else 0.18f),
          panelBorderWidth = 1.dp,
          numberKeyFillTop = keyNumTop,
          numberKeyFillBottom = keyNumBot,
          functionKeyFillTop = keyFuncTop,
          functionKeyFillBottom = keyFuncBot,
          operatorKeyFillTop = keyOpTop,
          operatorKeyFillBottom = keyOpBot,
          equalsKeyFillTop = chosenAccent,
          equalsKeyFillBottom = chosenAccent.copy(alpha = 0.86f),
          keyBorderTop = if (isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.65f),
          keyBorderBottom = if (isDark) Color.Black.copy(alpha = 0.25f) else Color(0xFF0F172A).copy(alpha = 0.10f),
          keyBorderWidth = 0.8.dp,
          textPrimary = if (isDark) Color(0xFFEEF2FA) else Color(0xFF111827),
          textSecondary = if (isDark) Color(0xFFB3BDD1) else Color(0xFF374151),
          textMuted = if (isDark) Color(0xFF8390A8) else Color(0xFF5A6577),
          textOperator = if (isDark) Color.White else chosenAccent,
          textFunction = if (isDark) Color(0xFFDAE2F5) else Color(0xFF1E293B),
          textOnEquals = chosenAccent.contrastContent(),
          accent = chosenAccent,
          accentSecondary = if (isDark) Color(0xFFB4C5FF) else Color(0xFF4338CA),
          accentSoft = chosenAccent.copy(alpha = if (isDark) 0.22f else 0.16f),
          sheetBackground = if (isDark) Color(0xFF141821) else Color(0xFFECEFF6),
          sheetSurface = if (isDark) Color(0xFF1D2330) else Color(0xFFF5F7FB),
          pillTrack = if (isDark) Color(0xFF202736) else Color(0xFFDDE3EE),
          pillActive = chosenAccent.copy(alpha = if (isDark) 0.30f else 0.22f),
          pillTextActive = if (isDark) Color.White else Color(0xFF0F172A),
          pillTextInactive = if (isDark) Color(0xFFA0ABC0) else Color(0xFF475569),
          divider = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF0F172A).copy(alpha = 0.10f),
          danger = if (isDark) Color(0xFFFF8A80) else Color(0xFFC62828),
          keyCornerRadius = 28.dp,
          panelCornerRadius = 32.dp
        )
      }
    }

    AppThemeStyle.PASTEL -> {
      if (isDark) {
        CalculatorPalette(
          isDark = true,
          style = style,
          background = Color(0xFF1B1626),
          showAmbientOrbs = true,
          orbColors = listOf(Color(0xFFB39DDB), Color(0xFFF48FB1), Color(0xFF80CBC4)),
          panelFillTop = Color(0xFF2C233D).copy(alpha = 0.78f),
          panelFillBottom = Color(0xFF231C31).copy(alpha = 0.65f),
          panelBorderTop = Color(0xFFE1BEE7).copy(alpha = 0.28f),
          panelBorderBottom = Color(0xFFF8BBD0).copy(alpha = 0.16f),
          panelBorderWidth = 1.dp,
          numberKeyFillTop = Color(0xFF332947).copy(alpha = 0.85f),
          numberKeyFillBottom = Color(0xFF292139).copy(alpha = 0.85f),
          functionKeyFillTop = Color(0xFF4A385C).copy(alpha = 0.82f),
          functionKeyFillBottom = Color(0xFF3B2D4A).copy(alpha = 0.82f),
          operatorKeyFillTop = Color(0xFFF48FB1).copy(alpha = 0.34f),
          operatorKeyFillBottom = Color(0xFFCE93D8).copy(alpha = 0.24f),
          equalsKeyFillTop = Color(0xFF80CBC4),
          equalsKeyFillBottom = Color(0xFF4DB6AC),
          keyBorderTop = Color.White.copy(alpha = 0.16f),
          keyBorderBottom = Color.White.copy(alpha = 0.05f),
          keyBorderWidth = 0.8.dp,
          textPrimary = Color(0xFFFFF8FC),
          textSecondary = Color(0xFFD7C8E6),
          textMuted = Color(0xFF9F8EB5),
          textOperator = Color(0xFFFFC1E3),
          textFunction = Color(0xFFE1BEE7),
          textOnEquals = Color(0xFF0A2422),
          accent = Color(0xFF80CBC4),
          accentSecondary = Color(0xFFF48FB1),
          accentSoft = Color(0xFFF48FB1).copy(alpha = 0.22f),
          sheetBackground = Color(0xFF211B2E),
          sheetSurface = Color(0xFF2E2540),
          pillTrack = Color(0xFF2A213A),
          pillActive = Color(0xFFF48FB1).copy(alpha = 0.30f),
          pillTextActive = Color.White,
          pillTextInactive = Color(0xFFBBAACC),
          divider = Color.White.copy(alpha = 0.10f),
          danger = Color(0xFFFF8A80),
          keyCornerRadius = 28.dp,
          panelCornerRadius = 32.dp
        )
      } else {
        CalculatorPalette(
          isDark = false,
          style = style,
          background = Color(0xFFF3DDE9),
          showAmbientOrbs = true,
          orbColors = listOf(Color(0xFFF472B6).copy(alpha = 0.45f), Color(0xFF34D399).copy(alpha = 0.38f), Color(0xFFA78BFA).copy(alpha = 0.45f)),
          panelFillTop = Color(0xFFFAF0F6).copy(alpha = 0.90f),
          panelFillBottom = Color(0xFFF2E2EC).copy(alpha = 0.84f),
          panelBorderTop = Color(0xFFFDF7FA).copy(alpha = 0.82f),
          panelBorderBottom = Color(0xFFBE185D).copy(alpha = 0.16f),
          panelBorderWidth = 1.1.dp,
          numberKeyFillTop = Color(0xFFFAF2F7).copy(alpha = 0.92f),
          numberKeyFillBottom = Color(0xFFF2E5EE).copy(alpha = 0.88f),
          functionKeyFillTop = Color(0xFFDDD0FA),
          functionKeyFillBottom = Color(0xFFCFC0F5),
          operatorKeyFillTop = Color(0xFFF6CBE2),
          operatorKeyFillBottom = Color(0xFFEFB2D2),
          equalsKeyFillTop = Color(0xFF34D399),
          equalsKeyFillBottom = Color(0xFF10B981),
          keyBorderTop = Color(0xFFFDF7FA).copy(alpha = 0.78f),
          keyBorderBottom = Color(0xFF831843).copy(alpha = 0.12f),
          keyBorderWidth = 0.9.dp,
          textPrimary = Color(0xFF26132E),
          textSecondary = Color(0xFF543563),
          textMuted = Color(0xFF78548B),
          textOperator = Color(0xFF831843),
          textFunction = Color(0xFF4C1D95),
          textOnEquals = Color(0xFF042F2E),
          accent = Color(0xFF047857),
          accentSecondary = Color(0xFFBE185D),
          accentSoft = Color(0xFFF4B6D6).copy(alpha = 0.65f),
          sheetBackground = Color(0xFFF5E6EF),
          sheetSurface = Color(0xFFFCF4F8),
          pillTrack = Color(0xFFE6D4F0),
          pillActive = Color(0xFFFCF5F9),
          pillTextActive = Color(0xFF3B0764),
          pillTextInactive = Color(0xFF6B4685),
          divider = Color(0xFF4C1D95).copy(alpha = 0.13f),
          danger = Color(0xFFBE123C),
          keyCornerRadius = 28.dp,
          panelCornerRadius = 32.dp
        )
      }
    }

    AppThemeStyle.MINIMAL -> {
      val bg = if (isDark) Color(0xFF121214) else Color(0xFFE6E9EE)
      val panelTop = if (isDark) Color(0xFF18181B) else Color(0xFFF2F4F7)
      val panelBot = if (isDark) Color(0xFF18181B) else Color(0xFFECEFF4)
      val border = if (isDark) Color(0xFF2C2C31) else Color(0xFFCFD5DF)
      val keyNum = if (isDark) Color(0xFF1C1C20) else Color(0xFFEDF0F4)
      val keyFunc = if (isDark) Color(0xFF26262B) else Color(0xFFD5DBE5)
      val keyOp = if (isDark) Color(0xFF27272A) else Color(0xFFCBD3E0)
      CalculatorPalette(
        isDark = isDark,
        style = style,
        background = bg,
        showAmbientOrbs = false,
        orbColors = emptyList(),
        panelFillTop = panelTop,
        panelFillBottom = panelBot,
        panelBorderTop = border,
        panelBorderBottom = border,
        panelBorderWidth = 1.dp,
        numberKeyFillTop = keyNum,
        numberKeyFillBottom = keyNum,
        functionKeyFillTop = keyFunc,
        functionKeyFillBottom = keyFunc,
        operatorKeyFillTop = keyOp,
        operatorKeyFillBottom = keyOp,
        equalsKeyFillTop = chosenAccent,
        equalsKeyFillBottom = chosenAccent,
        keyBorderTop = border,
        keyBorderBottom = border,
        keyBorderWidth = 0.8.dp,
        textPrimary = if (isDark) Color(0xFFF4F4F5) else Color(0xFF0F172A),
        textSecondary = if (isDark) Color(0xFFA1A1AA) else Color(0xFF334155),
        textMuted = if (isDark) Color(0xFF71717A) else Color(0xFF4B5563),
        textOperator = chosenAccent,
        textFunction = if (isDark) Color(0xFFD4D4D8) else Color(0xFF1E293B),
        textOnEquals = chosenAccent.contrastContent(),
        accent = chosenAccent,
        accentSecondary = if (isDark) Color(0xFFD4D4D8) else Color(0xFF334155),
        accentSoft = chosenAccent.copy(alpha = 0.16f),
        sheetBackground = bg,
        sheetSurface = panelTop,
        pillTrack = if (isDark) Color(0xFF1F1F23) else Color(0xFFD6DCE6),
        pillActive = if (isDark) Color(0xFF323238) else Color(0xFFF5F7FA),
        pillTextActive = if (isDark) Color.White else Color(0xFF0F172A),
        pillTextInactive = if (isDark) Color(0xFF9CA3AF) else Color(0xFF475569),
        divider = border,
        danger = Color(0xFFDC2626),
        keyCornerRadius = 18.dp,
        panelCornerRadius = 22.dp
      )
    }

    AppThemeStyle.DYNAMIC -> {
      if (dynamicScheme != null) {
        val bg = dynamicScheme.background
        val primary = dynamicScheme.primary
        val secondary = dynamicScheme.secondary
        val tertiary = dynamicScheme.tertiary
        CalculatorPalette(
          isDark = isDark,
          style = style,
          background = bg,
          showAmbientOrbs = true,
          orbColors = listOf(primary.copy(alpha = 0.7f), tertiary.copy(alpha = 0.6f), secondary.copy(alpha = 0.5f)),
          panelFillTop = dynamicScheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.72f else 0.85f),
          panelFillBottom = dynamicScheme.surfaceContainer.copy(alpha = if (isDark) 0.58f else 0.72f),
          panelBorderTop = primary.copy(alpha = 0.35f),
          panelBorderBottom = secondary.copy(alpha = 0.18f),
          panelBorderWidth = 1.dp,
          numberKeyFillTop = dynamicScheme.surfaceContainerHigh.copy(alpha = 0.88f),
          numberKeyFillBottom = dynamicScheme.surfaceContainer.copy(alpha = 0.82f),
          functionKeyFillTop = dynamicScheme.secondaryContainer,
          functionKeyFillBottom = dynamicScheme.secondaryContainer.copy(alpha = 0.88f),
          operatorKeyFillTop = dynamicScheme.primaryContainer,
          operatorKeyFillBottom = dynamicScheme.primaryContainer.copy(alpha = 0.88f),
          equalsKeyFillTop = primary,
          equalsKeyFillBottom = primary.copy(alpha = 0.86f),
          keyBorderTop = dynamicScheme.outlineVariant.copy(alpha = 0.45f),
          keyBorderBottom = dynamicScheme.outlineVariant.copy(alpha = 0.15f),
          keyBorderWidth = 0.8.dp,
          textPrimary = dynamicScheme.onSurface,
          textSecondary = dynamicScheme.onSurfaceVariant,
          textMuted = dynamicScheme.onSurfaceVariant.copy(alpha = 0.68f),
          textOperator = dynamicScheme.onPrimaryContainer,
          textFunction = dynamicScheme.onSecondaryContainer,
          textOnEquals = dynamicScheme.onPrimary,
          accent = primary,
          accentSecondary = tertiary,
          accentSoft = dynamicScheme.primaryContainer.copy(alpha = 0.55f),
          sheetBackground = dynamicScheme.surfaceContainerLow,
          sheetSurface = dynamicScheme.surfaceContainerHigh,
          pillTrack = dynamicScheme.surfaceContainerHighest.copy(alpha = 0.75f),
          pillActive = dynamicScheme.primaryContainer,
          pillTextActive = dynamicScheme.onPrimaryContainer,
          pillTextInactive = dynamicScheme.onSurfaceVariant,
          divider = dynamicScheme.outlineVariant.copy(alpha = 0.45f),
          danger = dynamicScheme.error,
          keyCornerRadius = 26.dp,
          panelCornerRadius = 32.dp
        )
      } else {
        // Fallback for Android < 12
        buildPalette(AppThemeStyle.LIQUID_GLASS, isDark, accentPreset, null)
      }
    }
  }
}

@Composable
fun LiquidGlassCalculatorTheme(
  themeStyle: AppThemeStyle = AppThemeStyle.LIQUID_GLASS,
  themeMode: ThemeMode = ThemeMode.DARK,
  accentPreset: AccentPreset = AccentPreset.CYAN,
  content: @Composable () -> Unit
) {
  val systemDark = isSystemInDarkTheme()
  val isDark = when (themeMode) {
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
    ThemeMode.SYSTEM -> systemDark
  }

  val context = LocalContext.current
  val dynamicScheme = if (
    (themeStyle == AppThemeStyle.DYNAMIC || themeStyle == AppThemeStyle.MATERIAL_YOU) &&
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
  ) {
    if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
  } else {
    null
  }

  val targetPalette = androidx.compose.runtime.remember(themeStyle, isDark, accentPreset, dynamicScheme) {
    buildPalette(themeStyle, isDark, accentPreset, dynamicScheme)
  }

  val animSpec = AppMotion.colorTransition()
  val bg by animateColorAsState(targetPalette.background, animSpec, label = "th_bg")
  val panelTop by animateColorAsState(targetPalette.panelFillTop, animSpec, label = "th_pTop")
  val panelBot by animateColorAsState(targetPalette.panelFillBottom, animSpec, label = "th_pBot")
  val panelBdrTop by animateColorAsState(targetPalette.panelBorderTop, animSpec, label = "th_pbTop")
  val panelBdrBot by animateColorAsState(targetPalette.panelBorderBottom, animSpec, label = "th_pbBot")
  val numTop by animateColorAsState(targetPalette.numberKeyFillTop, animSpec, label = "th_nTop")
  val numBot by animateColorAsState(targetPalette.numberKeyFillBottom, animSpec, label = "th_nBot")
  val fnTop by animateColorAsState(targetPalette.functionKeyFillTop, animSpec, label = "th_fTop")
  val fnBot by animateColorAsState(targetPalette.functionKeyFillBottom, animSpec, label = "th_fBot")
  val opTop by animateColorAsState(targetPalette.operatorKeyFillTop, animSpec, label = "th_oTop")
  val opBot by animateColorAsState(targetPalette.operatorKeyFillBottom, animSpec, label = "th_oBot")
  val eqTop by animateColorAsState(targetPalette.equalsKeyFillTop, animSpec, label = "th_eTop")
  val eqBot by animateColorAsState(targetPalette.equalsKeyFillBottom, animSpec, label = "th_eBot")
  val textPri by animateColorAsState(targetPalette.textPrimary, animSpec, label = "th_tPri")
  val textSec by animateColorAsState(targetPalette.textSecondary, animSpec, label = "th_tSec")
  val textMut by animateColorAsState(targetPalette.textMuted, animSpec, label = "th_tMut")
  val textOp by animateColorAsState(targetPalette.textOperator, animSpec, label = "th_tOp")
  val textFn by animateColorAsState(targetPalette.textFunction, animSpec, label = "th_tFn")
  val textEq by animateColorAsState(targetPalette.textOnEquals, animSpec, label = "th_tEq")
  val accent by animateColorAsState(targetPalette.accent, animSpec, label = "th_acc")
  val accentSec by animateColorAsState(targetPalette.accentSecondary, animSpec, label = "th_accSec")
  val accentSoft by animateColorAsState(targetPalette.accentSoft, animSpec, label = "th_accSoft")
  val sheetBg by animateColorAsState(targetPalette.sheetBackground, animSpec, label = "th_shBg")
  val sheetSurf by animateColorAsState(targetPalette.sheetSurface, animSpec, label = "th_shSf")
  val pillTrack by animateColorAsState(targetPalette.pillTrack, animSpec, label = "th_pTr")
  val pillActive by animateColorAsState(targetPalette.pillActive, animSpec, label = "th_pAc")
  val pillTxtAct by animateColorAsState(targetPalette.pillTextActive, animSpec, label = "th_pTA")
  val pillTxtInact by animateColorAsState(targetPalette.pillTextInactive, animSpec, label = "th_pTI")
  val divider by animateColorAsState(targetPalette.divider, animSpec, label = "th_div")
  val keyCorner by androidx.compose.animation.core.animateDpAsState(targetPalette.keyCornerRadius, AppMotion.dpSpring(), label = "th_kc")
  val panelCorner by androidx.compose.animation.core.animateDpAsState(targetPalette.panelCornerRadius, AppMotion.dpSpring(), label = "th_pc")

  val palette = targetPalette.copy(
    background = bg,
    panelFillTop = panelTop,
    panelFillBottom = panelBot,
    panelBorderTop = panelBdrTop,
    panelBorderBottom = panelBdrBot,
    numberKeyFillTop = numTop,
    numberKeyFillBottom = numBot,
    functionKeyFillTop = fnTop,
    functionKeyFillBottom = fnBot,
    operatorKeyFillTop = opTop,
    operatorKeyFillBottom = opBot,
    equalsKeyFillTop = eqTop,
    equalsKeyFillBottom = eqBot,
    textPrimary = textPri,
    textSecondary = textSec,
    textMuted = textMut,
    textOperator = textOp,
    textFunction = textFn,
    textOnEquals = textEq,
    accent = accent,
    accentSecondary = accentSec,
    accentSoft = accentSoft,
    sheetBackground = sheetBg,
    sheetSurface = sheetSurf,
    pillTrack = pillTrack,
    pillActive = pillActive,
    pillTextActive = pillTxtAct,
    pillTextInactive = pillTxtInact,
    divider = divider,
    keyCornerRadius = keyCorner,
    panelCornerRadius = panelCorner
  )

  val colorScheme = dynamicScheme ?: if (isDark) {
    darkColorScheme(
      primary = palette.accent,
      onPrimary = palette.textOnEquals,
      secondary = palette.accentSecondary,
      background = palette.background,
      onBackground = palette.textPrimary,
      surface = palette.sheetBackground,
      onSurface = palette.textPrimary,
      error = palette.danger
    )
  } else {
    lightColorScheme(
      primary = palette.accent,
      onPrimary = palette.textOnEquals,
      secondary = palette.accentSecondary,
      background = palette.background,
      onBackground = palette.textPrimary,
      surface = palette.sheetBackground,
      onSurface = palette.textPrimary,
      error = palette.danger
    )
  }

  CompositionLocalProvider(LocalCalcPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content
    )
  }
}
