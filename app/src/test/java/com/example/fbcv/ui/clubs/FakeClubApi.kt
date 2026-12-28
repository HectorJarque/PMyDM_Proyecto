package com.example.fbcv.ui.clubs

import com.example.fbcv.data.remote.Club
import com.example.fbcv.data.remote.ClubApi
import com.example.fbcv.data.remote.ClubStats
import com.example.fbcv.data.remote.Match
import com.example.fbcv.data.remote.MatchTeam
import com.example.fbcv.data.remote.Shooting
import com.example.fbcv.data.remote.Team
import java.io.IOException

/** Sustituye a la red y apunta lo que se le pide. */
class FakeClubApi : ClubApi {
    var offline = false
    var matches = emptyList<Match>()
    var teams = listOf(Team("eq-1", "Junior"), Team("eq-2", "Cadete"))
    val searches = mutableListOf<String>()
    val statsRequests = mutableListOf<String?>()

    private fun check() {
        if (offline) throw IOException("sin red")
    }

    override suspend fun search(nombre: String): List<Club> {
        searches += nombre
        check()
        return listOf(Club("club-1", "CB $nombre"))
    }

    override suspend fun club(id: String): Club {
        check()
        return Club(id, "CB Turia", equipos = teams)
    }

    override suspend fun stats(id: String, equipoId: String?): ClubStats {
        statsRequests += equipoId
        check()
        val none = Shooting(0, 0, 0)
        return ClubStats(equipoId.orEmpty(), 0, 0, 0, 0, 0, 0, 0, none, none, none, emptyList())
    }

    override suspend fun matches(id: String): List<Match> {
        check()
        return matches
    }
}

fun match(fecha: String) =
    Match(fecha, MatchTeam(nombre = "A"), MatchTeam(nombre = "B"), fecha = fecha, hora = "12:00")
