package com.example.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import com.example.data.AnimationSpeed

val LocalAnimationSpeed = compositionLocalOf { AnimationSpeed.EXPRESSIVE }

object KomaMotion {
  val SnappySpring = spring<Float>(
    dampingRatio = 0.72f,
    stiffness = Spring.StiffnessMedium,
  )

  val ExpressiveSpring = spring<Float>(
    dampingRatio = 0.64f,
    stiffness = Spring.StiffnessMediumLow,
  )

  val GentleSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
  )

  val ColorSpring = spring<Color>(
    dampingRatio = Spring.DampingRatioNoBouncy,
    stiffness = Spring.StiffnessMediumLow,
  )

  fun <T> adaptiveSpring(speed: AnimationSpeed): androidx.compose.animation.core.SpringSpec<T> = when (speed) {
    AnimationSpeed.EXPRESSIVE -> spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMediumLow)
    AnimationSpeed.FAST -> spring(dampingRatio = 0.80f, stiffness = Spring.StiffnessMedium)
    AnimationSpeed.REDUCED -> spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessHigh)
  }

  fun durationMillis(baseMillis: Int, speed: AnimationSpeed): Int =
    (baseMillis * speed.durationFactor).toInt().coerceAtLeast(16)
}

/**
 * Adds a subtle, responsive Material 3 press scale effect driven by [interactionSource].
 * Pass the same [interactionSource] into `clickable(interactionSource = ..., indication = ...)`
 * so ripple feedback and spring compression stay perfectly synchronized.
 */
fun Modifier.komaBouncyScale(
  interactionSource: MutableInteractionSource,
  pressedScale: Float = 0.96f,
): Modifier = composed {
  val speed = LocalAnimationSpeed.current
  val pressed by interactionSource.collectIsPressedAsState()
  val targetScale = if (pressed && speed != AnimationSpeed.REDUCED) pressedScale else 1f
  val scale by animateFloatAsState(
    targetValue = targetScale,
    animationSpec = when (speed) {
      AnimationSpeed.EXPRESSIVE -> spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessHigh)
      AnimationSpeed.FAST -> spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessHigh)
      AnimationSpeed.REDUCED -> spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessHigh)
    },
    label = "koma_press_scale",
  )
  graphicsLayer {
    scaleX = scale
    scaleY = scale
  }
}

@Composable
fun rememberKomaInteraction(): MutableInteractionSource = remember { MutableInteractionSource() }
