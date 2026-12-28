package com.example.fbcv.ui.screens.clubs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fbcv.data.ApiResult
import com.example.fbcv.data.ClubRepository
import com.example.fbcv.data.remote.Club
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClubSearchState(
    val query: String = "",
    val loading: Boolean = false,
    /** null mientras no se haya buscado nada. */
    val results: List<Club>? = null,
    val error: String? = null
)

class ClubSearchViewModel(private val repository: ClubRepository) : ViewModel() {

    private val _state = MutableStateFlow(ClubSearchState())
    val state: StateFlow<ClubSearchState> = _state.asStateFlow()

    private var search: Job? = null

    fun onQueryChange(query: String) {
        if (query == _state.value.query) return
        search(query, wait = TYPING_PAUSE_MS)
    }

    fun retry() = search(_state.value.query, wait = 0)

    private fun search(query: String, wait: Long) {
        search?.cancel()
        if (query.isBlank()) {
            _state.value = ClubSearchState(query = query)
            return
        }
        _state.value = ClubSearchState(query = query, loading = true)
        search = viewModelScope.launch {
            delay(wait)
            _state.value = when (val result = repository.search(query)) {
                is ApiResult.Success -> ClubSearchState(query, results = result.data)
                is ApiResult.Failure -> ClubSearchState(query, error = result.message)
            }
        }
    }

    private companion object {
        const val TYPING_PAUSE_MS = 300L
    }
}
