package com.example.fbcv_server.store

import org.junit.jupiter.api.Test
import org.springframework.core.io.support.PathMatchingResourcePatternResolver
import kotlin.test.assertEquals

class FicherosDeDatosTests {

    @Test
    fun `los nombres que se piden coinciden con los ficheros, mayusculas incluidas`() {
        // Windows no distingue mayúsculas, pero Linux y los .jar sí.
        val existentes = PathMatchingResourcePatternResolver()
            .getResources("classpath:datos/*.json")
            .map { it.filename!!.removeSuffix(".json") }
            .toSet()

        assertEquals(existentes, Ficheros.TODOS.toSet())
    }
}
