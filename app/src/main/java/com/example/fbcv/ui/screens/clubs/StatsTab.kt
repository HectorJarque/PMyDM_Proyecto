package com.example.fbcv.ui.screens.clubs

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fbcv.data.remote.ClubStats
import com.example.fbcv.data.remote.Shooting
import com.example.fbcv.ui.theme.FbcvBlue
import com.example.fbcv.ui.theme.FbcvGrey

private val MadeColor = Color(0xFF9CCC00)
private val MissedColor = Color(0xFFE5243B)

@Composable
fun StatsTab(state: ClubState, onTeam: (String) -> Unit, onRetry: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        val teams = (state.club as? Load.Ready)?.data?.equipos.orEmpty()
        if (teams.size > 1) {
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(teams, key = { it.equipoId }) { team ->
                    FilterChip(
                        selected = team.equipoId == state.teamId,
                        onClick = { onTeam(team.equipoId) },
                        label = { Text(team.nombre) }
                    )
                }
            }
        }
        LoadContent(state.stats, onRetry) { Stats(it) }
    }
}

@Composable
private fun Stats(stats: ClubStats) {
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Figures(
                "PARTIDOS" to stats.partidos,
                "VICTORIAS" to stats.victorias,
                "DERROTAS" to stats.derrotas
            )
            HorizontalDivider()
            Figures(
                "PF" to stats.puntosFavor,
                "PF/P" to stats.puntosFavorPorPartido,
                "PC" to stats.puntosContra,
                "PC/P" to stats.puntosContraPorPartido
            )
            SectionHeader("TIROS DEL EQUIPO")
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ShootingRing("TL", stats.tirosLibres)
                ShootingRing("T2", stats.tiros2)
                ShootingRing("T3", stats.tiros3)
            }
            SectionHeader("JUGADORES/AS")
            PlayerRow("JUGADOR/A", listOf("PJ", "PTS", "MIN", "MIN/P"), header = true)
        }
        items(stats.jugadores, key = { it.id }) { player ->
            val s = player.estadisticas
            PlayerRow(
                player.nombre,
                listOf(s.partidosJugados, s.puntosTotales, s.minutosTotales, s.minutosPorPartido)
                    .map { it.toString() }
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun Figures(vararg figures: Pair<String, Int>) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        figures.forEach { (label, value) ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(label, color = FbcvBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(value.toString(), color = FbcvBlue, fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun ShootingRing(label: String, shooting: Shooting) {
    Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(84.dp)) {
            val stroke = Stroke(width = 12.dp.toPx())
            // Sin intentos el aro queda gris; si no, rojo lo fallado y verde encima lo anotado.
            drawArc(if (shooting.intentos == 0) FbcvGrey else MissedColor, 0f, 360f, false, style = stroke)
            drawArc(MadeColor, -90f, 360f * shooting.porcentaje / 100f, false, style = stroke)
        }
        Text(
            "$label\n${shooting.porcentaje}%\n${shooting.aciertos}/${shooting.intentos}",
            textAlign = TextAlign.Center,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Bold,
            color = FbcvBlue
        )
    }
}

@Composable
fun PlayerRow(name: String, values: List<String>, header: Boolean = false) {
    val color = if (header) Color.White else Color.Unspecified
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(if (header) FbcvBlue else Color.Transparent)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, color = color, fontSize = 12.sp, modifier = Modifier.weight(1f))
        values.forEach {
            Text(
                it,
                color = color,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.size(width = 44.dp, height = 18.dp)
            )
        }
    }
}
