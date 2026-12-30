package com.example.liquidglasscalculator.ui.sheets

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liquidglasscalculator.AngleUnit
import com.example.liquidglasscalculator.data.AccentPreset
import com.example.liquidglasscalculator.data.AppPreferences
import com.example.liquidglasscalculator.data.AppThemeStyle
import com.example.liquidglasscalculator.data.ThemeMode
import com.example.liquidglasscalculator.ui.components.AppHaptics
import com.example.liquidglasscalculator.ui.components.AppIcons
import com.example.liquidglasscalculator.ui.components.CalixMonochromeLogo
import com.example.liquidglasscalculator.ui.theme.AppMotion
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette
import com.example.liquidglasscalculator.ui.theme.contrastContent

@Composable
fun SettingsSheet(
  visible: Boolean,
  preferences: AppPreferences,
  haptics: AppHaptics,
  onUpdatePreferences: (AppPreferences) -> Unit,
  onDismiss: () -> Unit
) {
  val palette = LocalCalcPalette.current
  var showAboutDetails by remember { mutableStateOf(false) }

  ExpressiveOverlaySheet(visible = visible, onDismiss = onDismiss) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(max = 620.dp)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
      verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
      Column {
        Text(
          text = "CALIX Settings",
          fontSize = 22.sp,
          fontWeight = FontWeight.SemiBold,
          color = palette.textPrimary
        )
        Text(
          text = "Customize themes, expressive motion & haptics",
          fontSize = 12.sp,
          color = palette.textMuted
        )
      }

      // Theme Style Grid (2 columns)
      SectionLabel("Theme Style")
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AppThemeStyle.entries.chunked(2).forEach { rowItems ->
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            rowItems.forEach { style ->
              ThemeStyleCard(
                style = style,
                selected = preferences.themeStyle == style,
                onClick = {
                  haptics.operator()
                  onUpdatePreferences(preferences.copy(themeStyle = style))
                },
                modifier = Modifier.weight(1f)
              )
            }
          }
        }
      }

      // Appearance Mode
      SectionLabel("Light / Dark Mode")
      SegmentedOptionRow(
        options = ThemeMode.entries.map { it to it.displayName },
        selected = preferences.themeMode,
        onSelect = { mode ->
          haptics.tap()
          onUpdatePreferences(preferences.copy(themeMode = mode))
        }
      )

      // Zero-lag always-composed Accent Color slot (hidden for Mono, Pastel, and Dynamic)
      val isSystemDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        preferences.themeStyle == AppThemeStyle.DYNAMIC
      val isMono = preferences.themeStyle == AppThemeStyle.MINIMAL
      val isPastel = preferences.themeStyle == AppThemeStyle.PASTEL
      val supportsCustomAccent = !isSystemDynamic && !isMono && !isPastel

      AccentColorSlot(
        supportsCustomAccent = supportsCustomAccent,
        statusNote = when {
          isSystemDynamic -> "Colors follow your device wallpaper automatically."
          isMono -> "Mono theme uses a strictly monochromatic palette."
          else -> "Pastel theme uses a curated soft color palette."
        },
        selectedPreset = preferences.accentPreset,
        haptics = haptics,
        onSelectPreset = { preset ->
          onUpdatePreferences(preferences.copy(accentPreset = preset))
        }
      )

      // Haptic Feedback Toggle
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(palette.sheetSurface)
          .border(1.dp, palette.divider, RoundedCornerShape(20.dp))
          .clickable {
            val next = !preferences.hapticsEnabled
            onUpdatePreferences(preferences.copy(hapticsEnabled = next))
          }
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Haptic Feedback",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textPrimary
          )
          Text(
            text = "Crisp tactile vibration on key press",
            fontSize = 12.sp,
            color = palette.textMuted
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
          checked = preferences.hapticsEnabled,
          onCheckedChange = { enabled ->
            onUpdatePreferences(preferences.copy(hapticsEnabled = enabled))
          },
          colors = SwitchDefaults.colors(
            checkedThumbColor = palette.textOnEquals,
            checkedTrackColor = palette.accent,
            uncheckedTrackColor = palette.pillTrack,
            uncheckedThumbColor = palette.textSecondary
          )
        )
      }

      // Live Expression Preview Toggle
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(20.dp))
          .background(palette.sheetSurface)
          .border(1.dp, palette.divider, RoundedCornerShape(20.dp))
          .clickable {
            haptics.tap()
            val next = !preferences.livePreviewEnabled
            onUpdatePreferences(preferences.copy(livePreviewEnabled = next))
          }
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Live Expression Preview",
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = palette.textPrimary
          )
          Text(
            text = "Show calculated answer while typing",
            fontSize = 12.sp,
            color = palette.textMuted
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
          checked = preferences.livePreviewEnabled,
          onCheckedChange = { enabled ->
            haptics.tap()
            onUpdatePreferences(preferences.copy(livePreviewEnabled = enabled))
          },
          colors = SwitchDefaults.colors(
            checkedThumbColor = palette.textOnEquals,
            checkedTrackColor = palette.accent,
            uncheckedTrackColor = palette.pillTrack,
            uncheckedThumbColor = palette.textSecondary
          )
        )
      }

      // Angle Unit
      SectionLabel("Scientific Angle Unit")
      SegmentedOptionRow(
        options = listOf(AngleUnit.DEG to "Degrees (DEG)", AngleUnit.RAD to "Radians (RAD)"),
        selected = preferences.angleUnit,
        onSelect = { unit ->
          haptics.tap()
          onUpdatePreferences(preferences.copy(angleUnit = unit))
        }
      )

      // Currency Symbol for EMI
      SectionLabel("EMI Currency")
      SegmentedOptionRow(
        options = listOf("₹" to "₹ INR", "$" to "$ USD", "€" to "€ EUR", "£" to "£ GBP"),
        selected = preferences.currencySymbol,
        onSelect = { sym ->
          haptics.tap()
          onUpdatePreferences(preferences.copy(currencySymbol = sym))
        }
      )

      // About CALIX section
      SectionLabel("About")
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(22.dp))
          .background(palette.sheetSurface)
          .border(1.dp, palette.divider, RoundedCornerShape(22.dp))
          .clickable {
            haptics.tap()
            showAboutDetails = !showAboutDetails
          }
          .padding(16.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.fillMaxWidth()
        ) {
          CalixMonochromeLogo(
            tint = palette.textPrimary,
            surfaceContrast = palette.sheetSurface
          )
          Spacer(modifier = Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "CALIX",
              fontSize = 17.sp,
              fontWeight = FontWeight.Bold,
              letterSpacing = 1.5.sp,
              color = palette.textPrimary
            )
            Text(
              text = "Version 2.1.0 • Precision Calculator & EMI Pro",
              fontSize = 12.sp,
              color = palette.textMuted
            )
          }
          Text(
            text = if (showAboutDetails) "Less" else "Guide",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = palette.accent
          )
        }

        AnimatedVisibility(
          visible = showAboutDetails,
          enter = expandVertically(AppMotion.spatialSpring()) + fadeIn(AppMotion.quickFade()),
          exit = shrinkVertically(AppMotion.spatialSpring()) + fadeOut(AppMotion.quickFade())
        ) {
          Column(
            modifier = Modifier.padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = "Quick Gestures & Tips",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = palette.textPrimary
            )
            Text(
              text = "• Swipe left/right anywhere to switch Calculator & EMI Pro\n" +
                "• Pull down on display or keypad to search & star Smart History\n" +
                "• Use Undo / Redo & Share Image cards right from the display\n" +
                "• Material, Dynamic, Mono & Pastel feature animated M3 icons",
              fontSize = 11.5.sp,
              lineHeight = 17.sp,
              color = palette.textSecondary
            )
          }
        }
      }
    }
  }
}

