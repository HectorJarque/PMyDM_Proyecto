package com.example.fbcv.data

import com.example.fbcv.data.remote.ClubApi
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class ClubRepositoryTest {

    private val server = MockWebServer()
    private lateinit var repository: ClubRepository

    @Before
    fun setUp() {
        server.start()
        repository = ClubRepository(ClubApi.create(server.url("/").toString()))
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun respond(body: String, code: Int = 200) {
        server.enqueue(
            MockResponse().setResponseCode(code)
                .setHeader("Content-Type", "application/json")
                .setBody(body)
        )
    }

    private fun <T> ApiResult<T>.data(): T = (this as ApiResult.Success<T>).data

    @Test
    fun searchSendsTheNameAsQuery() = runBlocking {
        respond("""[{"id":"club-1","nombre":"CB Turia Valencia","equipos":[]}]""")

        val clubs = repository.search(" turia ").data()

        assertEquals("CB Turia Valencia", clubs.single().nombre)
        assertEquals("/api/clubes?nombre=turia", server.takeRequest().path)
    }

    @Test
    fun clubReadsContactKitAndTeams() = runBlocking {
        respond(
            """{"id":"club-1","nombre":"CB Turia","escudo":null,
            "contacto":{"persona":"Ana","telefono":"600","email":"a@b.es"},
            "equipacion":{"camiseta":"Azul","pantalones":"Blanco"},
            "equipos":[{"equipoId":"eq-1","nombre":"Junior","categoria":"Junior M","grupo":"Gr A"}]}"""
        )

        val club = repository.club("club-1").data()

        assertEquals("Ana", club.contacto?.persona)
        assertEquals("Blanco", club.equipacion?.pantalones)
        assertEquals("Gr A", club.equipos.single().grupo)
        assertEquals("/api/clubes/club-1", server.takeRequest().path)
    }

    @Test
    fun statsAsksForTheChosenTeam() = runBlocking {
        respond(
            """{"equipo":"Junior","partidos":8,"victorias":7,"derrotas":1,
            "puntosFavor":564,"puntosFavorPorPartido":71,"puntosContra":478,"puntosContraPorPartido":60,
            "tirosLibres":{"aciertos":96,"intentos":124,"porcentaje":77},
            "tiros2":{"aciertos":1,"intentos":2,"porcentaje":50},
            "tiros3":{"aciertos":0,"intentos":0,"porcentaje":0},
            "jugadores":[{"id":"j1","nombre":"Dani","estadisticas":{"partidosJugados":8,"puntosTotales":149,"minutosTotales":224,"minutosPorPartido":28}}]}"""
        )

        val stats = repository.stats("club-1", "eq-1").data()

        assertEquals(77, stats.tirosLibres.porcentaje)
        assertEquals(149, stats.jugadores.single().estadisticas.puntosTotales)
        assertEquals("/api/clubes/club-1/estadisticas?equipoId=eq-1", server.takeRequest().path)
    }

    @Test
    fun matchesReadScoreAndVenue() = runBlocking {
        respond(
            """[{"id":"p1","local":{"clubId":"club-1","nombre":"A"},"visitante":{"nombre":"B"},
            "puntosLocal":72,"puntosVisitante":null,"fecha":"2026-11-08","hora":"12:00",
            "pabellon":{"nombre":"Pab","direccion":"C/ 1"},"enDirecto":false}]"""
        )

        val match = repository.matches("club-1").data().single()

        assertEquals(72, match.puntosLocal)
        assertNull(match.puntosVisitante)
        assertEquals("Pab", match.pabellon?.nombre)
        assertEquals("/api/clubes/club-1/partidos", server.takeRequest().path)
    }

    @Test
    fun serverMessageReachesTheCaller() = runBlocking {
        respond("""{"mensaje":"El equipo no tiene estadísticas"}""", 404)

        val result = repository.stats("club-1", null)

        assertEquals(ApiResult.Failure("El equipo no tiene estadísticas"), result)
    }
}
