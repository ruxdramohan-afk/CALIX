package com.example.liquidglasscalculator.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.liquidglasscalculator.ui.theme.AppMotion
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws Material 3 Expressive animated geometric key icons inside Canvas,
 * reading pressAnim.value purely in the draw phase (zero recompositions!).
 */
@Composable
fun ExpressiveKeyGlyph(
  label: String,
  tint: Color,
  pressAnim: Animatable<Float, *>,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier.size(26.dp)) {
    val p = pressAnim.value.coerceIn(0f, 1.25f)
    val stroke = (2.5.dp.toPx() + 0.45.dp.toPx() * p)
    val cx = size.width / 2f
    val cy = size.height / 2f

    when (label) {
      "+" -> {
        val arm = size.minDimension * (0.34f + 0.04f * p)
        rotate(degrees = 15f * p, pivot = Offset(cx, cy)) {
          drawLine(tint, Offset(cx - arm, cy), Offset(cx + arm, cy), stroke, StrokeCap.Round)
          drawLine(tint, Offset(cx, cy - arm), Offset(cx, cy + arm), stroke, StrokeCap.Round)
        }
      }
      "−" -> {
        val arm = size.minDimension * (0.34f + 0.06f * p)
        drawLine(tint, Offset(cx - arm, cy), Offset(cx + arm, cy), stroke, StrokeCap.Round)
      }
      "×" -> {
        val arm = size.minDimension * (0.28f + 0.04f * p)
        rotate(degrees = 18f * p, pivot = Offset(cx, cy)) {
          drawLine(tint, Offset(cx - arm, cy - arm), Offset(cx + arm, cy + arm), stroke, StrokeCap.Round)
          drawLine(tint, Offset(cx + arm, cy - arm), Offset(cx - arm, cy + arm), stroke, StrokeCap.Round)
        }
      }
      "÷" -> {
        val bar = size.minDimension * (0.34f + 0.03f * p)
        val dotGap = size.minDimension * (0.25f + 0.06f * p)
        val dotR = 1.9.dp.toPx() + 0.35.dp.toPx() * p
        drawLine(tint, Offset(cx - bar, cy), Offset(cx + bar, cy), stroke, StrokeCap.Round)
        drawCircle(tint, radius = dotR, center = Offset(cx, cy - dotGap))
        drawCircle(tint, radius = dotR, center = Offset(cx, cy + dotGap))
      }
      "=" -> {
        val bar = size.minDimension * (0.34f + 0.04f * p)
        val gap = size.minDimension * (0.14f - 0.04f * p)
        drawLine(tint, Offset(cx - bar, cy - gap), Offset(cx + bar, cy - gap), stroke, StrokeCap.Round)
        drawLine(tint, Offset(cx - bar, cy + gap), Offset(cx + bar, cy + gap), stroke, StrokeCap.Round)
      }
      "%" -> {
        val r = size.minDimension * 0.095f
        val spread = size.minDimension * (0.24f + 0.05f * p)
        val slash = size.minDimension * 0.31f
        rotate(degrees = -8f * p, pivot = Offset(cx, cy)) {
          drawLine(tint, Offset(cx - slash, cy + slash), Offset(cx + slash, cy - slash), stroke * 0.9f, StrokeCap.Round)
        }
        drawCircle(tint, r, Offset(cx - spread, cy - spread), style = Stroke(stroke * 0.8f))
        drawCircle(tint, r, Offset(cx + spread, cy + spread), style = Stroke(stroke * 0.8f))
      }
      "( )" -> {
        val spread = 1.8.dp.toPx() * p
        val h = size.minDimension * 0.34f
        val w = size.minDimension * 0.14f
        val leftPath = Path().apply {
          moveTo(cx - w * 0.7f - spread, cy - h)
          quadraticTo(cx - w * 2.2f - spread, cy, cx - w * 0.7f - spread, cy + h)
        }
        val rightPath = Path().apply {
          moveTo(cx + w * 0.7f + spread, cy - h)
          quadraticTo(cx + w * 2.2f + spread, cy, cx + w * 0.7f + spread, cy + h)
        }
        drawPath(leftPath, tint, style = Stroke(stroke * 0.88f, cap = StrokeCap.Round))
        drawPath(rightPath, tint, style = Stroke(stroke * 0.88f, cap = StrokeCap.Round))
      }
      "⌫" -> {
        val nudge = -2.8.dp.toPx() * p
        val left = cx - size.minDimension * 0.40f + nudge
        val right = cx + size.minDimension * 0.38f + nudge
        val top = cy - size.minDimension * 0.28f
        val bot = cy + size.minDimension * 0.28f
        val tip = left + size.minDimension * 0.20f
        val boxPath = Path().apply {
          moveTo(tip, top)
          lineTo(right, top)
          lineTo(right, bot)
          lineTo(tip, bot)
          lineTo(left, cy)
          close()
        }
        drawPath(boxPath, tint, style = Stroke(stroke * 0.85f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val xCenter = (tip + right) / 2f
        val xArm = size.minDimension * 0.11f
        drawLine(tint, Offset(xCenter - xArm, cy - xArm), Offset(xCenter + xArm, cy + xArm), stroke * 0.82f, StrokeCap.Round)
        drawLine(tint, Offset(xCenter + xArm, cy - xArm), Offset(xCenter - xArm, cy + xArm), stroke * 0.82f, StrokeCap.Round)
      }
    }
  }
}

fun supportsExpressiveKeyGlyph(label: String): Boolean =
  label in setOf("+", "−", "×", "÷", "=", "%", "( )", "⌫")

/**
 * Animated History clock icon for header controls (minute hand sweeps smoothly when open/pressed).
 */
@Composable
fun AnimatedHistoryClockIcon(
  tint: Color,
  active: Boolean,
  modifier: Modifier = Modifier
) {
  val handAngle by animateFloatAsState(
    targetValue = if (active) -120f else 0f,
    animationSpec = AppMotion.expressiveSpring(),
    label = "history_clock_hand"
  )
  Canvas(modifier = modifier.size(19.dp)) {
    val sw = 1.85.dp.toPx()
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.42f
    drawCircle(tint, radius = r, center = Offset(cx, cy), style = Stroke(sw))
    // Hour hand
    drawLine(tint, Offset(cx, cy), Offset(cx, cy - r * 0.52f), sw, StrokeCap.Round)
    // Animated minute hand
    val rad = Math.toRadians((30f + handAngle).toDouble())
    drawLine(
      tint,
      Offset(cx, cy),
      Offset(cx + (r * 0.48f * cos(rad)).toFloat(), cy + (r * 0.48f * sin(rad)).toFloat()),
      sw,
      StrokeCap.Round
    )
  }
}

/**
 * Animated Settings tune-sliders icon whose knobs glide cleanly when opened.
 */
@Composable
fun AnimatedSettingsTuneIcon(
  tint: Color,
  active: Boolean,
  modifier: Modifier = Modifier
) {
  val shift by animateFloatAsState(
    targetValue = if (active) 1f else 0f,
    animationSpec = AppMotion.expressiveSpring(),
    label = "settings_tune_shift"
  )
  Canvas(modifier = modifier.size(19.dp)) {
    val sw = 1.75.dp.toPx()
    val pad = size.width * 0.14f
    val span = size.width - pad * 2f
    val y1 = size.height * 0.27f
    val y2 = size.height * 0.50f
    val y3 = size.height * 0.73f
    val r = 2.0.dp.toPx()

    drawLine(tint, Offset(pad, y1), Offset(size.width - pad, y1), sw, StrokeCap.Round)
    drawLine(tint, Offset(pad, y2), Offset(size.width - pad, y2), sw, StrokeCap.Round)
    drawLine(tint, Offset(pad, y3), Offset(size.width - pad, y3), sw, StrokeCap.Round)

    drawCircle(tint, r, Offset(pad + span * (0.28f + 0.40f * shift), y1))
    drawCircle(tint, r, Offset(pad + span * (0.72f - 0.40f * shift), y2))
    drawCircle(tint, r, Offset(pad + span * (0.35f + 0.35f * shift), y3))
  }
}

/**
 * Monochrome geometric CALIX emblem for the About page & brand header.
 */
@Composable
fun CalixMonochromeLogo(
  tint: Color,
  surfaceContrast: Color,
  modifier: Modifier = Modifier
) {
  Canvas(modifier = modifier.size(44.dp)) {
    val pad = size.minDimension * 0.08f
    val boxSize = size.minDimension - pad * 2f
    val cr = CornerRadius(boxSize * 0.24f)
    val sw = 2.0.dp.toPx()

    // Outer architectural frame
    drawRoundRect(
      color = tint,
      topLeft = Offset(pad, pad),
      size = Size(boxSize, boxSize),
      cornerRadius = cr,
      style = Stroke(width = sw)
    )
    // Quadrant hairlines
    val cx = size.width / 2f
    val cy = size.height / 2f
    val hPad = pad + boxSize * 0.12f
    drawLine(tint.copy(alpha = 0.22f), Offset(cx, hPad), Offset(cx, size.height - hPad), 1.dp.toPx())
    drawLine(tint.copy(alpha = 0.22f), Offset(hPad, cy), Offset(size.width - hPad, cy), 1.dp.toPx())

    val arm = boxSize * 0.105f
    val q1x = pad + boxSize * 0.27f
    val q1y = pad + boxSize * 0.27f
    val q2x = pad + boxSize * 0.73f
    val q3y = pad + boxSize * 0.73f

    // +
    drawLine(tint, Offset(q1x - arm, q1y), Offset(q1x + arm, q1y), sw, StrokeCap.Round)
    drawLine(tint, Offset(q1x, q1y - arm), Offset(q1x, q1y + arm), sw, StrokeCap.Round)
    // -
    drawLine(tint.copy(alpha = 0.85f), Offset(q2x - arm, q1y), Offset(q2x + arm, q1y), sw, StrokeCap.Round)
    // x
    val xa = arm * 0.82f
    drawLine(tint.copy(alpha = 0.85f), Offset(q1x - xa, q3y - xa), Offset(q1x + xa, q3y + xa), sw * 0.9f, StrokeCap.Round)
    drawLine(tint.copy(alpha = 0.85f), Offset(q1x + xa, q3y - xa), Offset(q1x - xa, q3y + xa), sw * 0.9f, StrokeCap.Round)

    // Solid bottom-right tile + =
    val tileSize = boxSize * 0.36f
    val tileLeft = pad + boxSize * 0.56f
    val tileTop = pad + boxSize * 0.56f
    drawRoundRect(
      color = tint,
      topLeft = Offset(tileLeft, tileTop),
      size = Size(tileSize, tileSize),
      cornerRadius = CornerRadius(tileSize * 0.28f)
    )
    val tx = tileLeft + tileSize / 2f
    val ty = tileTop + tileSize / 2f
    val ew = tileSize * 0.26f
    val eg = tileSize * 0.15f
    drawLine(surfaceContrast, Offset(tx - ew, ty - eg), Offset(tx + ew, ty - eg), sw * 0.85f, StrokeCap.Round)
    drawLine(surfaceContrast, Offset(tx - ew, ty + eg), Offset(tx + ew, ty + eg), sw * 0.85f, StrokeCap.Round)
  }
}
