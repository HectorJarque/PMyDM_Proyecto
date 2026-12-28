package com.example.fbcv.ui.login

import com.example.fbcv.data.AuthRepository
import com.example.fbcv.data.User
import com.example.fbcv.data.remote.AuthApi
import com.example.fbcv.data.remote.LoginRequest
import com.example.fbcv.data.remote.RegisterRequest
import com.example.fbcv.ui.screens.login.LoginViewModel
import com.example.fbcv.util.AuthValidator
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    /** Sustituye a la red: la respuesta llega cuando el test quiere. */
    private class FakeAuthApi : AuthApi {
        val response = CompletableDeferred<User>()
        var calls = 0

        override suspend fun login(request: LoginRequest): User {
            calls++
            return response.await()
        }

        override suspend fun register(request: RegisterRequest): User {
            calls++
            return response.await()
        }
    }

    private val api = FakeAuthApi()
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = LoginViewModel(AuthRepository(api))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun invalidDataNeverReachesTheServer() {
        viewModel.submit(registering = false, name = "", email = "mal", password = "secreto1")

        assertEquals(AuthValidator.ERROR_EMAIL, viewModel.state.value.error)
        assertEquals(0, api.calls)
    }

    @Test
    fun isLoadingWhileWaitingAndIgnoresASecondTap() {
        viewModel.submit(false, "", "ana@ejemplo.com", "secreto1")
        viewModel.submit(false, "", "ana@ejemplo.com", "secreto1")

        assertTrue(viewModel.state.value.loading)
        assertEquals(1, api.calls)
    }

    @Test
    fun successExposesTheUser() {
        val user = User("u1", "Ana", "ana@ejemplo.com")
        viewModel.submit(true, "Ana", "ana@ejemplo.com", "secreto1")

        api.response.complete(user)

        assertEquals(user, viewModel.state.value.user)
        assertNull(viewModel.state.value.error)
    }

    @Test
    fun failureShowsErrorAndStopsLoading() {
        viewModel.submit(false, "", "ana@ejemplo.com", "secreto1")

        api.response.completeExceptionally(java.io.IOException("sin red"))

        assertEquals(AuthRepository.ERROR_CONNECTION, viewModel.state.value.error)
        assertFalse(viewModel.state.value.loading)
    }

    @Test
    fun clearErrorRemovesTheMessage() {
        viewModel.submit(false, "", "mal", "secreto1")

        viewModel.clearError()

        assertNull(viewModel.state.value.error)
    }
}
