package com.example.fbcv.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.fbcv.ui.screens.clubs.LoadContent
import com.example.fbcv.ui.screens.clubs.Message
import kotlinx.coroutines.delay

const val LIVE_REFRESH_MS = 10_000L

/**
 * Pide los datos al entrar en la pantalla y pinta [content] cuando llegan.
 * Con [everyMs] los vuelve a pedir mientras la pantalla está visible.
 */
@Composable
fun <T> PollingContent(
    viewModel: PollingViewModel<T>,
    everyMs: Long? = null,
    content: @Composable (T) -> Unit
) {
    val state by viewModel.state.collectAsState()
    val owner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.refresh()
            while (everyMs != null) {
                delay(everyMs)
                viewModel.refresh()
            }
        }
    }

    Column {
        if (state.stale) Message("Sin conexión: se muestran los últimos datos")
        LoadContent(state.load, viewModel::refresh, content)
    }
}
