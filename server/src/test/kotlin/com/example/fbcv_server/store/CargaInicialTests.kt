package com.example.fbcv_server.store

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class CargaInicialTests {

    private val guardado = mutableListOf<String>()

    @Test
    fun `una coleccion vacia se rellena con los datos de ejemplo`() {
        cargarSiVacia(cuantos = 0, leer = { listOf("a", "b") }, guardar = { guardado += it })

        assertEquals(listOf("a", "b"), guardado)
    }

    @Test
    fun `si ya hay datos no se toca nada`() {
        cargarSiVacia(cuantos = 1, leer = { listOf("a") }, guardar = { guardado += it })

        assertEquals(emptyList(), guardado)
    }
}
