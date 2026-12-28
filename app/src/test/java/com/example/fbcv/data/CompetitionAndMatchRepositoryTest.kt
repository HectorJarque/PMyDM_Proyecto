package com.example.fbcv.data

import com.example.fbcv.data.remote.CompetitionApi
import com.example.fbcv.data.remote.MatchApi
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CompetitionAndMatchRepositoryTest {

    private val server = MockWebServer()
    private lateinit var url: String

    @Before
    fun setUp() {
        server.start()
        url = server.url("/").toString()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun respond(body: String) {
        server.enqueue(MockResponse().setHeader("Content-Type", "application/json").setBody(body))
    }

    private fun <T> ApiResult<T>.data(): T = (this as ApiResult.Success<T>).data

    @Test
    fun standingsBringTheCompetitionAndItsSortedTable() = runBlocking {
        respond("""{"id":"c1","tipo":"T","nombre":"Liga","categoria":"Senior","fase":"F","grupo":"A"}""")
        respond("""[{"equipo":"Uno","partidos":5,"victorias":4,"derrotas":1,"puntosFavor":390,"puntosContra":330,"puntos":9}]""")

        val standings = CompetitionRepository(CompetitionApi.create(url)).standings("c1").data()

        assertEquals("Liga", standings.competition.nombre)
        assertEquals(9, standings.rows.single().puntos)
        assertEquals("/api/competiciones/c1", server.takeRequest().path)
        assertEquals("/api/competiciones/c1/clasificacion", server.takeRequest().path)
    }

    @Test
    fun liveAsksOnlyForMatchesBeingPlayed() = runBlocking {
        respond("[]")

        MatchRepository(MatchApi.create(url)).live()

        assertEquals("/api/partidos?enDirecto=true", server.takeRequest().path)
    }

    @Test
    fun matchReadsPlayerStats() = runBlocking {
        respond(
            """{"id":"p1","local":{"nombre":"A"},"visitante":{"nombre":"B"},"fecha":"2026-11-27","hora":"12:00",
            "estadisticas":{"local":{"jugadores":[{"nombre":"Dani","puntos":7,"minutos":15,
            "tirosLibres":{"aciertos":0,"intentos":1},"tiros2":{"aciertos":2,"intentos":3},"tiros3":{"aciertos":1,"intentos":2}}]},
            "visitante":{"jugadores":[]}}}"""
        )

        val match = MatchRepository(MatchApi.create(url)).match("p1").data()

        assertEquals(3, match.estadisticas!!.local.jugadores.single().tiros2.intentos)
        assertEquals("/api/partidos/p1", server.takeRequest().path)
    }
}
