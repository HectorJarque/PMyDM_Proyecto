package com.example.fbcv.ui.profile

import com.example.fbcv.data.PlayerProfile
import com.example.fbcv.data.ProfileStore
import com.example.fbcv.ui.screens.profile.ProfileViewModel
import com.example.fbcv.ui.screens.profile.validateProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val dispatcher = UnconfinedTestDispatcher()
    private val valid = PlayerProfile(nombre = "Ana", apellidos = "Prueba")

    private fun viewModel(dir: java.io.File = folder.root) =
        ProfileViewModel(ProfileStore(dir), { "u1" to "Ana" }, dispatcher)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun withoutAFileItStartsEditingWithTheAccountName() {
        val state = viewModel().state.value

        assertTrue(state.editing)
        assertEquals("Ana", state.profile?.nombre)
    }

    @Test
    fun withAFileItShowsTheCard() {
        ProfileStore(folder.root).save("u1", valid)

        val state = viewModel().state.value

        assertFalse(state.editing)
        assertEquals(valid, state.profile)
    }

    @Test
    fun savingValidDataWritesTheFileAndShowsTheCard() {
        val viewModel = viewModel()

        viewModel.save(valid.copy(club = " CB Turia "))

        assertFalse(viewModel.state.value.editing)
        assertEquals("CB Turia", ProfileStore(folder.root).load("u1")?.club)
    }

    @Test
    fun invalidDataIsNotWritten() {
        val viewModel = viewModel()

        viewModel.save(valid.copy(apellidos = ""))

        assertTrue(viewModel.state.value.editing)
        assertNotNull(viewModel.state.value.error)
        assertNull(ProfileStore(folder.root).load("u1"))
    }

    @Test
    fun aWriteFailureIsReported() {
        val notAFolder = folder.newFile("ocupado")
        val viewModel = viewModel(notAFolder)

        viewModel.save(valid)

        assertTrue(viewModel.state.value.editing)
        assertEquals(ProfileViewModel.ERROR_SAVE, viewModel.state.value.error)
    }

    @Test
    fun validatesDateAndNumberOnlyWhenFilledIn() {
        assertNull(validateProfile(valid))
        assertNull(validateProfile(valid.copy(fechaNacimiento = "29/02/2008", dorsal = "0")))
        assertNotNull(validateProfile(valid.copy(fechaNacimiento = "29/02/2009")))
        assertNotNull(validateProfile(valid.copy(fechaNacimiento = "2008-02-01")))
        assertNotNull(validateProfile(valid.copy(dorsal = "100")))
        assertNotNull(validateProfile(valid.copy(dorsal = "x")))
    }
}
