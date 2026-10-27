package com.djlibandro.mytag

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MyTagRulesTest {

    @Test
    fun testAllNoAnswers_fallsBackToPopDance() {
        val wizard = GenreWizard()
        while (wizard.current != null) {
            wizard.answer(false)
        }
        assertEquals("Pop/Dance", wizard.result)
    }

    @Test
    fun testSample_twoYes_immediatelySample_thirdQuestionNotAsked() {
        val wizard = GenreWizard()
        assertEquals("Sample", wizard.current?.ruleName)
        assertEquals(0, wizard.current?.questionIndex)

        // Question 1: Ya
        wizard.answer(true)
        assertEquals("Sample", wizard.current?.ruleName)
        assertEquals(1, wizard.current?.questionIndex)

        // Question 2: Ya
        wizard.answer(true)

        // Should complete immediately as Sample without asking question 3 (index 2)
        assertEquals("Sample", wizard.result)
        assertNull(wizard.current)
    }

    @Test
    fun testSampleTwoNo_skipsToJerseyClub_twoYesSelectsJerseyClub() {
        val wizard = GenreWizard()
        // Sample Q0: Tidak
        wizard.answer(false)
        assertEquals("Sample", wizard.current?.ruleName)
        // Sample Q1: Tidak -> impossible to reach 2 Ya (only 1 question left) -> skip to Jersey Club
        wizard.answer(false)
        assertEquals("Jersey Club", wizard.current?.ruleName)
        assertEquals(0, wizard.current?.questionIndex)

        // Jersey Q0: Ya
        wizard.answer(true)
        assertEquals("Jersey Club", wizard.current?.ruleName)
        assertEquals(1, wizard.current?.questionIndex)

        // Jersey Q1: Ya -> reaches 2 Ya -> finishes as Jersey Club, Q2 not asked
        wizard.answer(true)
        assertEquals("Jersey Club", wizard.result)
        assertNull(wizard.current)
    }

    @Test
    fun testPriority_sampleTakesPrecedenceOverLaterRules() {
        val wizard = GenreWizard()
        // Answer Yes to first two Sample questions
        wizard.answer(true)
        wizard.answer(true)
        assertEquals("Sample", wizard.result)
    }

    @Test
    fun testAfro_oneYesOutOfTwo_notAfro() {
        val wizard = GenreWizard()
        // Skip Sample, Jersey, Baile, UK Garage
        while (wizard.current?.ruleName != "Afro") {
            wizard.answer(false)
        }
        assertEquals("Afro", wizard.current?.ruleName)
        assertEquals(0, wizard.current?.questionIndex)

        // Afro Q0: Ya
        wizard.answer(true)
        assertEquals("Afro", wizard.current?.ruleName)
        assertEquals(1, wizard.current?.questionIndex)

        // Afro Q1: Tidak -> total Ya is 1 (< 2) -> should advance to Bass
        wizard.answer(false)
        assertEquals("Bass", wizard.current?.ruleName)
    }

    @Test
    fun testHouse_oneYesOutOfTwo_notHouse() {
        val wizard = GenreWizard()
        while (wizard.current?.ruleName != "House") {
            wizard.answer(false)
        }
        assertEquals("House", wizard.current?.ruleName)

        // House Q0: Ya
        wizard.answer(true)
        // House Q1: Tidak
        wizard.answer(false)
        // House requires 2 Ya, got only 1 -> advances to Hip-Hop
        assertEquals("Hip-Hop", wizard.current?.ruleName)
    }

    @Test
    fun testBreaks_twoYesSelectsBreaks_yesThenNoAdvances() {
        // Case 1: Ya, Ya -> Breaks
        val wizard1 = GenreWizard()
        while (wizard1.current?.ruleName != "Breaks") {
            wizard1.answer(false)
        }
        wizard1.answer(true)
        wizard1.answer(true)
        assertEquals("Breaks", wizard1.result)

        // Case 2: Ya, Tidak -> advances to House
        val wizard2 = GenreWizard()
        while (wizard2.current?.ruleName != "Breaks") {
            wizard2.answer(false)
        }
        wizard2.answer(true)
        wizard2.answer(false)
        assertEquals("House", wizard2.current?.ruleName)
    }

    @Test
    fun testBack_revertsToPreviousQuestionAndRemovesAnswer() {
        val wizard = GenreWizard()
        val q0 = wizard.current
        assertNotNull(q0)
        assertEquals("Sample", q0?.ruleName)
        assertEquals(0, q0?.questionIndex)

        wizard.answer(true)
        val q1 = wizard.current
        assertNotNull(q1)
        assertEquals("Sample", q1?.ruleName)
        assertEquals(1, q1?.questionIndex)

        // Call back()
        wizard.back()
        assertEquals(q0?.ruleName, wizard.current?.ruleName)
        assertEquals(q0?.questionIndex, wizard.current?.questionIndex)
        assertNull(wizard.result)

        // Also test back() after finishing
        wizard.answer(true)
        wizard.answer(true)
        assertEquals("Sample", wizard.result)
        assertNull(wizard.current)

        wizard.back()
        assertEquals("Sample", wizard.current?.ruleName)
        assertEquals(1, wizard.current?.questionIndex)
        assertNull(wizard.result)
    }

    @Test
    fun testVocalWizard_noThenYes_selectsIndo() {
        val wizard = VocalWizard()
        // Q0: Instrumental -> No
        wizard.answer(false)
        // Q1: Indo -> Yes
        wizard.answer(true)

        assertEquals("Indo", wizard.result)
        assertNull(wizard.current)
    }

    @Test
    fun testVocalWizard_allNo_resultsInNull() {
        val wizard = VocalWizard()
        while (wizard.current != null) {
            wizard.answer(false)
        }
        assertNull(wizard.result)
        assertNull(wizard.current)
    }

    @Test
    fun testVocalWizard_firstYesWins() {
        val wizard = VocalWizard()
        // Instrumental: Yes -> finishes immediately
        wizard.answer(true)
        assertEquals("Instrumental", wizard.result)
        assertNull(wizard.current)
    }

    @Test
    fun testVocalWizard_back_revertsAnswer() {
        val wizard = VocalWizard()
        wizard.answer(false) // Instrumental -> No
        assertEquals("Indo", wizard.current?.ruleName)

        wizard.back()
        assertEquals("Instrumental", wizard.current?.ruleName)
    }

    @Test
    fun testUKGarage_fourQuestions_reachTwoYesOnLastQuestion() {
        val wizard = GenreWizard()
        // Skip Sample, Jersey, Baile
        while (wizard.current?.ruleName != "UK Garage") {
            wizard.answer(false)
        }
        assertEquals("UK Garage", wizard.current?.ruleName)
        assertEquals(0, wizard.current?.questionIndex)

        // Q0: Tidak
        wizard.answer(false)
        assertEquals(1, wizard.current?.questionIndex)

        // Q1: Ya
        wizard.answer(true)
        assertEquals(2, wizard.current?.questionIndex)

        // Q2: Tidak
        wizard.answer(false)
        assertEquals(3, wizard.current?.questionIndex)

        // Q3: Ya -> reaches 2 Yes!
        wizard.answer(true)
        assertEquals("UK Garage", wizard.result)
        assertNull(wizard.current)
    }

    @Test
    fun testUKGarage_fourQuestions_failsOnLastQuestion_advancesToAfro() {
        val wizard = GenreWizard()
        while (wizard.current?.ruleName != "UK Garage") {
            wizard.answer(false)
        }
        wizard.answer(false) // Q0: No
        wizard.answer(true)  // Q1: Yes
        wizard.answer(false) // Q2: No
        wizard.answer(false) // Q3: No -> cannot reach 2 Yes -> advances to Afro
        assertEquals("Afro", wizard.current?.ruleName)
        assertEquals(0, wizard.current?.questionIndex)
    }

    @Test
    fun testBaileMiami_threeQuestions_yesNoYesSelectsBaile() {
        val wizard = GenreWizard()
        while (wizard.current?.ruleName != "Baile/Miami") {
            wizard.answer(false)
        }
        wizard.answer(true)  // Q0: Yes
        wizard.answer(false) // Q1: No
        wizard.answer(true)  // Q2: Yes -> reaches 2 Yes
        assertEquals("Baile/Miami", wizard.result)
        assertNull(wizard.current)
    }

    @Test
    fun testGenreWizard_emptyHistoryBackAndPostCompletionAnswer_safe() {
        val wizard = GenreWizard()
        // Calling back on initial state
        wizard.back()
        assertEquals("Sample", wizard.current?.ruleName)

        // Complete the wizard
        wizard.answer(true)
        wizard.answer(true)
        assertEquals("Sample", wizard.result)

        // Calling answer after completion
        wizard.answer(false)
        assertEquals("Sample", wizard.result)
        assertNull(wizard.current)
    }

    @Test
    fun testVocalWizard_emptyHistoryBackAndPostCompletionAnswer_safe() {
        val wizard = VocalWizard()
        wizard.back()
        assertEquals("Instrumental", wizard.current?.ruleName)

        wizard.answer(true)
        assertEquals("Instrumental", wizard.result)

        wizard.answer(false)
        assertEquals("Instrumental", wizard.result)
        assertNull(wizard.current)
    }

    @Test
    fun testVocalWizard_fifthOptionPopSelected() {
        val wizard = VocalWizard()
        wizard.answer(false) // Instrumental: No
        wizard.answer(false) // Indo: No
        wizard.answer(false) // Rap: No
        wizard.answer(false) // R&B: No
        wizard.answer(true)  // Pop: Yes
        assertEquals("Pop", wizard.result)
        assertNull(wizard.current)
    }
}
