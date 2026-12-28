package com.example.fbcv.ui.live

import com.example.fbcv.data.remote.Match
import com.example.fbcv.data.remote.MatchPlayer
import com.example.fbcv.data.remote.MatchTeam
import com.example.fbcv.data.remote.Shooting
import com.example.fbcv.data.remote.Tally
import com.example.fbcv.ui.screens.live.filterMatches
import com.example.fbcv.ui.screens.live.total
import org.junit.Assert.assertEquals
import org.junit.Test

class MatchLogicTest {

    private val junior = Match("p1", MatchTeam(nombre = "CB Turia"), MatchTeam(nombre = "CB Horta"),
        fecha = "2026-11-27", hora = "12:00", categoria = "Junior Masculino")
    private val cadet = Match("p2", MatchTeam(nombre = "CB Mislata"), MatchTeam(nombre = "CB Sagunt"),
        fecha = "2026-11-27", hora = "12:30", categoria = "Cadete Femenino")

    @Test
    fun filtersByEitherTeamOrCategoryIgnoringCase() {
        val all = listOf(junior, cadet)

        assertEquals(listOf(junior), filterMatches(all, "horta"))
        assertEquals(listOf(cadet), filterMatches(all, " cadete "))
        assertEquals(all, filterMatches(all, ""))
    }

    @Test
    fun teamShootingAddsUpThePlayers() {
        fun player(made: Int, tried: Int) =
            MatchPlayer("x", 0, 0, Tally(made, tried), Tally(0, 0), Tally(0, 0))

        val players = listOf(player(1, 2), player(1, 1))

        assertEquals(Shooting(2, 3, 67), total(players.map { it.tirosLibres }))
        assertEquals(Shooting(0, 0, 0), total(players.map { it.tiros2 }))
    }
}
