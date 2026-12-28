package com.example.fbcv.ui.competitions

import com.example.fbcv.data.remote.Competition
import com.example.fbcv.ui.screens.competitions.STEPS
import com.example.fbcv.ui.screens.competitions.competitionFor
import com.example.fbcv.ui.screens.competitions.optionsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CompetitionSelectionTest {

    private val all = listOf(
        Competition("c1", "FBCV", "Junior Autonómico", "Junior", "Regular", "A"),
        Competition("c2", "FBCV", "Junior Autonómico", "Junior", "Regular", "B"),
        Competition("c3", "LLIGA", "Liga Senior", "Senior", "Regular", "Único")
    )

    @Test
    fun firstStepOffersEachTypeOnce() {
        assertEquals(listOf("FBCV", "LLIGA"), optionsFor(all, emptyList()))
    }

    @Test
    fun laterStepsOnlyOfferWhatMatchesThePreviousChoices() {
        assertEquals(listOf("Liga Senior"), optionsFor(all, listOf("LLIGA")))
        assertEquals(listOf("A", "B"), optionsFor(all, listOf("FBCV", "Junior Autonómico", "Junior", "Regular")))
    }

    @Test
    fun competitionIsKnownOnlyWhenEveryStepIsChosen() {
        val chosen = listOf("FBCV", "Junior Autonómico", "Junior", "Regular", "B")

        assertEquals("c2", competitionFor(all, chosen)?.id)
        assertNull(competitionFor(all, chosen.take(STEPS.size - 1)))
    }
}
