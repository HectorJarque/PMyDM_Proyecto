package com.example.fbcv.ui.screens.live

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fbcv.BuildConfig
import com.example.fbcv.data.MatchRepository
import com.example.fbcv.data.remote.Match
import com.example.fbcv.data.remote.MatchApi
import com.example.fbcv.ui.screens.LIVE_REFRESH_MS
import com.example.fbcv.ui.screens.PollingContent
import com.example.fbcv.ui.screens.PollingViewModel
import com.example.fbcv.ui.screens.clubs.MatchCard
import com.example.fbcv.ui.screens.clubs.Message
import com.example.fbcv.ui.screens.clubs.SectionHeader

@Composable
fun LiveScreen(
    onMatch: (String) -> Unit,
    viewModel: PollingViewModel<List<Match>> = viewModel {
        val repository = MatchRepository(MatchApi.create(BuildConfig.API_URL))
        PollingViewModel { repository.live() }
    }
) {
    var query by rememberSaveable { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Buscar por club, equipo o categoría") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )
        SectionHeader("EN DIRECTO")

        PollingContent(viewModel, everyMs = LIVE_REFRESH_MS) { matches ->
            val visible = filterMatches(matches, query)
            when {
                matches.isEmpty() -> Message("No hay partidos en directo ahora mismo")
                visible.isEmpty() -> Message("Ningún partido coincide con la búsqueda")
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(visible, key = { it.id }) { MatchCard(it, onClick = { onMatch(it.id) }) }
                }
            }
        }
    }
}
