package com.example.fbcv.ui.screens.clubs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fbcv.BuildConfig
import com.example.fbcv.data.ClubRepository
import com.example.fbcv.data.remote.ClubApi

@Composable
fun ClubSearchScreen(
    onClub: (String) -> Unit,
    viewModel: ClubSearchViewModel = viewModel {
        ClubSearchViewModel(ClubRepository(ClubApi.create(BuildConfig.API_URL)))
    }
) {
    val state by viewModel.state.collectAsState()
    var query by rememberSaveable { mutableStateOf(state.query) }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                viewModel.onQueryChange(it)
            },
            placeholder = { Text("Buscar club...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )

        val results = state.results
        val error = state.error
        when {
            state.loading -> Spinner()
            error != null -> Message(error, viewModel::retry)
            results == null -> Message("Introduce el nombre del club")
            results.isEmpty() -> Message("No hay ningún club con ese nombre")
            else -> LazyColumn {
                items(results, key = { it.id }) { club ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onClub(club.id) }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Crest(club.nombre)
                        Spacer(Modifier.width(16.dp))
                        Text(club.nombre, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}
