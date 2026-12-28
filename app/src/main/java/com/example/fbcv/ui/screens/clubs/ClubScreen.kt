package com.example.fbcv.ui.screens.clubs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Tab
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fbcv.BuildConfig
import com.example.fbcv.data.ClubRepository
import com.example.fbcv.data.remote.Club
import com.example.fbcv.data.remote.ClubApi
import com.example.fbcv.ui.theme.FbcvBlue
import com.example.fbcv.ui.theme.FbcvOrange
import java.util.Calendar

private val TABS = listOf("DETALLE", "ESTADÍSTICA", "CALENDARIO")

private fun currentMonth(): String {
    val now = Calendar.getInstance()
    return "%04d-%02d".format(now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1)
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ClubScreen(
    clubId: String,
    onMatch: (String) -> Unit,
    onCompetition: (String) -> Unit,
    viewModel: ClubViewModel = viewModel {
        ClubViewModel(ClubRepository(ClubApi.create(BuildConfig.API_URL)), clubId, currentMonth())
    }
) {
    val state by viewModel.state.collectAsState()
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        SecondaryTabRow(
            selectedTabIndex = tab,
            containerColor = Color.White,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tab),
                    color = FbcvOrange
                )
            }
        ) {
            TABS.forEachIndexed { index, title ->
                Tab(
                    selected = tab == index,
                    onClick = { tab = index },
                    text = { Text(title, color = FbcvBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        when (tab) {
            0 -> LoadContent(state.club, viewModel::retry) { DetailTab(it, onCompetition) }
            1 -> StatsTab(state, viewModel::selectTeam, viewModel::retry)
            else -> CalendarTab(state, viewModel::previousMonth, viewModel::nextMonth, viewModel::retry, onMatch)
        }
    }
}

@Composable
private fun DetailTab(club: Club, onCompetition: (String) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                club.nombre.uppercase(),
                color = FbcvBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Crest(club.nombre)
        }

        club.contacto?.let { contact ->
            SectionHeader("CONTACTO")
            contact.persona?.let { InfoRow(it, Icons.Default.Person) }
            contact.telefono?.let { InfoRow(it, Icons.Default.Phone) }
            contact.email?.let { InfoRow(it, Icons.Default.Email) }
        }

        if (club.equipos.isNotEmpty()) {
            SectionHeader("FICHA DE EQUIPO")
            club.equipos.forEach { InfoRow(listOfNotNull(it.nombre, it.categoria).joinToString("\n")) }
        }

        club.equipacion?.let { kit ->
            SectionHeader("EQUIPACIÓN")
            kit.camiseta?.let { InfoRow("Camiseta: $it") }
            kit.pantalones?.let { InfoRow("Pantalones: $it") }
        }

        val groups = club.equipos.filter { it.grupo != null }.distinctBy { it.competicionId to it.grupo }
        if (groups.isNotEmpty()) {
            SectionHeader("GRUPOS")
            groups.forEach { team ->
                val open = team.competicionId?.let { id -> { onCompetition(id) } }
                InfoRow(team.grupo.orEmpty(), onClick = open)
            }
        }
    }
}

@Composable
private fun InfoRow(text: String, icon: ImageVector? = null, onClick: (() -> Unit)? = null) {
    val clickable = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    Row(clickable.fillMaxWidth().padding(16.dp, 12.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = FbcvOrange)
            Spacer(Modifier.width(12.dp))
        }
        Text(text, fontSize = 14.sp, modifier = Modifier.weight(1f))
        if (onClick != null) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Ver clasificación", tint = FbcvBlue)
        }
    }
    HorizontalDivider()
}