/**
 * Always-composed fixed-height AccentColorSlot.
 * Keeps all 7 swatches and horizontalScroll warm in memory and crossfades purely
 * via GPU graphicsLayer alpha — zero composition/relayout stutter on theme switches.
 */
@Composable
private fun AccentColorSlot(
  supportsCustomAccent: Boolean,
  statusNote: String,
  selectedPreset: AccentPreset,
  haptics: AppHaptics,
  onSelectPreset: (AccentPreset) -> Unit
) {
  val palette = LocalCalcPalette.current
  val pickerAlpha by animateFloatAsState(
    targetValue = if (supportsCustomAccent) 1f else 0f,
    animationSpec = AppMotion.quickFade(),
    label = "accent_picker_alpha"
  )

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    SectionLabel("Accent Color")
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height(52.dp),
      contentAlignment = Alignment.CenterStart
    ) {
      // Layer 1: Always-composed 7 accent swatches
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .graphicsLayer { alpha = pickerAlpha }
          .horizontalScroll(rememberScrollState(), enabled = supportsCustomAccent),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        AccentPreset.entries.forEach { preset ->
          val isSelected = selectedPreset == preset
          val color = if (palette.isDark) preset.darkColor else preset.lightColor
          val innerScale by animateFloatAsState(
            targetValue = if (isSelected) 0.88f else 1f,
            animationSpec = AppMotion.tactileSpring(),
            label = "accent_inner_scale"
          )

          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .clickable(enabled = supportsCustomAccent) {
                haptics.tap()
                onSelectPreset(preset)
              },
            contentAlignment = Alignment.Center
          ) {
            if (isSelected) {
              Box(
                modifier = Modifier
                  .size(44.dp)
                  .border(2.dp, palette.textPrimary, CircleShape)
              )
            }
            Box(
              modifier = Modifier
                .size(38.dp)
                .graphicsLayer {
                  scaleX = innerScale
                  scaleY = innerScale
                }
                .clip(CircleShape)
                .background(color)
                .border(
                  width = 1.dp,
                  color = if (palette.isDark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.12f),
                  shape = CircleShape
                ),
              contentAlignment = Alignment.Center
            ) {
              if (isSelected) {
                Icon(
                  imageVector = AppIcons.Check,
                  contentDescription = "${preset.displayName} selected",
                  tint = color.contrastContent(),
                  modifier = Modifier.size(17.dp)
                )
              }
            }
          }
        }
      }

      // Layer 2: Status banner when custom accents are inactive
      if (pickerAlpha < 0.99f) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .graphicsLayer { alpha = 1f - pickerAlpha }
            .clip(RoundedCornerShape(14.dp))
            .background(palette.pillTrack)
            .padding(horizontal = 14.dp),
          contentAlignment = Alignment.CenterStart
        ) {
          Text(
            text = statusNote,
            fontSize = 12.sp,
            color = palette.textMuted,
            maxLines = 1
          )
        }
      }
    }
  }
}

