package com.djlibandro.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import com.djlibandro.ui.components.motionDurationMs

/**
 * Centralized motion tokens for djlibandro (see docs/RISET-ANIMASI-UI.md §5).
 * Every helper honors [reducedMotion] so animations collapse cleanly when
 * system "Remove animations" is enabled.
 */
object DjMotion {
    const val InstantPressMs = 100
    const val RowStateMs = 120
    const val ControlColorMs = 140
    const val TabSwitchMs = 150
    const val ExpandCollapseMs = 180
    const val WizardStepMs = 180
    const val DrillInMs = 200
    const val ScreenPushMs = 220
    const val GradientCrossfadeMs = 300
    const val ListFadeInMs = 140
    const val ListFadeOutMs = 110
    const val CheckingPulseMs = 700
    const val SkeletonPulseMs = 900

    const val PlayerSpringStiffness = 438.65f
    const val PlayerSpringDampingRatio = 1f

    val StandardEasing = FastOutSlowInEasing
    val AppleDecelEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    fun <T> pressSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium)

    fun <T> bounceCheckSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)

    fun <T> listPlacementSpring(reducedMotion: Boolean = false): FiniteAnimationSpec<T> =
        if (reducedMotion) snap()
        else spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)

    fun <T> quickTween(ms: Int, reducedMotion: Boolean): FiniteAnimationSpec<T> {
        val duration = motionDurationMs(ms, reducedMotion)
        return if (duration == 0) snap() else tween(durationMillis = duration, easing = StandardEasing)
    }

    fun <T> decelTween(ms: Int, reducedMotion: Boolean): FiniteAnimationSpec<T> {
        val duration = motionDurationMs(ms, reducedMotion)
        return if (duration == 0) snap() else tween(durationMillis = duration, easing = AppleDecelEasing)
    }
}
