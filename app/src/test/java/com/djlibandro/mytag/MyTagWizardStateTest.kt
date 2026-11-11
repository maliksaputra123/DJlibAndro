package com.djlibandro.mytag

import com.djlibandro.ui.mytag.StepTapDebouncer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression and verification test for Bug B2 (MyTag Wizard state observability & persistence).
 */
class MyTagWizardStateTest {

    @Test
    fun testGenreWizard_firstAnswerUpdatesStateSynchronously() {
        val wizard = GenreWizard()
        val q1 = wizard.current
        assertNotNull(q1)
        assertEquals("Sample", q1?.ruleName)
        assertEquals(0, q1?.questionIndex)

        // Answering Ya to Question 1 must immediately update internal questionIndex state
        wizard.answer(true)
        val q2 = wizard.current
        assertNotNull(q2)
        assertEquals("Sample", q2?.ruleName)
        assertEquals(1, q2?.questionIndex)
        assertEquals(1, wizard.yesCountInCurrentRule)
        assertNull(wizard.result)
    }

    @Test
    fun testGenreWizard_preservesStateAcrossRestore() {
        val wizard = GenreWizard()
        wizard.answer(true) // Sample Q0 -> Q1
        assertEquals(1, wizard.questionIndex)

        // Simulate save and restore
        val saved = listOf(wizard.ruleIndex, wizard.questionIndex, wizard.yesCountInCurrentRule, wizard.result)
        val restored = GenreWizard(
            initialRuleIndex = saved[0] as Int,
            initialQuestionIndex = saved[1] as Int,
            initialYesCount = saved[2] as Int,
            initialResult = saved[3] as String?
        )

        assertEquals(wizard.questionIndex, restored.questionIndex)
        assertEquals(wizard.ruleIndex, restored.ruleIndex)
        assertEquals(wizard.yesCountInCurrentRule, restored.yesCountInCurrentRule)
        assertEquals(wizard.current?.text, restored.current?.text)
    }

    @Test
    fun testVocalWizard_firstNoUpdatesStateSynchronously() {
        val wizard = VocalWizard()
        val q1 = wizard.current
        assertNotNull(q1)
        assertEquals("Instrumental", q1?.ruleName)
        assertEquals(0, q1?.questionIndex)

        // Answering Tidak to Question 1 must advance questionIndex immediately
        wizard.answer(false)
        val q2 = wizard.current
        assertNotNull(q2)
        assertEquals("Indo", q2?.ruleName)
        assertEquals(1, q2?.questionIndex)
        assertNull(wizard.result)
        assertFalse(wizard.isCompleted)
    }

    @Test
    fun testVocalWizard_preservesStateAcrossRestore() {
        val wizard = VocalWizard()
        wizard.answer(false) // Instrumental -> Indo
        wizard.answer(false) // Indo -> Rap
        assertEquals(2, wizard.currentIndex)

        // Simulate save and restore
        val saved = listOf(wizard.currentIndex, wizard.result, wizard.isCompleted)
        val restored = VocalWizard(
            initialCurrentIndex = saved[0] as Int,
            initialResult = saved[1] as String?,
            initialIsCompleted = saved[2] as Boolean
        )

        assertEquals(wizard.currentIndex, restored.currentIndex)
        assertEquals(wizard.result, restored.result)
        assertEquals(wizard.isCompleted, restored.isCompleted)
        assertEquals(wizard.current?.text, restored.current?.text)
    }

    @Test
    fun testStepTapDebouncer_blocksDuplicateSameStepWithin200ms_andImmediateBounce_allowsNextStepAfter140ms() {
        var fakeNow = 1_000L
        val debouncer = StepTapDebouncer(windowMs = 200L, crossStepBounceMs = 140L, nowMs = { fakeNow })

        // First tap on step 0 accepted immediately
        assertTrue(debouncer.allow("genre_Sample_0"))

        // Second tap on SAME step 0 at +20ms and +160ms ignored (< 200ms)
        fakeNow = 1_020L
        assertFalse(debouncer.allow("genre_Sample_0"))
        fakeNow = 1_160L
        assertFalse(debouncer.allow("genre_Sample_0"))

        // Accidental double-tap bounce at +20ms even after 16ms recomposition to step 1 is still ignored
        fakeNow = 1_020L
        assertFalse(debouncer.allow("genre_Sample_1"))

        // Legitimate fast tap on DIFFERENT step 1 at +150ms (< 200ms) accepted immediately
        fakeNow = 1_150L
        assertTrue(debouncer.allow("genre_Sample_1"))

        // Same step 1 within 200ms of 1_150 still ignored; >= 200ms accepted
        fakeNow = 1_300L
        assertFalse(debouncer.allow("genre_Sample_1"))
        fakeNow = 1_350L
        assertTrue(debouncer.allow("genre_Sample_1"))
    }
}
