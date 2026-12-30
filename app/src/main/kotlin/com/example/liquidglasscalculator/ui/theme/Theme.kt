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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.liquidglasscalculator.data.AccentPreset
import com.example.liquidglasscalculator.data.AppThemeStyle
import com.example.liquidglasscalculator.data.ThemeMode
import kotlin.math.max
import kotlin.math.min

@Immutable
data class CalculatorPalette(
  val isDark: Boolean,
  val style: AppThemeStyle,
  val usesExpressiveIcons: Boolean,
  val sheenAlpha: Float,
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
  val acKeyFillTop: Color,
  val acKeyFillBottom: Color,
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
  val textOnAc: Color,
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

fun Color.contrastContent(): Color {
  val opaque = if (alpha < 1f) compositeOver(Color(0xFF10162B)) else this
  val darkInk = Color(0xFF0A1220)
  return if (contrastRatio(darkInk, opaque) >= contrastRatio(Color.White, opaque)) darkInk else Color.White
}

internal fun contrastRatio(foreground: Color, background: Color): Float {
  val bgOpaque = if (background.alpha < 1f) background.compositeOver(Color(0xFF808080)) else background
  val fgOpaque = if (foreground.alpha < 1f) foreground.compositeOver(bgOpaque) else foreground
  val l1 = fgOpaque.luminance()
  val l2 = bgOpaque.luminance()
  return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
}

private fun ensureInkContrast(
  candidate: Color,
  surface: Color,
  darkMode: Boolean,
  minRatio: Float = 4.5f
): Color {
  val resolvedSurface = if (surface.alpha < 1f) surface.compositeOver(Color(0xFFD0D5DF)) else surface
  if (contrastRatio(candidate, resolvedSurface) >= minRatio) return candidate
  val target = if (darkMode) Color(0xFFF3F5FA) else Color(0xFF0B1220)
  for (step in 1..12) {
    val blended = lerp(candidate, target, step / 12f)
    if (contrastRatio(blended, resolvedSurface) >= minRatio) return blended
  }
  return target
}

internal fun buildPalette(
  style: AppThemeStyle,
  isDark: Boolean,
  accentPreset: AccentPreset,
  dynamicScheme: ColorScheme?
): CalculatorPalette {
  val chosenAccent = if (isDark) accentPreset.darkColor else accentPreset.lightColor

  return when (style) {
    AppThemeStyle.LIQUID_GLASS -> {
      if (isDark) {
        val bg = Color(0xFF070B19)
        val panelBot = Color.White.copy(alpha = 0.07f).compositeOver(bg)
        val opBot = chosenAccent.copy(alpha = 0.14f).compositeOver(bg)
        val eqBot = chosenAccent.copy(alpha = 0.86f)
        val eqResolved = eqBot.compositeOver(bg)
        CalculatorPalette(
          isDark = true,
          style = style,
          usesExpressiveIcons = false,
          sheenAlpha = 0.10f,
          background = bg,
          showAmbientOrbs = true,
          orbColors = listOf(chosenAccent, Color(0xFF7C4DFF), Color(0xFFFF4081)),
          panelFillTop = Color.White.copy(alpha = 0.14f),
          panelFillBottom = Color.White.copy(alpha = 0.06f),
          panelBorderTop = Color.White.copy(alpha = 0.42f),
          panelBorderBottom = chosenAccent.copy(alpha = 0.26f),
          panelBorderWidth = 1.2.dp,
          numberKeyFillTop = Color.White.copy(alpha = 0.15f),
          numberKeyFillBottom = Color.White.copy(alpha = 0.07f),
          functionKeyFillTop = chosenAccent.copy(alpha = 0.22f),
          functionKeyFillBottom = Color.White.copy(alpha = 0.09f),
          acKeyFillTop = chosenAccent.copy(alpha = 0.22f),
          acKeyFillBottom = Color.White.copy(alpha = 0.09f),
          operatorKeyFillTop = chosenAccent.copy(alpha = 0.30f),
          operatorKeyFillBottom = chosenAccent.copy(alpha = 0.14f),
          equalsKeyFillTop = chosenAccent.copy(alpha = 0.96f),
          equalsKeyFillBottom = eqBot,
          keyBorderTop = Color.White.copy(alpha = 0.42f),
          keyBorderBottom = Color.White.copy(alpha = 0.12f),
          keyBorderWidth = 1.dp,
          textPrimary = Color(0xFFF8FAFF),
          textSecondary = Color.White.copy(alpha = 0.80f),
          textMuted = Color.White.copy(alpha = 0.64f),
          textOperator = ensureInkContrast(chosenAccent, opBot, darkMode = true, minRatio = 4.8f),
          textFunction = Color(0xFFE6F3FF),
          textOnAc = Color(0xFFE6F3FF),
          textOnEquals = eqResolved.contrastContent(),
          accent = ensureInkContrast(chosenAccent, panelBot, darkMode = true, minRatio = 4.5f),
          accentSecondary = Color(0xFFB388FF),
          accentSoft = chosenAccent.copy(alpha = 0.20f),
          sheetBackground = Color(0xFF10162B),
          sheetSurface = Color(0xFF1A223D),
          pillTrack = Color.White.copy(alpha = 0.11f),
          pillActive = chosenAccent.copy(alpha = 0.28f),
          pillTextActive = Color.White,
          pillTextInactive = Color.White.copy(alpha = 0.72f),
          divider = Color.White.copy(alpha = 0.14f),
          danger = Color(0xFFFF758A),
          keyCornerRadius = 24.dp,
          panelCornerRadius = 32.dp
        )
      } else {
        // Calm anti-glare frosted sky-slate daylight glass (zero harsh whitewash)
        val bg = Color(0xFFC6D2E2)
        val panelTop = Color(0xFFDCE5F1).copy(alpha = 0.90f)
        val panelBot = Color(0xFFD0DCEB).copy(alpha = 0.84f)
        val panelResolved = panelBot.compositeOver(bg)
        val opTop = lerp(Color(0xFFD2DFED), chosenAccent, 0.26f)
        val opBot = lerp(Color(0xFFC5D4E6), chosenAccent, 0.19f)
        val eqBot = lerp(chosenAccent, Color(0xFF0A1220), 0.12f)
        CalculatorPalette(
          isDark = false,
          style = style,
          usesExpressiveIcons = false,
          sheenAlpha = 0.06f,
          background = bg,
          showAmbientOrbs = true,
          orbColors = listOf(chosenAccent.copy(alpha = 0.44f), Color(0xFF5390D9), Color(0xFFC86D95)),
          panelFillTop = panelTop,
          panelFillBottom = panelBot,
          panelBorderTop = Color(0xFFF1F5FC).copy(alpha = 0.74f),
          panelBorderBottom = Color(0xFF1E293B).copy(alpha = 0.20f),
          panelBorderWidth = 1.1.dp,
          numberKeyFillTop = Color(0xFFE3EAF4).copy(alpha = 0.94f),
          numberKeyFillBottom = Color(0xFFD6E0EE).copy(alpha = 0.88f),
          functionKeyFillTop = Color(0xFFBAC8DA).copy(alpha = 0.95f),
          functionKeyFillBottom = Color(0xFFAEBED3).copy(alpha = 0.92f),
          acKeyFillTop = Color(0xFFBAC8DA).copy(alpha = 0.95f),
          acKeyFillBottom = Color(0xFFAEBED3).copy(alpha = 0.92f),
          operatorKeyFillTop = opTop,
          operatorKeyFillBottom = opBot,
          equalsKeyFillTop = chosenAccent,
          equalsKeyFillBottom = eqBot,
          keyBorderTop = Color(0xFFF1F5FC).copy(alpha = 0.68f),
          keyBorderBottom = Color(0xFF0F172A).copy(alpha = 0.16f),
          keyBorderWidth = 0.9.dp,
          textPrimary = Color(0xFF0C1422),
          textSecondary = Color(0xFF233146),
          textMuted = Color(0xFF425166),
          textOperator = ensureInkContrast(chosenAccent, opBot, darkMode = false, minRatio = 4.8f),
          textFunction = Color(0xFF141D2E),
          textOnAc = Color(0xFF141D2E),
          textOnEquals = eqBot.contrastContent(),
          accent = ensureInkContrast(chosenAccent, panelResolved, darkMode = false, minRatio = 4.6f),
          accentSecondary = Color(0xFF5138C9),
          accentSoft = lerp(Color(0xFFD5E0EE), chosenAccent, 0.22f),
          sheetBackground = Color(0xFFD4DFEC),
          sheetSurface = Color(0xFFE2EAF4),
          pillTrack = Color(0xFFB5C3D6),
          pillActive = Color(0xFFE8EFF8),
          pillTextActive = Color(0xFF0C1422),
          pillTextInactive = Color(0xFF313F54),
          divider = Color(0xFF0F172A).copy(alpha = 0.16f),
          danger = Color(0xFFB91C1C),
          keyCornerRadius = 24.dp,
          panelCornerRadius = 32.dp
        )
      }
    }

    AppThemeStyle.AMOLED_BLACK -> {
      if (isDark) {
        val opBot = chosenAccent.copy(alpha = 0.17f).compositeOver(Color(0xFF000000))
        CalculatorPalette(
          isDark = true,
          style = style,
          usesExpressiveIcons = false,
          sheenAlpha = 0.03f,
          background = Color(0xFF000000),
          showAmbientOrbs = false,
          orbColors = emptyList(),
          panelFillTop = Color(0xFF0C0D10),
          panelFillBottom = Color(0xFF060709),
          panelBorderTop = Color(0xFF2C2F38),
          panelBorderBottom = Color(0xFF1C1E24),
          panelBorderWidth = 1.dp,
          numberKeyFillTop = Color(0xFF15171C),
          numberKeyFillBottom = Color(0xFF0F1014),
          functionKeyFillTop = Color(0xFF23262E),
          functionKeyFillBottom = Color(0xFF1B1D24),
          acKeyFillTop = Color(0xFF23262E),
          acKeyFillBottom = Color(0xFF1B1D24),
          operatorKeyFillTop = chosenAccent.copy(alpha = 0.24f),
          operatorKeyFillBottom = chosenAccent.copy(alpha = 0.17f),
          equalsKeyFillTop = chosenAccent,
          equalsKeyFillBottom = chosenAccent,
          keyBorderTop = Color(0xFF2D3038),
          keyBorderBottom = Color(0xFF181A20),
          keyBorderWidth = 0.9.dp,
          textPrimary = Color.White,
          textSecondary = Color(0xFFC4C8D0),
          textMuted = Color(0xFF9095A0),
          textOperator = ensureInkContrast(chosenAccent, opBot, darkMode = true, minRatio = 5.0f),
          textFunction = Color(0xFFE6E9F0),
          textOnAc = Color(0xFFE6E9F0),
          textOnEquals = chosenAccent.contrastContent(),
          accent = ensureInkContrast(chosenAccent, Color(0xFF08090C), darkMode = true, minRatio = 4.6f),
          accentSecondary = Color(0xFFFFFFFF),
          accentSoft = chosenAccent.copy(alpha = 0.20f),
          sheetBackground = Color(0xFF08090B),
          sheetSurface = Color(0xFF15171C),
          pillTrack = Color(0xFF17191F),
          pillActive = Color(0xFF2C303A),
          pillTextActive = Color.White,
          pillTextInactive = Color(0xFF9CA1AD),
          divider = Color(0xFF272A33),
          danger = Color(0xFFFF6464),
          keyCornerRadius = 26.dp,
          panelCornerRadius = 28.dp
        )
      } else {
        // High-contrast crisp graphite daylight mode (muted anti-glare surfaces)
        val panelBot = Color(0xFFD5DAE5)
        val opTop = lerp(Color(0xFFD4DAE5), chosenAccent, 0.24f)
        val opBot = lerp(Color(0xFFC8D0DE), chosenAccent, 0.18f)
        val eqBot = lerp(chosenAccent, Color(0xFF0B1220), 0.10f)
        CalculatorPalette(
          isDark = false,
          style = style,
          usesExpressiveIcons = false,
          sheenAlpha = 0f,
          background = Color(0xFFCBD1DC),
          showAmbientOrbs = false,
          orbColors = emptyList(),
          panelFillTop = Color(0xFFDFE3EC),
          panelFillBottom = panelBot,
          panelBorderTop = Color(0xFFB3BCCB),
          panelBorderBottom = Color(0xFFA4AEC0),
          panelBorderWidth = 1.dp,
          numberKeyFillTop = Color(0xFFE5E8F0),
          numberKeyFillBottom = Color(0xFFD9DEE8),
          functionKeyFillTop = Color(0xFFBAC2D1),
          functionKeyFillBottom = Color(0xFFAEB7C8),
          acKeyFillTop = Color(0xFFBAC2D1),
          acKeyFillBottom = Color(0xFFAEB7C8),
          operatorKeyFillTop = opTop,
          operatorKeyFillBottom = opBot,
          equalsKeyFillTop = chosenAccent,
          equalsKeyFillBottom = eqBot,
          keyBorderTop = Color(0xFFB7C0CF),
          keyBorderBottom = Color(0xFFA5AFC2),
          keyBorderWidth = 0.9.dp,
          textPrimary = Color(0xFF0A0E16),
          textSecondary = Color(0xFF263143),
          textMuted = Color(0xFF455166),
          textOperator = ensureInkContrast(chosenAccent, opBot, darkMode = false, minRatio = 4.8f),
          textFunction = Color(0xFF141B29),
          textOnAc = Color(0xFF141B29),
          textOnEquals = eqBot.contrastContent(),
          accent = ensureInkContrast(chosenAccent, panelBot, darkMode = false, minRatio = 4.6f),
          accentSecondary = Color(0xFF334155),
          accentSoft = lerp(Color(0xFFD5DBE6), chosenAccent, 0.20f),
          sheetBackground = Color(0xFFD3D9E3),
          sheetSurface = Color(0xFFE2E6EF),
          pillTrack = Color(0xFFB7C0D0),
          pillActive = Color(0xFFE9ECF3),
          pillTextActive = Color(0xFF0A0E16),
          pillTextInactive = Color(0xFF354054),
          divider = Color(0xFFAAB4C6),
          danger = Color(0xFFB91C1C),
          keyCornerRadius = 26.dp,
          panelCornerRadius = 28.dp
        )
      }
    }

    AppThemeStyle.MATERIAL_YOU -> {
      if (isDark) {
        // Pure flat Material 3 tonal dark surfaces — zero shadows, zero muddy bevel borders
        val bg = lerp(Color(0xFF131418), chosenAccent, 0.04f)
        val panelFill = lerp(Color(0xFF1D1F26), chosenAccent, 0.07f)
        val numFill = lerp(Color(0xFF282A33), chosenAccent, 0.06f)
        val funcFill = lerp(Color(0xFF393D4B), chosenAccent, 0.14f)
        val acFill = lerp(Color(0xFF452E2B), chosenAccent, 0.28f)
        val opFill = lerp(Color(0xFF2C303D), chosenAccent, 0.34f)
        val eqFill = chosenAccent
        CalculatorPalette(
          isDark = true,
          style = style,
          usesExpressiveIcons = true,
          sheenAlpha = 0f,
          background = bg,
          showAmbientOrbs = false,
          orbColors = emptyList(),
          panelFillTop = panelFill,
          panelFillBottom = panelFill,
          panelBorderTop = Color.Transparent,
          panelBorderBottom = Color.Transparent,
          panelBorderWidth = 0.dp,
          numberKeyFillTop = numFill,
          numberKeyFillBottom = numFill,
          functionKeyFillTop = funcFill,
          functionKeyFillBottom = funcFill,
          acKeyFillTop = acFill,
          acKeyFillBottom = acFill,
          operatorKeyFillTop = opFill,
          operatorKeyFillBottom = opFill,
          equalsKeyFillTop = eqFill,
          equalsKeyFillBottom = eqFill,
          keyBorderTop = Color.Transparent,
          keyBorderBottom = Color.Transparent,
          keyBorderWidth = 0.dp,
          textPrimary = Color(0xFFF3F4FA),
          textSecondary = Color(0xFFC2C6D6),
          textMuted = Color(0xFF969CB2),
          textOperator = ensureInkContrast(lerp(chosenAccent, Color.White, 0.42f), opFill, darkMode = true, minRatio = 5.2f),
          textFunction = Color(0xFFEBEEF8),
          textOnAc = acFill.contrastContent(),
          textOnEquals = eqFill.contrastContent(),
          accent = ensureInkContrast(chosenAccent, panelFill, darkMode = true, minRatio = 4.6f),
          accentSecondary = Color(0xFFC0C9FF),
          accentSoft = lerp(panelFill, chosenAccent, 0.24f),
          sheetBackground = lerp(Color(0xFF191B22), chosenAccent, 0.05f),
          sheetSurface = lerp(Color(0xFF232630), chosenAccent, 0.07f),
          pillTrack = lerp(Color(0xFF232630), chosenAccent, 0.06f),
          pillActive = opFill,
          pillTextActive = Color(0xFFF6F7FC),
          pillTextInactive = Color(0xFFA9B0C6),
          divider = Color.White.copy(alpha = 0.10f),
          danger = Color(0xFFFF8A80),
          keyCornerRadius = 36.dp,
          panelCornerRadius = 28.dp
        )
      } else {
        // Pure flat Material 3 tonal light surfaces — zero shadows, calm anti-glare daylight balance
        val bg = lerp(Color(0xFFD5DAE6), chosenAccent, 0.04f)
        val panelFill = lerp(Color(0xFFE0E4EE), chosenAccent, 0.05f)
        val numFill = lerp(Color(0xFFE7EAF2), chosenAccent, 0.03f)
        val funcFill = lerp(Color(0xFFC4CAE0), chosenAccent, 0.12f)
        val acFill = lerp(Color(0xFFD9C0CC), chosenAccent, 0.26f)
        val opFill = lerp(Color(0xFFD3DAEC), chosenAccent, 0.28f)
        val eqFill = chosenAccent
        CalculatorPalette(
          isDark = false,
          style = style,
          usesExpressiveIcons = true,
          sheenAlpha = 0f,
          background = bg,
          showAmbientOrbs = false,
          orbColors = emptyList(),
          panelFillTop = panelFill,
          panelFillBottom = panelFill,
          panelBorderTop = Color.Transparent,
          panelBorderBottom = Color.Transparent,
          panelBorderWidth = 0.dp,
          numberKeyFillTop = numFill,
          numberKeyFillBottom = numFill,
          functionKeyFillTop = funcFill,
          functionKeyFillBottom = funcFill,
          acKeyFillTop = acFill,
          acKeyFillBottom = acFill,
          operatorKeyFillTop = opFill,
          operatorKeyFillBottom = opFill,
          equalsKeyFillTop = eqFill,
          equalsKeyFillBottom = eqFill,
          keyBorderTop = Color.Transparent,
          keyBorderBottom = Color.Transparent,
          keyBorderWidth = 0.dp,
          textPrimary = Color(0xFF101420),
          textSecondary = Color(0xFF2D344A),
          textMuted = Color(0xFF49526B),
          textOperator = ensureInkContrast(chosenAccent, opFill, darkMode = false, minRatio = 5.0f),
          textFunction = Color(0xFF161C2E),
          textOnAc = acFill.contrastContent(),
          textOnEquals = eqFill.contrastContent(),
          accent = ensureInkContrast(chosenAccent, panelFill, darkMode = false, minRatio = 4.6f),
          accentSecondary = Color(0xFF4338CA),
          accentSoft = lerp(panelFill, chosenAccent, 0.20f),
          sheetBackground = lerp(Color(0xFFD9DEE9), chosenAccent, 0.04f),
          sheetSurface = numFill,
          pillTrack = funcFill,
          pillActive = lerp(numFill, chosenAccent, 0.18f),
          pillTextActive = Color(0xFF101420),
          pillTextInactive = Color(0xFF343C54),
          divider = Color(0xFF1E2235).copy(alpha = 0.12f),
          danger = Color(0xFFB91C1C),
          keyCornerRadius = 36.dp,
          panelCornerRadius = 28.dp
        )
      }
    }

    AppThemeStyle.PASTEL -> {
      if (isDark) {
        CalculatorPalette(
          isDark = true,
          style = style,
          usesExpressiveIcons = true,
          sheenAlpha = 0.08f,
          background = Color(0xFF191423),
          showAmbientOrbs = true,
          orbColors = listOf(Color(0xFFB39DDB), Color(0xFFF48FB1), Color(0xFF80CBC4)),
          panelFillTop = Color(0xFF2C233D).copy(alpha = 0.82f),
          panelFillBottom = Color(0xFF231C31).copy(alpha = 0.72f),
          panelBorderTop = Color(0xFFE1BEE7).copy(alpha = 0.34f),
          panelBorderBottom = Color(0xFFF8BBD0).copy(alpha = 0.18f),
          panelBorderWidth = 1.dp,
          numberKeyFillTop = Color(0xFF332947).copy(alpha = 0.88f),
          numberKeyFillBottom = Color(0xFF292139).copy(alpha = 0.86f),
          functionKeyFillTop = Color(0xFF4A385C).copy(alpha = 0.86f),
          functionKeyFillBottom = Color(0xFF3B2D4A).copy(alpha = 0.84f),
          acKeyFillTop = Color(0xFF4A385C).copy(alpha = 0.86f),
          acKeyFillBottom = Color(0xFF3B2D4A).copy(alpha = 0.84f),
          operatorKeyFillTop = Color(0xFFF48FB1).copy(alpha = 0.34f),
          operatorKeyFillBottom = Color(0xFFCE93D8).copy(alpha = 0.25f),
          equalsKeyFillTop = Color(0xFF80CBC4),
          equalsKeyFillBottom = Color(0xFF4DB6AC),
          keyBorderTop = Color.White.copy(alpha = 0.18f),
          keyBorderBottom = Color.White.copy(alpha = 0.06f),
          keyBorderWidth = 0.8.dp,
          textPrimary = Color(0xFFFFF8FC),
          textSecondary = Color(0xFFE0D2EE),
          textMuted = Color(0xFFB5A4CB),
          textOperator = Color(0xFFFFCEE8),
          textFunction = Color(0xFFEAD1F2),
          textOnAc = Color(0xFFEAD1F2),
          textOnEquals = Color(0xFF0A2422),
          accent = Color(0xFF80CBC4),
          accentSecondary = Color(0xFFF48FB1),
          accentSoft = Color(0xFFF48FB1).copy(alpha = 0.24f),
          sheetBackground = Color(0xFF211B2E),
          sheetSurface = Color(0xFF2E2540),
          pillTrack = Color(0xFF2A213A),
          pillActive = Color(0xFFF48FB1).copy(alpha = 0.30f),
          pillTextActive = Color.White,
          pillTextInactive = Color(0xFFC4B3D6),
          divider = Color.White.copy(alpha = 0.12f),
          danger = Color(0xFFFF8A80),
          keyCornerRadius = 28.dp,
          panelCornerRadius = 32.dp
        )
      } else {
        // Warm dusty rose, lavender & mint without blinding white display glare
        val bg = Color(0xFFDCC2D1)
        val panelTop = Color(0xFFE8D3E0).copy(alpha = 0.92f)
        val panelBot = Color(0xFFDDC3D4).copy(alpha = 0.88f)
        CalculatorPalette(
          isDark = false,
          style = style,
          usesExpressiveIcons = true,
          sheenAlpha = 0.05f,
          background = bg,
          showAmbientOrbs = true,
          orbColors = listOf(Color(0xFFE05297), Color(0xFF1DB382), Color(0xFF8465E3)),
          panelFillTop = panelTop,
          panelFillBottom = panelBot,
          panelBorderTop = Color(0xFFF5E9F0).copy(alpha = 0.68f),
          panelBorderBottom = Color(0xFF9D174D).copy(alpha = 0.20f),
          panelBorderWidth = 1.1.dp,
          numberKeyFillTop = Color(0xFFECD9E5).copy(alpha = 0.95f),
          numberKeyFillBottom = Color(0xFFE2CAD9).copy(alpha = 0.90f),
          functionKeyFillTop = Color(0xFFCAB5F2),
          functionKeyFillBottom = Color(0xFFBCA3EC),
          acKeyFillTop = Color(0xFFCAB5F2),
          acKeyFillBottom = Color(0xFFBCA3EC),
          operatorKeyFillTop = Color(0xFFECB2CF),
          operatorKeyFillBottom = Color(0xFFE29EC1),
          equalsKeyFillTop = Color(0xFF27C28A),
          equalsKeyFillBottom = Color(0xFF10A26E),
          keyBorderTop = Color(0xFFF5E9F0).copy(alpha = 0.65f),
          keyBorderBottom = Color(0xFF831843).copy(alpha = 0.16f),
          keyBorderWidth = 0.9.dp,
          textPrimary = Color(0xFF1F0E26),
          textSecondary = Color(0xFF422552),
          textMuted = Color(0xFF5D3B6F),
          textOperator = Color(0xFF6B0F38),
          textFunction = Color(0xFF34126B),
          textOnAc = Color(0xFF34126B),
          textOnEquals = Color(0xFF03291F),
          accent = Color(0xFF04533B),
          accentSecondary = Color(0xFF831843),
          accentSoft = Color(0xFFECAAC9).copy(alpha = 0.68f),
          sheetBackground = Color(0xFFE0C8D7),
          sheetSurface = Color(0xFFEBD9E4),
          pillTrack = Color(0xFFCBB2DC),
          pillActive = Color(0xFFEEE0EA),
          pillTextActive = Color(0xFF2E084C),
          pillTextInactive = Color(0xFF4D2B63),
          divider = Color(0xFF4C1D95).copy(alpha = 0.16f),
          danger = Color(0xFF9F1239),
          keyCornerRadius = 28.dp,
          panelCornerRadius = 32.dp
        )
      }
    }

    AppThemeStyle.MINIMAL -> {
      // Strictly monochromatic architectural theme with animated M3 Expressive icons
      val bg = if (isDark) Color(0xFF0C0D10) else Color(0xFFCACED6)
      val panelTop = if (isDark) Color(0xFF17191E) else Color(0xFFDDE0E7)
      val panelBot = if (isDark) Color(0xFF131519) else Color(0xFFD4D8E0)
      val border = if (isDark) Color(0xFF2E313A) else Color(0xFFAAB0BC)
      val keyNumTop = if (isDark) Color(0xFF1D1F26) else Color(0xFFE3E5EB)
      val keyNumBot = if (isDark) Color(0xFF181A20) else Color(0xFFD8DBE3)
      val keyFuncTop = if (isDark) Color(0xFF2A2D36) else Color(0xFFB9BEC9)
      val keyFuncBot = if (isDark) Color(0xFF24272F) else Color(0xFFAEB4C1)
      val keyOpTop = if (isDark) Color(0xFF383C47) else Color(0xFFA4AAB7)
      val keyOpBot = if (isDark) Color(0xFF30343E) else Color(0xFF979EAE)
      val monoAccent = if (isDark) Color(0xFFECEEF2) else Color(0xFF121419)
      val monoSecondary = if (isDark) Color(0xFFA6AAB6) else Color(0xFF3D424D)
      CalculatorPalette(
        isDark = isDark,
        style = style,
        usesExpressiveIcons = true,
        sheenAlpha = 0f,
        background = bg,
        showAmbientOrbs = false,
        orbColors = emptyList(),
        panelFillTop = panelTop,
        panelFillBottom = panelBot,
        panelBorderTop = border,
        panelBorderBottom = border,
        panelBorderWidth = 1.dp,
        numberKeyFillTop = keyNumTop,
        numberKeyFillBottom = keyNumBot,
        functionKeyFillTop = keyFuncTop,
        functionKeyFillBottom = keyFuncBot,
        acKeyFillTop = keyFuncTop,
        acKeyFillBottom = keyFuncBot,
        operatorKeyFillTop = keyOpTop,
        operatorKeyFillBottom = keyOpBot,
        equalsKeyFillTop = monoAccent,
        equalsKeyFillBottom = if (isDark) Color(0xFFDDE0E6) else Color(0xFF0B0C10),
        keyBorderTop = border,
        keyBorderBottom = border,
        keyBorderWidth = 0.8.dp,
        textPrimary = if (isDark) Color(0xFFF4F5F7) else Color(0xFF0E1014),
        textSecondary = if (isDark) Color(0xFFB9BDC7) else Color(0xFF2E323C),
        textMuted = if (isDark) Color(0xFF9499A6) else Color(0xFF4B505D),
        textOperator = if (isDark) Color(0xFFF4F5F7) else Color(0xFF0E1014),
        textFunction = if (isDark) Color(0xFFDFE2E8) else Color(0xFF171A20),
        textOnAc = if (isDark) Color(0xFFDFE2E8) else Color(0xFF171A20),
        textOnEquals = if (isDark) Color(0xFF0D0E12) else Color(0xFFF3F4F6),
        accent = monoAccent,
        accentSecondary = monoSecondary,
        accentSoft = if (isDark) Color(0xFF2E313B) else Color(0xFFB8BDC9),
        sheetBackground = if (isDark) Color(0xFF101115) else Color(0xFFD1D5DD),
        sheetSurface = panelTop,
        pillTrack = if (isDark) Color(0xFF1F2229) else Color(0xFFB6BBC7),
        pillActive = if (isDark) Color(0xFF383C47) else Color(0xFFE6E8EE),
        pillTextActive = if (isDark) Color(0xFFF4F5F7) else Color(0xFF0E1014),
        pillTextInactive = if (isDark) Color(0xFFA2A7B3) else Color(0xFF3C414D),
        divider = border,
        danger = if (isDark) Color(0xFFE0E2E8) else Color(0xFF23262D),
        keyCornerRadius = 18.dp,
        panelCornerRadius = 22.dp
      )
    }

    AppThemeStyle.DYNAMIC -> {
      if (dynamicScheme != null) {
        val primary = dynamicScheme.primary
        val secondary = dynamicScheme.secondary
        val tertiary = dynamicScheme.tertiary
        if (isDark) {
          val bg = dynamicScheme.surfaceContainerLowest
          val panelTop = dynamicScheme.surfaceContainerHigh.copy(alpha = 0.84f)
          val panelBot = dynamicScheme.surfaceContainer.copy(alpha = 0.74f)
          val panelResolved = panelBot.compositeOver(bg)
          val opBot = dynamicScheme.primaryContainer.copy(alpha = 0.90f)
          val funcBot = dynamicScheme.secondaryContainer.copy(alpha = 0.90f)
          val acFill = dynamicScheme.tertiaryContainer
          CalculatorPalette(
            isDark = true,
            style = style,
            usesExpressiveIcons = false,
            sheenAlpha = 0.06f,
            background = bg,
            showAmbientOrbs = true,
            orbColors = listOf(primary.copy(alpha = 0.68f), tertiary.copy(alpha = 0.58f), secondary.copy(alpha = 0.50f)),
            panelFillTop = panelTop,
            panelFillBottom = panelBot,
            panelBorderTop = primary.copy(alpha = 0.30f),
            panelBorderBottom = secondary.copy(alpha = 0.16f),
            panelBorderWidth = 0.8.dp,
            numberKeyFillTop = dynamicScheme.surfaceContainerHigh.copy(alpha = 0.94f),
            numberKeyFillBottom = dynamicScheme.surfaceContainer.copy(alpha = 0.88f),
            functionKeyFillTop = dynamicScheme.secondaryContainer,
            functionKeyFillBottom = funcBot,
            acKeyFillTop = acFill,
            acKeyFillBottom = acFill,
            operatorKeyFillTop = dynamicScheme.primaryContainer,
            operatorKeyFillBottom = opBot,
            equalsKeyFillTop = primary,
            equalsKeyFillBottom = lerp(primary, Color.Black, 0.08f),
            keyBorderTop = Color.Transparent,
            keyBorderBottom = Color.Transparent,
            keyBorderWidth = 0.dp,
            textPrimary = dynamicScheme.onSurface,
            textSecondary = ensureInkContrast(dynamicScheme.onSurfaceVariant, panelResolved, darkMode = true, minRatio = 5.5f),
            textMuted = ensureInkContrast(dynamicScheme.onSurfaceVariant, panelResolved, darkMode = true, minRatio = 4.5f),
            textOperator = ensureInkContrast(dynamicScheme.onPrimaryContainer, opBot, darkMode = true, minRatio = 4.8f),
            textFunction = ensureInkContrast(dynamicScheme.onSecondaryContainer, funcBot, darkMode = true, minRatio = 4.8f),
            textOnAc = ensureInkContrast(dynamicScheme.onTertiaryContainer, acFill, darkMode = true, minRatio = 4.8f),
            textOnEquals = ensureInkContrast(dynamicScheme.onPrimary, lerp(primary, Color.Black, 0.08f), darkMode = primary.luminance() < 0.25f, minRatio = 4.6f),
            accent = ensureInkContrast(primary, panelResolved, darkMode = true, minRatio = 4.6f),
            accentSecondary = ensureInkContrast(tertiary, panelResolved, darkMode = true, minRatio = 4.6f),
            accentSoft = dynamicScheme.primaryContainer.copy(alpha = 0.62f),
            sheetBackground = dynamicScheme.surfaceContainerLow,
            sheetSurface = dynamicScheme.surfaceContainerHigh,
            pillTrack = dynamicScheme.surfaceContainerHighest.copy(alpha = 0.82f),
            pillActive = dynamicScheme.primaryContainer,
            pillTextActive = dynamicScheme.onPrimaryContainer,
            pillTextInactive = dynamicScheme.onSurfaceVariant,
            divider = dynamicScheme.outlineVariant.copy(alpha = 0.48f),
            danger = dynamicScheme.error,
            keyCornerRadius = 32.dp,
            panelCornerRadius = 30.dp
          )
        } else {
          // Ground light dynamic wallpaper scheme into calm, tinted, zero-glare frosted surfaces
          val bg = lerp(dynamicScheme.surfaceDim, dynamicScheme.outlineVariant, 0.34f)
          val panelTop = lerp(dynamicScheme.surfaceContainer, dynamicScheme.surfaceDim, 0.44f).copy(alpha = 0.92f)
          val panelBot = lerp(dynamicScheme.surfaceContainerHigh, dynamicScheme.outlineVariant, 0.25f).copy(alpha = 0.88f)
          val panelResolved = panelBot.compositeOver(bg)
          val numTop = lerp(dynamicScheme.surfaceContainerLow, dynamicScheme.surfaceDim, 0.32f).copy(alpha = 0.95f)
          val numBot = lerp(dynamicScheme.surfaceContainerHigh, dynamicScheme.surfaceDim, 0.40f).copy(alpha = 0.90f)
          val funcTop = lerp(dynamicScheme.secondaryContainer, dynamicScheme.surfaceDim, 0.24f)
          val funcBot = lerp(dynamicScheme.secondaryContainer, dynamicScheme.outlineVariant, 0.24f)
          val acFill = lerp(dynamicScheme.tertiaryContainer, dynamicScheme.surfaceDim, 0.20f)
          val opTop = lerp(dynamicScheme.primaryContainer, dynamicScheme.surfaceDim, 0.16f)
          val opBot = lerp(dynamicScheme.primaryContainer, dynamicScheme.outlineVariant, 0.22f)
          val eqTop = if (primary.luminance() > 0.38f) lerp(primary, Color(0xFF0A1220), 0.24f) else primary
          val eqBot = lerp(eqTop, Color(0xFF0A1220), 0.10f)
          CalculatorPalette(
            isDark = false,
            style = style,
            usesExpressiveIcons = false,
            sheenAlpha = 0.04f,
            background = bg,
            showAmbientOrbs = true,
            orbColors = listOf(primary.copy(alpha = 0.48f), tertiary.copy(alpha = 0.45f), secondary.copy(alpha = 0.40f)),
            panelFillTop = panelTop,
            panelFillBottom = panelBot,
            panelBorderTop = Color.White.copy(alpha = 0.50f),
            panelBorderBottom = primary.copy(alpha = 0.18f),
            panelBorderWidth = 0.8.dp,
            numberKeyFillTop = numTop,
            numberKeyFillBottom = numBot,
            functionKeyFillTop = funcTop,
            functionKeyFillBottom = funcBot,
            acKeyFillTop = acFill,
            acKeyFillBottom = acFill,
            operatorKeyFillTop = opTop,
            operatorKeyFillBottom = opBot,
            equalsKeyFillTop = eqTop,
            equalsKeyFillBottom = eqBot,
            keyBorderTop = Color.Transparent,
            keyBorderBottom = Color.Transparent,
            keyBorderWidth = 0.dp,
            textPrimary = ensureInkContrast(dynamicScheme.onSurface, panelResolved, darkMode = false, minRatio = 7.0f),
            textSecondary = ensureInkContrast(dynamicScheme.onSurfaceVariant, panelResolved, darkMode = false, minRatio = 5.5f),
            textMuted = ensureInkContrast(dynamicScheme.onSurfaceVariant, panelResolved, darkMode = false, minRatio = 4.5f),
            textOperator = ensureInkContrast(dynamicScheme.onPrimaryContainer, opBot, darkMode = false, minRatio = 4.8f),
            textFunction = ensureInkContrast(dynamicScheme.onSecondaryContainer, funcBot, darkMode = false, minRatio = 4.8f),
            textOnAc = ensureInkContrast(dynamicScheme.onTertiaryContainer, acFill, darkMode = false, minRatio = 4.8f),
            textOnEquals = eqBot.contrastContent(),
            accent = ensureInkContrast(primary, panelResolved, darkMode = false, minRatio = 4.6f),
            accentSecondary = ensureInkContrast(tertiary, panelResolved, darkMode = false, minRatio = 4.6f),
            accentSoft = lerp(panelResolved, dynamicScheme.primaryContainer, 0.55f),
            sheetBackground = lerp(dynamicScheme.surfaceContainer, dynamicScheme.surfaceDim, 0.36f),
            sheetSurface = lerp(dynamicScheme.surfaceContainerLow, dynamicScheme.surfaceDim, 0.24f),
            pillTrack = lerp(dynamicScheme.surfaceContainerHighest, dynamicScheme.outlineVariant, 0.34f),
            pillActive = lerp(dynamicScheme.surfaceContainerLow, dynamicScheme.primaryContainer, 0.32f),
            pillTextActive = ensureInkContrast(dynamicScheme.onSurface, dynamicScheme.surfaceContainer, darkMode = false, minRatio = 7.0f),
            pillTextInactive = ensureInkContrast(dynamicScheme.onSurfaceVariant, dynamicScheme.surfaceContainerHighest, darkMode = false, minRatio = 4.6f),
            divider = dynamicScheme.outline.copy(alpha = 0.30f),
            danger = dynamicScheme.error,
            keyCornerRadius = 32.dp,
            panelCornerRadius = 30.dp
          )
        }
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
