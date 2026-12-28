package com.example.fbcv.ui.screens.competitions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fbcv.BuildConfig
import com.example.fbcv.data.CompetitionRepository
import com.example.fbcv.data.Standings
import com.example.fbcv.data.remote.CompetitionApi
import com.example.fbcv.ui.screens.PollingContent
import com.example.fbcv.ui.screens.PollingViewModel
import com.example.fbcv.ui.screens.clubs.SectionHeader
import com.example.fbcv.ui.theme.FbcvBlue

@Composable
fun StandingsScreen(
    competitionId: String,
    viewModel: PollingViewModel<Standings> = viewModel {
        val repository = CompetitionRepository(CompetitionApi.create(BuildConfig.API_URL))
        PollingViewModel { repository.standings(competitionId) }
    }
) {
    PollingContent(viewModel) { standings ->
        val competition = standings.competition
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                SectionHeader("${competition.nombre}\n${competition.fase} - ${competition.grupo}")
                TableRow("", "EQUIPO", listOf("PJ", "G", "P", "PF", "PC", "PTS"), header = true)
            }
            itemsIndexed(standings.rows) { index, row ->
                TableRow(
                    "${index + 1}",
                    row.equipo,
                    listOf(row.partidos, row.victorias, row.derrotas, row.puntosFavor, row.puntosContra, row.puntos)
                        .map { it.toString() }
                )
                HorizontalDivider()
            }
        }
    }
}

@Composable
private fun TableRow(position: String, team: String, values: List<String>, header: Boolean = false) {
    val color = if (header) Color.White else Color.Unspecified
    Row(
        Modifier.fillMaxWidth()
            .background(if (header) FbcvBlue else Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Text(position, color = color, fontSize = 12.sp, modifier = Modifier.width(20.dp))
        Text(team, color = color, fontSize = 12.sp, modifier = Modifier.weight(1f))
        values.forEach {
            Text(it, color = color, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.width(34.dp))
        }
    }
}
