package com.example.liquidglasscalculator

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.example.liquidglasscalculator.data.AccentPreset
import com.example.liquidglasscalculator.data.AppThemeStyle
import com.example.liquidglasscalculator.ui.theme.buildPalette
import com.example.liquidglasscalculator.ui.theme.contrastRatio
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {

  // Simulates a very bright pastel Material You wallpaper palette (high glare risk)
  private val brightWallpaperLightScheme = lightColorScheme(
    primary = Color(0xFF006783),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFBBE9FF),
    onPrimaryContainer = Color(0xFF001F2A),
    secondary = Color(0xFF4C616B),
    secondaryContainer = Color(0xFFCFE6F1),
    onSecondaryContainer = Color(0xFF071E26),
    tertiary = Color(0xFF5C5B7E),
    background = Color(0xFFF6FAFD),
    surface = Color(0xFFF6FAFD),
    onSurface = Color(0xFF171C1F),
    surfaceVariant = Color(0xFFDCE4E9),
    onSurfaceVariant = Color(0xFF40484C),
    outline = Color(0xFF70787D),
    outlineVariant = Color(0xFFC0C8CD),
    surfaceDim = Color(0xFFD6DBE0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF0F4F7),
    surfaceContainer = Color(0xFFEAEFF2),
    surfaceContainerHigh = Color(0xFFE4E9EC),
    surfaceContainerHighest = Color(0xFFDFE3E7)
  )

  private val wallpaperDarkScheme = darkColorScheme(
    primary = Color(0xFF8FD0EE),
    onPrimary = Color(0xFF003546),
    primaryContainer = Color(0xFF004D63),
    onPrimaryContainer = Color(0xFFBBE9FF),
    secondary = Color(0xFFB3CAD5),
    secondaryContainer = Color(0xFF354A53),
    onSecondaryContainer = Color(0xFFCFE6F1),
    tertiary = Color(0xFFC4C3EA),
    background = Color(0xFF0F1417),
    surface = Color(0xFF0F1417),
    onSurface = Color(0xFFDFE3E7),
    surfaceVariant = Color(0xFF40484C),
    onSurfaceVariant = Color(0xFFC0C8CD),
    outline = Color(0xFF8A9297),
    outlineVariant = Color(0xFF40484C),
    surfaceDim = Color(0xFF0F1417),
    surfaceContainerLowest = Color(0xFF0A0F12),
    surfaceContainerLow = Color(0xFF171C1F),
    surfaceContainer = Color(0xFF1B2023),
    surfaceContainerHigh = Color(0xFF262B2E),
    surfaceContainerHighest = Color(0xFF303539)
  )

  @Test
  fun allLightAndDarkThemesMaintainAccessibleContrastAndAntiGlareBounds() {
    for (style in AppThemeStyle.entries) {
      for (isDark in listOf(false, true)) {
        val dynScheme = if (style == AppThemeStyle.DYNAMIC) {
          if (isDark) wallpaperDarkScheme else brightWallpaperLightScheme
        } else {
          null
        }
        for (accent in AccentPreset.entries) {
          val p = buildPalette(style, isDark, accent, dynScheme)
          val tag = "$style / dark=$isDark / accent=$accent"

          val resolvedPanelTop = p.panelFillTop.compositeOver(p.background)
          val resolvedPanelBot = p.panelFillBottom.compositeOver(p.background)
          val resolvedNumBot = p.numberKeyFillBottom.compositeOver(p.background)
          val resolvedFuncBot = p.functionKeyFillBottom.compositeOver(p.background)
          val resolvedAcBot = p.acKeyFillBottom.compositeOver(p.background)
          val resolvedOpBot = p.operatorKeyFillBottom.compositeOver(p.background)
          val resolvedEqBot = p.equalsKeyFillBottom.compositeOver(p.background)
          val resolvedPillTrack = p.pillTrack.compositeOver(p.background)
          val resolvedPillActive = p.pillActive.compositeOver(resolvedPillTrack)

          if (style == AppThemeStyle.MATERIAL_YOU || style == AppThemeStyle.DYNAMIC) {
            assertTrue("$tag must be shadow/border-free", p.keyBorderWidth.value == 0f && p.panelBorderWidth.value == 0f && p.sheenAlpha == 0f)
            assertTrue("$tag must disable ambient orbs", !p.showAmbientOrbs)
            assertTrue("$tag must use expressive icons", p.usesExpressiveIcons)
          }

          if (!isDark) {
            assertTrue("$tag bg too bright: ${p.background.luminance()}", p.background.luminance() <= 0.72f)
            assertTrue("$tag panelTop glare: ${resolvedPanelTop.luminance()}", resolvedPanelTop.luminance() <= 0.80f)
            assertTrue("$tag numKey too bright: ${resolvedNumBot.luminance()}", resolvedNumBot.luminance() <= 0.82f)
            assertTrue("$tag light sheen too high: ${p.sheenAlpha}", p.sheenAlpha <= 0.08f)
          } else {
            assertTrue("$tag dark bg too light: ${p.background.luminance()}", p.background.luminance() <= 0.05f)
            assertTrue("$tag dark panel too light: ${resolvedPanelBot.luminance()}", resolvedPanelBot.luminance() <= 0.12f)
          }

          assertRatio("$tag textPrimary/panel", p.textPrimary, resolvedPanelBot, 7.0f)
          assertRatio("$tag textPrimary/numKey", p.textPrimary, resolvedNumBot, 7.0f)
          assertRatio("$tag textSecondary/panel", p.textSecondary, resolvedPanelBot, 5.0f)
          assertRatio("$tag textMuted/panel", p.textMuted, resolvedPanelBot, 4.5f)
          assertRatio("$tag textOperator/opKey", p.textOperator, resolvedOpBot, 4.5f)
          assertRatio("$tag textFunction/funcKey", p.textFunction, resolvedFuncBot, 4.5f)
          assertRatio("$tag textOnAc/acKey", p.textOnAc, resolvedAcBot, 4.5f)
          assertRatio("$tag textOnEquals/eqKey", p.textOnEquals, resolvedEqBot, 4.5f)
          assertRatio("$tag accent/panel", p.accent, resolvedPanelBot, 4.5f)
          assertRatio("$tag pillTextActive/pillActive", p.pillTextActive, resolvedPillActive, 4.5f)
          assertRatio("$tag pillTextInactive/pillTrack", p.pillTextInactive, resolvedPillTrack, 4.5f)
        }
      }
    }
  }

  private fun assertRatio(label: String, fg: Color, bg: Color, minRatio: Float) {
    val actual = contrastRatio(fg, bg)
    assertTrue("$label contrast $actual < $minRatio", actual >= minRatio)
  }
}
