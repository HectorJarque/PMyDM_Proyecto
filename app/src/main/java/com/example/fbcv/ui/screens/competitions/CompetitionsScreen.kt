package com.example.fbcv.ui.screens.competitions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fbcv.BuildConfig
import com.example.fbcv.data.CompetitionRepository
import com.example.fbcv.data.remote.Competition
import com.example.fbcv.data.remote.CompetitionApi
import com.example.fbcv.ui.screens.PollingContent
import com.example.fbcv.ui.screens.PollingViewModel
import com.example.fbcv.ui.screens.clubs.Message
import com.example.fbcv.ui.screens.clubs.SectionHeader
import com.example.fbcv.ui.theme.FbcvBlue

@Composable
fun CompetitionsScreen(
    onCompetition: (String) -> Unit,
    viewModel: PollingViewModel<List<Competition>> = viewModel {
        val repository = CompetitionRepository(CompetitionApi.create(BuildConfig.API_URL))
        PollingViewModel { repository.competitions() }
    }
) {
    // Lo elegido hasta ahora; se conserva al volver desde la clasificación.
    var chosen by rememberSaveable(
        stateSaver = listSaver<List<String>, String>(save = { it }, restore = { it })
    ) { mutableStateOf(emptyList()) }

    PollingContent(viewModel) { all ->
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Message("Selecciona el tipo, la competición, la categoría, la fase y el grupo")

            chosen.forEachIndexed { index, value ->
                // Pulsar un paso ya elegido vuelve a él.
                SectionHeader(STEPS[index].first)
                Option(value, selected = true) { chosen = chosen.take(index) }
            }

            if (chosen.size < STEPS.size) {
                SectionHeader(STEPS[chosen.size].first)
                optionsFor(all, chosen).forEach { option ->
                    Option(option) {
                        val next = chosen + option
                        val competition = competitionFor(all, next)
                        // El último paso no se guarda: al volver se puede elegir otro grupo.
                        if (competition != null) onCompetition(competition.id) else chosen = next
                    }
                }
            }
        }
    }
}

@Composable
private fun Option(text: String, selected: Boolean = false, onClick: () -> Unit) {
    Text(
        text = text,
        color = FbcvBlue,
        fontSize = 14.sp,
        fontWeight = if (selected) FontWeight.Normal else FontWeight.Bold,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp, 14.dp)
    )
    HorizontalDivider()
}
