package com.example.fbcv.ui.screens.live

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fbcv.BuildConfig
import com.example.fbcv.data.MatchRepository
import com.example.fbcv.data.remote.Match
import com.example.fbcv.data.remote.MatchApi
import com.example.fbcv.data.remote.TeamMatchStats
import com.example.fbcv.ui.screens.LIVE_REFRESH_MS
import com.example.fbcv.ui.screens.PollingContent
import com.example.fbcv.ui.screens.PollingViewModel
import com.example.fbcv.ui.screens.clubs.MatchCard
import com.example.fbcv.ui.screens.clubs.Message
import com.example.fbcv.ui.screens.clubs.PlayerRow
import com.example.fbcv.ui.screens.clubs.SectionHeader
import com.example.fbcv.ui.screens.clubs.ShootingRing

@Composable
fun MatchScreen(
    matchId: String,
    viewModel: PollingViewModel<Match> = viewModel {
        val repository = MatchRepository(MatchApi.create(BuildConfig.API_URL))
        PollingViewModel { repository.match(matchId) }
    }
) {
    PollingContent(viewModel, everyMs = LIVE_REFRESH_MS) { match ->
        LazyColumn(Modifier.fillMaxSize()) {
            item { MatchCard(match) }
            val stats = match.estadisticas
            if (stats == null) {
                item { Message("Todavía no hay estadísticas de este partido") }
            } else {
                item { TeamStats(match.local.nombre, stats.local) }
                item { TeamStats(match.visitante.nombre, stats.visitante) }
            }
        }
    }
}

@Composable
private fun TeamStats(name: String, team: TeamMatchStats) {
    SectionHeader(name.uppercase())
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ShootingRing("TL", total(team.jugadores.map { it.tirosLibres }))
        ShootingRing("T2", total(team.jugadores.map { it.tiros2 }))
        ShootingRing("T3", total(team.jugadores.map { it.tiros3 }))
    }
    PlayerRow("JUGADOR/A", listOf("PTS", "MIN", "TL", "T2", "T3"), header = true)
    team.jugadores.sortedByDescending { it.puntos }.forEach { player ->
        PlayerRow(
            player.nombre,
            listOf("${player.puntos}", "${player.minutos}") +
                listOf(player.tirosLibres, player.tiros2, player.tiros3).map { "${it.aciertos}/${it.intentos}" }
        )
        HorizontalDivider()
    }
}