@Composable
private fun SectionLabel(text: String) {
  val palette = LocalCalcPalette.current
  Text(
    text = text.uppercase(),
    fontSize = 11.sp,
    fontWeight = FontWeight.SemiBold,
    letterSpacing = 1.sp,
    color = palette.textMuted
  )
}

@Composable
private fun ThemeStyleCard(
  style: AppThemeStyle,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  val palette = LocalCalcPalette.current
  val borderColor = if (selected) palette.accent else palette.divider

  val swatchBrush = remember(style) {
    when (style) {
      AppThemeStyle.LIQUID_GLASS -> Brush.linearGradient(
        listOf(Color(0xFF070B19), Color(0xFF00E5FF), Color(0xFF7C4DFF))
      )
      AppThemeStyle.AMOLED_BLACK -> Brush.linearGradient(
        listOf(Color(0xFF000000), Color(0xFF1A1A1A), Color(0xFF3A3A3A))
      )
      AppThemeStyle.MATERIAL_YOU -> Brush.linearGradient(
        listOf(Color(0xFF1E293B), Color(0xFF60A5FA), Color(0xFFC7D2FE))
      )
      AppThemeStyle.PASTEL -> Brush.linearGradient(
        listOf(Color(0xFFFBCFE8), Color(0xFFC4B5FD), Color(0xFFA7F3D0))
      )
      AppThemeStyle.MINIMAL -> Brush.linearGradient(
        listOf(Color(0xFF0F1012), Color(0xFF6B7280), Color(0xFFF3F4F6))
      )
      AppThemeStyle.DYNAMIC -> Brush.linearGradient(
        listOf(Color(0xFF3B82F6), Color(0xFFEC4899), Color(0xFFF59E0B))
      )
    }
  }

  Column(
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .background(if (selected) palette.accentSoft else palette.sheetSurface)
      .border(width = if (selected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .padding(12.dp)
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth()
    ) {
      Box(
        modifier = Modifier
          .size(22.dp)
          .clip(CircleShape)
          .background(swatchBrush)
      )
      if (selected) {
        Icon(
          imageVector = AppIcons.Check,
          contentDescription = "Selected",
          tint = palette.accent,
          modifier = Modifier.size(16.dp)
        )
      }
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = style.displayName,
      fontSize = 13.sp,
      fontWeight = FontWeight.SemiBold,
      color = palette.textPrimary
    )
    Text(
      text = style.subtitle,
      fontSize = 10.sp,
      color = palette.textMuted,
      lineHeight = 13.sp,
      maxLines = 1
    )
  }
}

@Composable
private fun <T> SegmentedOptionRow(
  options: List<Pair<T, String>>,
  selected: T,
  onSelect: (T) -> Unit
) {
  val palette = LocalCalcPalette.current
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(palette.pillTrack)
      .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    options.forEach { (value, label) ->
      val isSelected = value == selected
      val bg by animateColorAsState(
        targetValue = if (isSelected) palette.pillActive else Color.Transparent,
        animationSpec = AppMotion.colorTransition(),
        label = "seg_bg"
      )
      Box(
        modifier = Modifier
          .weight(1f)
          .clip(RoundedCornerShape(12.dp))
          .background(bg)
          .clickable { onSelect(value) }
          .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
      ) {
        Text(
          text = label,
          fontSize = 12.sp,
          fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
          color = if (isSelected) palette.pillTextActive else palette.pillTextInactive
        )
      }
    }
  }
}
