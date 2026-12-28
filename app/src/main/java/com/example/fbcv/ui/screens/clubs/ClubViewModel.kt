package com.example.fbcv.ui.screens.clubs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fbcv.data.ApiResult
import com.example.fbcv.data.ClubRepository
import com.example.fbcv.data.remote.Club
import com.example.fbcv.data.remote.ClubStats
import com.example.fbcv.data.remote.Match
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface Load<out T> {
    data object Loading : Load<Nothing>
    data class Ready<T>(val data: T) : Load<T>
    data class Error(val message: String) : Load<Nothing>
}

private fun <T> ApiResult<T>.toLoad(): Load<T> = when (this) {
    is ApiResult.Success -> Load.Ready(data)
    is ApiResult.Failure -> Load.Error(message)
}

data class ClubState(
    val month: String,
    val club: Load<Club> = Load.Loading,
    val teamId: String? = null,
    val stats: Load<ClubStats> = Load.Loading,
    val matches: Load<List<Match>> = Load.Loading
) {
    val monthMatches: List<Match>
        get() = (matches as? Load.Ready)?.data.orEmpty().filter { it.fecha.startsWith(month) }
}

/** [today] es el mes actual, "aaaa-mm". */
class ClubViewModel(
    private val repository: ClubRepository,
    private val clubId: String,
    private val today: String
) : ViewModel() {

    private val _state = MutableStateFlow(ClubState(month = today))
    val state: StateFlow<ClubState> = _state.asStateFlow()

    private var statsJob: Job? = null

    init {
        loadClub()
        loadMatches()
    }

    fun retry() {
        val current = _state.value
        if (current.club is Load.Error) loadClub()
        else if (current.stats is Load.Error) loadStats(current.teamId)
        if (current.matches is Load.Error) loadMatches()
    }

    fun selectTeam(teamId: String) {
        if (teamId != _state.value.teamId) loadStats(teamId)
    }

    fun previousMonth() = _state.update { it.copy(month = shiftMonth(it.month, -1)) }

    fun nextMonth() = _state.update { it.copy(month = shiftMonth(it.month, 1)) }

    private fun loadClub() {
        _state.update { it.copy(club = Load.Loading, stats = Load.Loading) }
        viewModelScope.launch {
            val club = repository.club(clubId).toLoad()
            _state.update { it.copy(club = club) }
            when (club) {
                is Load.Ready -> loadStats(club.data.equipos.firstOrNull()?.equipoId)
                is Load.Error -> _state.update { it.copy(stats = club) }
                Load.Loading -> Unit
            }
        }
    }

    private fun loadStats(teamId: String?) {
        statsJob?.cancel()
        _state.update { it.copy(teamId = teamId, stats = Load.Loading) }
        statsJob = viewModelScope.launch {
            val stats = repository.stats(clubId, teamId).toLoad()
            _state.update { it.copy(stats = stats) }
        }
    }

    private fun loadMatches() {
        _state.update { it.copy(matches = Load.Loading) }
        viewModelScope.launch {
            val matches = repository.matches(clubId).toLoad()
            _state.update {
                val month = if (matches is Load.Ready) startMonth(matches.data) else it.month
                it.copy(matches = matches, month = month)
            }
        }
    }

    /** El mes actual o, si no tiene partidos, el último anterior (o el primero que venga). */
    private fun startMonth(matches: List<Match>): String {
        val months = matches.map { it.fecha.take(7) }
        return months.filter { it <= today }.maxOrNull() ?: months.minOrNull() ?: today
    }
}
