package com.example.fbcv.ui.live

import com.example.fbcv.data.ApiResult
import com.example.fbcv.ui.screens.PollingViewModel
import com.example.fbcv.ui.screens.clubs.Load
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PollingViewModelTest {

    private var next: ApiResult<Int> = ApiResult.Success(1)
    private var calls = 0

    private fun viewModel() = PollingViewModel { calls++; next }

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun startsLoadingAndRefreshBringsTheData() {
        val viewModel = viewModel()
        assertEquals(Load.Loading, viewModel.state.value.load)

        viewModel.refresh()

        assertEquals(Load.Ready(1), viewModel.state.value.load)
    }

    @Test
    fun aFailedRefreshKeepsTheLastDataAndMarksItStale() {
        val viewModel = viewModel()
        viewModel.refresh()

        next = ApiResult.Failure("sin red")
        viewModel.refresh()

        assertEquals(Load.Ready(1), viewModel.state.value.load)
        assertTrue(viewModel.state.value.stale)

        next = ApiResult.Success(2)
        viewModel.refresh()

        assertEquals(Load.Ready(2), viewModel.state.value.load)
        assertFalse(viewModel.state.value.stale)
    }

    @Test
    fun aFailureWithoutDataShowsTheError() {
        next = ApiResult.Failure("sin red")
        val viewModel = viewModel()

        viewModel.refresh()

        assertEquals(Load.Error("sin red"), viewModel.state.value.load)
    }

    @Test
    fun doesNotOverlapRequests() {
        val pending = CompletableDeferred<ApiResult<Int>>()
        var requests = 0
        val viewModel = PollingViewModel { requests++; pending.await() }

        viewModel.refresh()
        viewModel.refresh()

        assertEquals(1, requests)
    }
}
