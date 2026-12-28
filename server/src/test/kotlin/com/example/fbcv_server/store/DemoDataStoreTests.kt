package com.example.fbcv_server.store

import org.junit.jupiter.api.Test
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.kotlinModule
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DemoDataStoreTests {

    private val datos = DemoDataStore(JsonMapper.builder().addModule(kotlinModule()).build())

    @Test
    fun `los partidos con resultado tienen estadisticas que cuadran con el marcador`() {
        val jugados = datos.partidos().filter { it.puntosLocal != null }
        assertTrue(jugados.isNotEmpty())

        jugados.forEach { partido ->
            val stats = assertNotNull(partido.estadisticas, "sin estadísticas: ${partido.id}")
            listOf(
                Triple(stats.local, partido.local, partido.puntosLocal),
                Triple(stats.visitante, partido.visitante, partido.puntosVisitante)
            ).forEach { (equipo, datosEquipo, marcador) ->
                assertEquals(marcador, equipo.jugadores.sumOf { it.puntos }, partido.id)
                val plantilla = datos.jugadoresDeClub(datosEquipo.clubId!!).map { it.nombre }
                equipo.jugadores.forEach { j ->
                    assertTrue(j.nombre in plantilla, "${j.nombre} no es de ${datosEquipo.nombre}")
                    assertEquals(
                        j.puntos,
                        j.tirosLibres.aciertos + 2 * j.tiros2.aciertos + 3 * j.tiros3.aciertos,
                        "${partido.id} ${j.nombre}"
                    )
                    listOf(j.tirosLibres, j.tiros2, j.tiros3).forEach { assertTrue(it.aciertos <= it.intentos) }
                }
            }
        }
    }

    @Test
    fun `los partidos sin jugar no tienen estadisticas`() {
        datos.partidos().filter { it.puntosLocal == null }.forEach { assertNull(it.estadisticas) }
    }
}
