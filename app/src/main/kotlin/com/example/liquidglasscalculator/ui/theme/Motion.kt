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
 * Centralized Material 3 Expressive motion language for PrismCalc.
 * Tuned for responsive 60/90/120Hz displays with natural damping and subtle overshoot.
 */
object AppMotion {

  /** Snappy cubic bezier for micro-opacity & color morphs. */
  val EmphasizedEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

  /** Fast tactile spring for keypad press/release deformation. */
  fun <T> tactileSpring(): SpringSpec<T> = spring(
    dampingRatio = 0.68f,
    stiffness = 620f
  )

  /** Spatial spring for sliding tabs, depth scaling, and layout reveals. */
  fun <T> spatialSpring(): SpringSpec<T> = spring(
    dampingRatio = 0.78f,
    stiffness = 380f
  )

  /** Smooth slightly-overshooting spring for charts, badges, and display results. */
  fun <T> expressiveSpring(): SpringSpec<T> = spring(
    dampingRatio = 0.72f,
    stiffness = 340f
  )

  /** Critically damped spring for corner morphs and non-bouncy surfaces. */
  fun dpSpring(): SpringSpec<Dp> = spring(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = 500f
  )

  /** Smooth color morph for theme & accent transitions. */
  fun colorTransition(): TweenSpec<Color> = tween(
    durationMillis = 280,
    easing = EmphasizedEasing
  )

  /** Quick opacity transition for press glow & micro-labels. */
  fun <T> quickFade(): TweenSpec<T> = tween(
    durationMillis = 150,
    easing = EmphasizedEasing
  )
}
