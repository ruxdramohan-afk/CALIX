package com.example.liquidglasscalculator.ui.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.liquidglasscalculator.ui.theme.AppMotion
import com.example.liquidglasscalculator.ui.theme.LocalCalcPalette
import kotlinx.coroutines.launch

/**
 * In-window spring-physics bottom sheet.
 * Avoids Material 3 ModalBottomSheet's separate Dialog window creation stall so
 * History & Settings glide open smoothly on the exact same 90/120Hz RenderThread frame.
 */
@Composable
fun ExpressiveOverlaySheet(
  visible: Boolean,
  onDismiss: () -> Unit,
  content: @Composable ColumnScope.() -> Unit
) {
  if (!visible) return

  val palette = LocalCalcPalette.current
  val scope = rememberCoroutineScope()
  val currentOnDismiss by rememberUpdatedState(onDismiss)

  val density = LocalDensity.current
  val initialOffsetPx = with(density) { 420.dp.toPx() }
  val dismissThresholdPx = with(density) { 110.dp.toPx() }

  val sheetOffsetY = remember { Animatable(initialOffsetPx) }
  val scrimAlpha = remember { Animatable(0f) }
  var sheetHeightPx by remember { mutableFloatStateOf(initialOffsetPx) }

  LaunchedEffect(Unit) {
    launch { scrimAlpha.animateTo(1f, AppMotion.quickFade()) }
    launch { sheetOffsetY.animateTo(0f, AppMotion.spatialSpring()) }
  }

  fun dismissSmoothly() {
    scope.launch {
      launch { scrimAlpha.animateTo(0f, AppMotion.quickFade()) }
      sheetOffsetY.animateTo(sheetHeightPx.coerceAtLeast(initialOffsetPx), AppMotion.spatialSpring())
      currentOnDismiss()
    }
  }

  BackHandler(enabled = visible) {
    dismissSmoothly()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
  ) {
    // Dimming scrim driven purely in graphicsLayer
    Box(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer { alpha = scrimAlpha.value * (if (palette.isDark) 0.62f else 0.44f) }
        .background(Color.Black)
        .pointerInput(Unit) {
          awaitPointerEventScope {
            while (true) {
              val event = awaitPointerEvent()
              if (event.changes.any { it.pressed && !it.previousPressed }) {
                event.changes.forEach { it.consume() }
                dismissSmoothly()
                break
              }
            }
          }
        }
    )

    Column(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .onSizeChanged { sheetHeightPx = it.height.toFloat() }
        .graphicsLayer {
          translationY = sheetOffsetY.value.coerceAtLeast(0f)
        }
        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
        .background(palette.sheetBackground)
        .border(
          1.dp,
          palette.divider,
          RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        )
        // Consume background taps so they don't fall through to scrim
        .pointerInput(Unit) {
          awaitPointerEventScope {
            while (true) {
              awaitPointerEvent()
            }
          }
        }
        .navigationBarsPadding()
    ) {
      // Draggable top pill handle
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .pointerInput(Unit) {
            detectVerticalDragGestures(
              onDragEnd = {
                if (sheetOffsetY.value > dismissThresholdPx) {
                  dismissSmoothly()
                } else {
                  scope.launch { sheetOffsetY.animateTo(0f, AppMotion.spatialSpring()) }
                }
              },
              onDragCancel = {
                scope.launch { sheetOffsetY.animateTo(0f, AppMotion.spatialSpring()) }
              },
              onVerticalDrag = { _, dragAmount ->
                scope.launch {
                  val next = (sheetOffsetY.value + dragAmount).coerceAtLeast(0f)
                  sheetOffsetY.snapTo(next)
                }
              }
            )
          }
          .padding(top = 12.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center
      ) {
        Box(
          modifier = Modifier
            .width(40.dp)
            .height(4.dp)
            .clip(CircleShape)
            .background(palette.textMuted.copy(alpha = 0.54f))
        )
      }

      content()
    }
  }
}
