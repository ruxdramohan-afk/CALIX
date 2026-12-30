package com.example.liquidglasscalculator.ui.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.runtime.mutableStateOf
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
 * In-window spring-physics bottom sheet with immediate interruption & zero touch blocking.
 * Calling onDismiss() flips `visible = false` synchronously on frame 0 so underlying
 * keypad & EMI interactions work immediately—never waiting for exit animations to settle.
 */
@Composable
fun ExpressiveOverlaySheet(
  visible: Boolean,
  onDismiss: () -> Unit,
  content: @Composable ColumnScope.() -> Unit
) {
  var isMounted by remember { mutableStateOf(visible) }
  val progress = remember { Animatable(if (visible) 1f else 0f) }
  var sheetHeightPx by remember { mutableFloatStateOf(0f) }
  var dragOffsetPx by remember { mutableFloatStateOf(0f) }

  val palette = LocalCalcPalette.current
  val scope = rememberCoroutineScope()
  val currentOnDismiss by rememberUpdatedState(onDismiss)

  val density = LocalDensity.current
  val fallbackHeightPx = with(density) { 420.dp.toPx() }
  val dismissThresholdPx = with(density) { 92.dp.toPx() }

  LaunchedEffect(visible) {
    if (visible) {
      isMounted = true
      dragOffsetPx = 0f
      progress.animateTo(1f, AppMotion.sheetSpring())
    } else if (isMounted) {
      val effectiveH = sheetHeightPx.coerceAtLeast(fallbackHeightPx)
      if (dragOffsetPx > 0.5f) {
        val currentFrac = (1f - (dragOffsetPx / effectiveH)).coerceIn(0f, 1f)
        dragOffsetPx = 0f
        progress.snapTo(currentFrac)
      }
      progress.animateTo(0f, AppMotion.sheetSpring())
      dragOffsetPx = 0f
      isMounted = false
    }
  }

  if (!isMounted && !visible) return

  BackHandler(enabled = visible) {
    currentOnDismiss()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .statusBarsPadding()
  ) {
    // Scrim only intercepts touches while active (`visible == true`); passes through at t=0ms on close.
    Box(
      modifier = Modifier
        .fillMaxSize()
        .graphicsLayer {
          val p = progress.value.coerceIn(0f, 1f)
          val effectiveH = sheetHeightPx.coerceAtLeast(fallbackHeightPx)
          val dragRatio = if (dragOffsetPx > 0f) (1f - (dragOffsetPx / effectiveH)).coerceIn(0f, 1f) else 1f
          alpha = p * dragRatio * (if (palette.isDark) 0.60f else 0.42f)
        }
        .background(Color.Black)
        .then(
          if (visible) {
            Modifier.pointerInput(Unit) {
              awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                down.consume()
                currentOnDismiss()
              }
            }
          } else {
            Modifier
          }
        )
    )

    Column(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .onSizeChanged { sheetHeightPx = it.height.toFloat() }
        .graphicsLayer {
          val effectiveH = sheetHeightPx.coerceAtLeast(fallbackHeightPx)
          val baseOffset = (1f - progress.value.coerceIn(0f, 1f)) * effectiveH
          translationY = (baseOffset + dragOffsetPx).coerceAtLeast(0f)
        }
        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
        .background(palette.sheetBackground)
        .border(
          1.dp,
          palette.divider,
          RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        )
        .then(
          if (visible) {
            // Prevent clicks inside active sheet from dismissing via scrim behind it
            Modifier.pointerInput(Unit) {
              awaitPointerEventScope {
                while (true) {
                  awaitPointerEvent()
                }
              }
            }
          } else {
            Modifier
          }
        )
        .navigationBarsPadding()
    ) {
      // Draggable top pill handle
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .then(
            if (visible) {
              Modifier.pointerInput(Unit) {
                detectVerticalDragGestures(
                  onDragStart = {
                    scope.launch { progress.stop() }
                  },
                  onDragEnd = {
                    if (dragOffsetPx > dismissThresholdPx) {
                      currentOnDismiss()
                    } else {
                      dragOffsetPx = 0f
                      scope.launch { progress.animateTo(1f, AppMotion.sheetSpring()) }
                    }
                  },
                  onDragCancel = {
                    dragOffsetPx = 0f
                    scope.launch { progress.animateTo(1f, AppMotion.sheetSpring()) }
                  },
                  onVerticalDrag = { _, dragAmount ->
                    dragOffsetPx = (dragOffsetPx + dragAmount).coerceAtLeast(0f)
                  }
                )
              }
            } else {
              Modifier
            }
          )
          .padding(top = 12.dp, bottom = 10.dp),
        contentAlignment = Alignment.Center
      ) {
        Box(
          modifier = Modifier
            .width(40.dp)
            .height(4.dp)
            .clip(CircleShape)
            .background(palette.textMuted.copy(alpha = 0.56f))
        )
      }

      content()
    }
  }
}
