package com.example.fbcv.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ProfileStoreTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val ana = PlayerProfile(nombre = "Ana", apellidos = "Prueba Pérez", dorsal = "7")

    @Test
    fun whatIsSavedIsReadBackByANewStore() {
        ProfileStore(folder.root).save("u1", ana)

        assertEquals(ana, ProfileStore(folder.root).load("u1"))
    }

    @Test
    fun thereIsNoProfileBeforeSaving() {
        assertNull(ProfileStore(folder.root).load("u1"))
    }

    @Test
    fun eachUserHasTheirOwnFile() {
        val store = ProfileStore(folder.root)
        store.save("u1", ana)

        assertNull(store.load("u2"))
    }

    @Test
    fun savingAgainReplacesTheProfile() {
        val store = ProfileStore(folder.root)
        store.save("u1", ana)

        store.save("u1", ana.copy(dorsal = "10"))

        assertEquals("10", store.load("u1")?.dorsal)
        assertEquals(1, folder.root.listFiles()!!.size)
    }

    @Test
    fun aDamagedFileCountsAsNoProfile() {
        folder.newFile("ficha_u1.json").writeText("{no es json")

        assertNull(ProfileStore(folder.root).load("u1"))
    }

    @Test
    fun missingFieldsAreReadAsEmpty() {
        folder.newFile("ficha_u1.json").writeText("""{"nombre":"Ana"}""")

        assertEquals("", ProfileStore(folder.root).load("u1")?.club)
    }
}
