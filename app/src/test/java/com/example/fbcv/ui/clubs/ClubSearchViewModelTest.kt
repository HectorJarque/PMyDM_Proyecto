package com.example.fbcv.ui.clubs

import com.example.fbcv.data.ApiResult
import com.example.fbcv.data.ClubRepository
import com.example.fbcv.ui.screens.clubs.ClubSearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ClubSearchViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val api = FakeClubApi()
    private lateinit var viewModel: ClubSearchViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = ClubSearchViewModel(ClubRepository(api))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onlySearchesWhenTypingStops() = runTest(dispatcher) {
        viewModel.onQueryChange("t")
        viewModel.onQueryChange("tu")
        viewModel.onQueryChange("tur")
        advanceUntilIdle()

        assertEquals(listOf("tur"), api.searches)
        assertEquals("CB tur", viewModel.state.value.results?.single()?.nombre)
    }

    @Test
    fun blankQueryClearsResultsWithoutAsking() = runTest(dispatcher) {
        viewModel.onQueryChange("tur")
        advanceUntilIdle()

        viewModel.onQueryChange("  ")
        advanceUntilIdle()

        assertNull(viewModel.state.value.results)
        assertEquals(1, api.searches.size)
    }

    @Test
    fun retryRepeatsAFailedSearch() = runTest(dispatcher) {
        api.offline = true
        viewModel.onQueryChange("tur")
        advanceUntilIdle()
        assertEquals(ApiResult.ERROR_CONNECTION, viewModel.state.value.error)

        api.offline = false
        viewModel.retry()
        advanceUntilIdle()

        assertNull(viewModel.state.value.error)
        assertEquals(1, viewModel.state.value.results?.size)
    }
}
