package com.djlibandro.ui.theme

import androidx.compose.animation.core.SnapSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import com.djlibandro.ui.components.miniPlayerSwipeDirection
import com.djlibandro.ui.components.motionDurationMs
import com.djlibandro.ui.mytag.MyTagStep
import com.djlibandro.ui.mytag.myTagStepProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DjMotionTest {

    @Test
    fun motionTokensMatchSpec() {
        assertEquals(100, DjMotion.InstantPressMs)
        assertEquals(120, DjMotion.RowStateMs)
        assertEquals(140, DjMotion.ControlColorMs)
        assertEquals(150, DjMotion.TabSwitchMs)
        assertEquals(180, DjMotion.ExpandCollapseMs)
        assertEquals(180, DjMotion.WizardStepMs)
        assertEquals(200, DjMotion.DrillInMs)
        assertEquals(220, DjMotion.ScreenPushMs)
        assertEquals(300, DjMotion.GradientCrossfadeMs)
        assertEquals(140, DjMotion.ListFadeInMs)
        assertEquals(110, DjMotion.ListFadeOutMs)
        assertEquals(700, DjMotion.CheckingPulseMs)
        assertEquals(900, DjMotion.SkeletonPulseMs)
    }

    @Test
    fun motionDurationMsRespectsReducedMotion() {
        assertEquals(0, motionDurationMs(180, reducedMotion = true))
        assertEquals(180, motionDurationMs(180, reducedMotion = false))
        assertEquals(0, motionDurationMs(-50, reducedMotion = false))
    }

    @Test
    fun quickAndDecelTweenCollapseToSnapOnReducedMotion() {
        assertTrue(DjMotion.quickTween<Float>(DjMotion.RowStateMs, reducedMotion = true) is SnapSpec)
        assertTrue(DjMotion.decelTween<Float>(DjMotion.ScreenPushMs, reducedMotion = true) is SnapSpec)
        val tween = DjMotion.quickTween<Float>(DjMotion.TabSwitchMs, reducedMotion = false)
        assertTrue(tween is TweenSpec)
        assertEquals(DjMotion.TabSwitchMs, (tween as TweenSpec).durationMillis)
    }

    @Test
    fun springsCollapseToSnapOnReducedMotion() {
        assertTrue(DjMotion.pressSpring<Float>(reducedMotion = true) is SnapSpec)
        assertTrue(DjMotion.bounceCheckSpring<Float>(reducedMotion = true) is SnapSpec)
        assertTrue(DjMotion.listPlacementSpring<Float>(reducedMotion = true) is SnapSpec)

        assertTrue(DjMotion.pressSpring<Float>(reducedMotion = false) is SpringSpec)
        assertTrue(DjMotion.bounceCheckSpring<Float>(reducedMotion = false) is SpringSpec)
        assertTrue(DjMotion.listPlacementSpring<Float>(reducedMotion = false) is SpringSpec)
    }

    @Test
    fun miniPlayerSwipeDirectionComputesThresholdCorrectly() {
        assertEquals(-1, miniPlayerSwipeDirection(offsetPx = -44f, thresholdPx = 44f))
        assertEquals(-1, miniPlayerSwipeDirection(offsetPx = -72f, thresholdPx = 44f))
        assertEquals(1, miniPlayerSwipeDirection(offsetPx = 44f, thresholdPx = 44f))
        assertEquals(1, miniPlayerSwipeDirection(offsetPx = 60f, thresholdPx = 44f))
        assertEquals(0, miniPlayerSwipeDirection(offsetPx = -43.9f, thresholdPx = 44f))
        assertEquals(0, miniPlayerSwipeDirection(offsetPx = 20f, thresholdPx = 44f))
        assertEquals(0, miniPlayerSwipeDirection(offsetPx = -50f, thresholdPx = 0f))
    }

    @Test
    fun myTagStepProgressMonotonicFromFirstToLast() {
        assertEquals(0.2f, myTagStepProgress(MyTagStep.GENRE), 0.001f)
        assertEquals(0.4f, myTagStepProgress(MyTagStep.ENERGY), 0.001f)
        assertEquals(0.6f, myTagStepProgress(MyTagStep.VOCAL), 0.001f)
        assertEquals(0.8f, myTagStepProgress(MyTagStep.STATUS), 0.001f)
        assertEquals(1.0f, myTagStepProgress(MyTagStep.SUMMARY), 0.001f)
    }
}
