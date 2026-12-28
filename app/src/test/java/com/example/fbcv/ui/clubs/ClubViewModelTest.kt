package com.example.fbcv.ui.clubs

import com.example.fbcv.data.ApiResult
import com.example.fbcv.data.ClubRepository
import com.example.fbcv.ui.screens.clubs.ClubViewModel
import com.example.fbcv.ui.screens.clubs.Load
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClubViewModelTest {

    private val api = FakeClubApi()

    private fun viewModel(today: String = "2026-12") =
        ClubViewModel(ClubRepository(api), "club-1", today)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadsClubStatsOfTheFirstTeamAndMatches() {
        api.matches = listOf(match("2026-12-06"))

        val state = viewModel().state.value

        assertEquals("CB Turia", (state.club as Load.Ready).data.nombre)
        assertEquals("eq-1", state.teamId)
        assertEquals(listOf<String?>("eq-1"), api.statsRequests)
        assertTrue(state.stats is Load.Ready)
        assertEquals(1, state.monthMatches.size)
    }

    @Test
    fun choosingATeamReloadsItsStats() {
        val viewModel = viewModel()

        viewModel.selectTeam("eq-2")

        assertEquals("eq-2", viewModel.state.value.teamId)
        assertEquals("eq-2", (viewModel.state.value.stats as Load.Ready).data.equipo)
    }

    @Test
    fun calendarStartsAtTheLastMonthPlayedWhenThisOneIsEmpty() {
        api.matches = listOf(match("2026-10-04"), match("2026-11-08"))

        assertEquals("2026-11", viewModel(today = "2027-02").state.value.month)
    }

    @Test
    fun calendarStartsAtTheFirstMonthWhenAllAreInTheFuture() {
        api.matches = listOf(match("2027-01-10"))

        assertEquals("2027-01", viewModel(today = "2026-12").state.value.month)
    }

    @Test
    fun monthArrowsCrossTheYearAndFilterMatches() {
        api.matches = listOf(match("2026-12-06"), match("2027-01-10"))
        val viewModel = viewModel()

        viewModel.nextMonth()

        assertEquals("2027-01", viewModel.state.value.month)
        assertEquals("2027-01-10", viewModel.state.value.monthMatches.single().fecha)

        viewModel.previousMonth()

        assertEquals("2026-12", viewModel.state.value.month)
    }

    @Test
    fun retryReloadsWhatFailed() {
        api.offline = true
        val viewModel = viewModel()
        assertEquals(Load.Error(ApiResult.ERROR_CONNECTION), viewModel.state.value.club)

        api.offline = false
        viewModel.retry()

        assertTrue(viewModel.state.value.club is Load.Ready)
        assertTrue(viewModel.state.value.stats is Load.Ready)
        assertTrue(viewModel.state.value.matches is Load.Ready)
    }
}
