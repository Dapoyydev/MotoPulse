package com.davi.motopulse.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.dp

/** Design tokens: spacing, radii, and the shared motion language. */
object Tokens {
    val SpaceXs = 4.dp
    val SpaceS = 8.dp
    val SpaceM = 12.dp
    val SpaceL = 16.dp
    val SpaceXl = 24.dp
    val SpaceXxl = 32.dp

    val RadiusS = 12.dp
    val RadiusM = 16.dp
    val RadiusL = 24.dp
    val RadiusXl = 32.dp

    val CardElevation = 1.dp
    val CardElevationPressed = 4.dp

    // Motion durations (ms). Micro-interactions 150-250, pages 250-450.
    const val PressMs = 180
    const val MicroMs = 220
    const val PageMs = 360
    const val StaggerStepMs = 45
    const val StaggerMaxItems = 10
}

object Motion {
    val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    fun <T> pageTween(reduceMotion: Boolean) =
        tween<T>(
            durationMillis = if (reduceMotion) 1 else Tokens.PageMs,
            easing = Emphasized
        )

    fun <T> microTween(reduceMotion: Boolean) =
        tween<T>(
            durationMillis = if (reduceMotion) 1 else Tokens.MicroMs,
            easing = Standard
        )

    fun <T> pressSpring(reduceMotion: Boolean) =
        if (reduceMotion) {
            tween<T>(durationMillis = 1)
        } else {
            spring<T>(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        }

    fun <T> gentleSpring(reduceMotion: Boolean) =
        if (reduceMotion) {
            tween<T>(durationMillis = 1)
        } else {
            spring<T>(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        }
}
