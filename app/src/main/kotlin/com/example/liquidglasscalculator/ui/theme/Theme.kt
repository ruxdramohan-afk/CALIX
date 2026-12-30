package com.example.liquidglasscalculator.ui.theme

import android.os.Build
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
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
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
  val usesExpressiveIcons: Boolean,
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

val LocalCalcPalette = compositionLocalOf<CalculatorPalette> {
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
          usesExpressiveIcons = false,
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
          usesExpressiveIcons = false,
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
          usesExpressiveIcons = false,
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
        // High-contrast crisp daylight fallback for AMOLED
        CalculatorPalette(
          isDark = false,
          style = style,
          usesExpressiveIcons = false,
          background = Color(0xFFE9ECF2),
          showAmbientOrbs = false,
          orbColors = emptyList(),
          panelFillTop = Color(0xFFF6F7FA),
          panelFillBottom = Color(0xFFEDEFF4),
          panelBorderTop = Color(0xFFD0D6E0),
          panelBorderBottom = Color(0xFFD0D6E0),
          panelBorderWidth = 1.dp,
          numberKeyFillTop = Color(0xFFF3F5F8),
          numberKeyFillBottom = Color(0xFFE8ECF2),
          functionKeyFillTop = Color(0xFFD6DCE6),
          functionKeyFillBottom = Color(0xFFCBD2DF),
          operatorKeyFillTop = chosenAccent.copy(alpha = 0.22f),
          operatorKeyFillBottom = chosenAccent.copy(alpha = 0.16f),
          equalsKeyFillTop = chosenAccent,
          equalsKeyFillBottom = chosenAccent,
          keyBorderTop = Color(0xFFD0D6E0),
          keyBorderBottom = Color(0xFFBFC7D4),
          keyBorderWidth = 0.9.dp,
          textPrimary = Color(0xFF0B0E14),
          textSecondary = Color(0xFF334155),
          textMuted = Color(0xFF526075),
          textOperator = chosenAccent,
          textFunction = Color(0xFF1E293B),
          textOnEquals = chosenAccent.contrastContent(),
          accent = chosenAccent,
          accentSecondary = Color(0xFF334155),
          accentSoft = chosenAccent.copy(alpha = 0.16f),
          sheetBackground = Color(0xFFE9ECF2),
          sheetSurface = Color(0xFFF6F7FA),
          pillTrack = Color(0xFFD6DCE6),
          pillActive = Color(0xFFF8FAFC),
          pillTextActive = Color(0xFF0B0E14),
          pillTextInactive = Color(0xFF475569),
          divider = Color(0xFFCFD6E0),
          danger = Color(0xFFDC2626),
          keyCornerRadius = 26.dp,
          panelCornerRadius = 28.dp
        )
      }
    }

    AppThemeStyle.MATERIAL_YOU -> {
      // Dedicated Material 3 Expressive tonal palette with animated M3 icons & custom accent support
      val bg = if (isDark) Color(0xFF12131A) else Color(0xFFE5E7F0)
      val panelTop = if (isDark) Color(0xFF1F212D) else Color(0xFFF3F4F9)
      val panelBot = if (isDark) Color(0xFF191B26) else Color(0xFFEBEDF5)
      val keyNumTop = if (isDark) Color(0xFF262938) else Color(0xFFECEEF6)
      val keyNumBot = if (isDark) Color(0xFF202330) else Color(0xFFE2E5F0)
      val keyFuncTop = if (isDark) Color(0xFF34394E) else Color(0xFFD2D7E8)
      val keyFuncBot = if (isDark) Color(0xFF2C3144) else Color(0xFFC5CBE0)
      val keyOpTop = chosenAccent.copy(alpha = if (isDark) 0.34f else 0.25f)
      val keyOpBot = chosenAccent.copy(alpha = if (isDark) 0.22f else 0.16f)
      CalculatorPalette(
        isDark = isDark,
        style = style,
        usesExpressiveIcons = true,
        background = bg,
        showAmbientOrbs = false,
        orbColors = emptyList(),
        panelFillTop = panelTop,
        panelFillBottom = panelBot,
        panelBorderTop = if (isDark) Color(0xFF424760).copy(alpha = 0.55f) else Color.White.copy(alpha = 0.72f),
        panelBorderBottom = chosenAccent.copy(alpha = if (isDark) 0.24f else 0.18f),
        panelBorderWidth = 1.dp,
        numberKeyFillTop = keyNumTop,
        numberKeyFillBottom = keyNumBot,
        functionKeyFillTop = keyFuncTop,
        functionKeyFillBottom = keyFuncBot,
        operatorKeyFillTop = keyOpTop,
        operatorKeyFillBottom = keyOpBot,
        equalsKeyFillTop = chosenAccent,
        equalsKeyFillBottom = chosenAccent.copy(alpha = 0.88f),
        keyBorderTop = if (isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.65f),
        keyBorderBottom = if (isDark) Color.Black.copy(alpha = 0.26f) else Color(0xFF1E2235).copy(alpha = 0.10f),
        keyBorderWidth = 0.8.dp,
        textPrimary = if (isDark) Color(0xFFEDF0F8) else Color(0xFF151826),
        textSecondary = if (isDark) Color(0xFFB5BCD1) else Color(0xFF3E445C),
        textMuted = if (isDark) Color(0xFF838BA6) else Color(0xFF606782),
        textOperator = if (isDark) Color.White else chosenAccent,
        textFunction = if (isDark) Color(0xFFDFE4F5) else Color(0xFF1F2438),
        textOnEquals = chosenAccent.contrastContent(),
        accent = chosenAccent,
        accentSecondary = if (isDark) Color(0xFFC0C9FF) else Color(0xFF4F46E5),
        accentSoft = chosenAccent.copy(alpha = if (isDark) 0.24f else 0.16f),
        sheetBackground = if (isDark) Color(0xFF171923) else Color(0xFFECEEF6),
        sheetSurface = if (isDark) Color(0xFF222534) else Color(0xFFF6F7FB),
        pillTrack = if (isDark) Color(0xFF232636) else Color(0xFFD8DCEB),
        pillActive = chosenAccent.copy(alpha = if (isDark) 0.30f else 0.22f),
        pillTextActive = if (isDark) Color.White else Color(0xFF151826),
        pillTextInactive = if (isDark) Color(0xFFA0A8C2) else Color(0xFF4B526D),
        divider = if (isDark) Color.White.copy(alpha = 0.10f) else Color(0xFF1E2235).copy(alpha = 0.10f),
        danger = if (isDark) Color(0xFFFF8A80) else Color(0xFFC62828),
        keyCornerRadius = 30.dp,
        panelCornerRadius = 34.dp
      )
    }

    AppThemeStyle.PASTEL -> {
      if (isDark) {
        CalculatorPalette(
          isDark = true,
          style = style,
          usesExpressiveIcons = true,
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
          usesExpressiveIcons = true,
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
      // Strictly monochromatic architectural theme with animated M3 Expressive icons
      val bg = if (isDark) Color(0xFF0F1012) else Color(0xFFE6E7EA)
      val panelTop = if (isDark) Color(0xFF17181C) else Color(0xFFF3F4F6)
      val panelBot = if (isDark) Color(0xFF141518) else Color(0xFFECEDF0)
      val border = if (isDark) Color(0xFF2B2D33) else Color(0xFFC9CCD3)
      val keyNum = if (isDark) Color(0xFF1B1D22) else Color(0xFFEEEFF2)
      val keyFunc = if (isDark) Color(0xFF26282F) else Color(0xFFD5D7DD)
      val keyOp = if (isDark) Color(0xFF32353E) else Color(0xFFC7CAD2)
      val monoAccent = if (isDark) Color(0xFFF3F4F6) else Color(0xFF14161A)
      val monoSecondary = if (isDark) Color(0xFFA1A5AF) else Color(0xFF525660)
      CalculatorPalette(
        isDark = isDark,
        style = style,
        usesExpressiveIcons = true,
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
        equalsKeyFillTop = monoAccent,
        equalsKeyFillBottom = monoAccent,
        keyBorderTop = border,
        keyBorderBottom = border,
        keyBorderWidth = 0.8.dp,
        textPrimary = if (isDark) Color(0xFFF4F5F7) else Color(0xFF111317),
        textSecondary = if (isDark) Color(0xFFA6AAB4) else Color(0xFF3F434C),
        textMuted = if (isDark) Color(0xFF747882) else Color(0xFF5B606B),
        textOperator = if (isDark) Color(0xFFF4F5F7) else Color(0xFF111317),
        textFunction = if (isDark) Color(0xFFD6D8DE) else Color(0xFF1E2127),
        textOnEquals = if (isDark) Color(0xFF0F1012) else Color(0xFFF4F5F7),
        accent = monoAccent,
        accentSecondary = monoSecondary,
        accentSoft = if (isDark) Color(0xFF2D2F37) else Color(0xFFD4D7DF),
        sheetBackground = bg,
        sheetSurface = panelTop,
        pillTrack = if (isDark) Color(0xFF1E2025) else Color(0xFFD6D8DF),
        pillActive = if (isDark) Color(0xFF343740) else Color(0xFFF7F8FA),
        pillTextActive = if (isDark) Color(0xFFF4F5F7) else Color(0xFF111317),
        pillTextInactive = if (isDark) Color(0xFF9CA0AA) else Color(0xFF4D515B),
        divider = border,
        danger = if (isDark) Color(0xFFD4D6DC) else Color(0xFF2A2D34),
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
          usesExpressiveIcons = false,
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
        buildPalette(AppThemeStyle.LIQUID_GLASS, isDark, accentPreset, null)
      }
    }
  }
}

/**
 * Provides an immutable CalculatorPalette that changes strictly once per theme change
 * (never emitting 30+ frame-by-frame CompositionLocal invalidations across the tree).
 */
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
  val dynamicScheme = remember(themeStyle, isDark) {
    if (themeStyle == AppThemeStyle.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
      null
    }
  }

  val palette = remember(themeStyle, isDark, accentPreset, dynamicScheme) {
    buildPalette(themeStyle, isDark, accentPreset, dynamicScheme)
  }

  val colorScheme = remember(palette, dynamicScheme, isDark) {
    dynamicScheme ?: if (isDark) {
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
  }

  CompositionLocalProvider(LocalCalcPalette provides palette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content
    )
  }
}
