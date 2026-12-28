package com.example.fbcv.ui.screens.clubs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fbcv.data.remote.Match
import com.example.fbcv.data.remote.MatchTeam
import com.example.fbcv.ui.theme.FbcvBlue
import com.example.fbcv.ui.theme.FbcvOrange

@Composable
fun CalendarTab(
    state: ClubState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onRetry: () -> Unit,
    onMatch: (String) -> Unit
) {
    LoadContent(state.matches, onRetry) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().background(FbcvBlue),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrevious) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Mes anterior", tint = Color.White)
                }
                Text(
                    monthName(state.month),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onNext) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Mes siguiente", tint = Color.White)
                }
            }

            if (state.monthMatches.isEmpty()) {
                Message("No hay partidos este mes")
            } else {
                LazyColumn {
                    items(state.monthMatches, key = { it.id }) { MatchCard(it, onClick = { onMatch(it.id) }) }
                }
            }
        }
    }
}

@Composable
fun MatchCard(match: Match, onClick: (() -> Unit)? = null) {
    val clickable = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Column(clickable.fillMaxWidth().padding(vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            TeamColumn(match.local, Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.Center) {
                    Score(match.puntosLocal)
                    Spacer(Modifier.width(16.dp))
                    Score(match.puntosVisitante)
                }
                Text(
                    "${displayDate(match.fecha)}\n${listOfNotNull(match.jornada, "${match.hora}h").joinToString(" ")}",
                    color = FbcvOrange,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                if (match.enDirecto) Text("EN DIRECTO", color = Color.Red, fontSize = 12.sp)
            }
            TeamColumn(match.visitante, Modifier.weight(1f))
        }
        val competition = listOfNotNull(match.categoria, match.fase).joinToString("\n")
        if (competition.isNotEmpty()) {
            Text(competition, fontSize = 12.sp, color = FbcvBlue, modifier = Modifier.padding(16.dp, 8.dp))
        }
        match.pabellon?.let { venue ->
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Place, contentDescription = null, tint = FbcvBlue)
                Spacer(Modifier.width(8.dp))
                Text(listOfNotNull(venue.nombre, venue.direccion).joinToString("\n"), fontSize = 12.sp)
            }
        }
    }
    HorizontalDivider(thickness = 2.dp, color = FbcvOrange)
}

@Composable
private fun TeamColumn(team: MatchTeam, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Crest(team.nombre)
        Text(team.nombre.uppercase(), fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun Score(points: Int?) {
    Text(points?.toString() ?: "-", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = FbcvBlue)
}
