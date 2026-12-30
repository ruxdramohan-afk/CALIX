package com.example.liquidglasscalculator.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

/**
 * Centralized Material 3 Expressive motion language for CALIX.
 * Tuned for responsive 60/90/120Hz displays, immediate interruption, and zero trailing stall.
 */
object AppMotion {

  /** Snappy cubic bezier for micro-opacity & color morphs. */
  val EmphasizedEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

  /** Crisp tactile spring for keypad press/release deformation (~110ms settle). */
  fun <T> tactileSpring(): SpringSpec<T> = spring(
    dampingRatio = 0.78f,
    stiffness = 950f
  )

  /** Snappy spatial spring for layout reveals and depth scaling. */
  fun <T> spatialSpring(): SpringSpec<T> = spring(
    dampingRatio = 0.86f,
    stiffness = 580f
  )

  /** Pixel-thresholded spring for HorizontalPager & drags so isScrollInProgress never stalls touch. */
  fun pagerSnapSpring(): SpringSpec<Float> = spring(
    dampingRatio = 0.88f,
    stiffness = 700f,
    visibilityThreshold = 1f
  )

  /** Normalized (0..1) spring for overlay sheets, interruptible in both directions. */
  fun sheetSpring(): SpringSpec<Float> = spring(
    dampingRatio = 0.86f,
    stiffness = 620f,
    visibilityThreshold = 0.002f
  )

  /** Smooth slightly-overshooting spring for charts, badges, and display results. */
  fun <T> expressiveSpring(): SpringSpec<T> = spring(
    dampingRatio = 0.76f,
    stiffness = 480f
  )

  /** Critically damped spring for corner morphs and non-bouncy surfaces. */
  fun dpSpring(): SpringSpec<Dp> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 600f
  )

  /** Fast smooth color morph for theme & accent transitions. */
  fun colorTransition(): TweenSpec<Color> = tween(
    durationMillis = 180,
    easing = EmphasizedEasing
  )

  /** Quick opacity transition for press glow, scrims & micro-labels. */
  fun <T> quickFade(): TweenSpec<T> = tween(
    durationMillis = 120,
    easing = EmphasizedEasing
  )
}
