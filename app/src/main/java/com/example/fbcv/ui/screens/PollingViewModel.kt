package com.example.fbcv.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fbcv.data.ApiResult
import com.example.fbcv.ui.screens.clubs.Load
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** [stale] indica que la última actualización falló y se muestran datos anteriores. */
data class PollingState<T>(val load: Load<T> = Load.Loading, val stale: Boolean = false)

/** Datos de una sola petición que se pueden volver a pedir. */
class PollingViewModel<T>(private val fetch: suspend () -> ApiResult<T>) : ViewModel() {

    private val _state = MutableStateFlow(PollingState<T>())
    val state: StateFlow<PollingState<T>> = _state.asStateFlow()

    private var job: Job? = null

    fun refresh() {
        if (job?.isActive == true) return
        if (_state.value.load is Load.Error) _state.value = PollingState()
        job = viewModelScope.launch {
            val previous = _state.value.load
            _state.value = when (val result = fetch()) {
                is ApiResult.Success -> PollingState(Load.Ready(result.data))
                is ApiResult.Failure ->
                    if (previous is Load.Ready) PollingState(previous, stale = true)
                    else PollingState(Load.Error(result.message))
            }
        }
    }
}
