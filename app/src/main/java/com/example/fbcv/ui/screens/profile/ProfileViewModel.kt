package com.example.fbcv.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fbcv.data.PlayerProfile
import com.example.fbcv.data.ProfileStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.util.Locale

data class ProfileState(
    /** null mientras se lee el fichero. */
    val profile: PlayerProfile? = null,
    val editing: Boolean = false,
    val error: String? = null
)

private fun isDate(text: String): Boolean {
    if (!Regex("""\d{2}/\d{2}/\d{4}""").matches(text)) return false
    val format = SimpleDateFormat("dd/MM/yyyy", Locale.ROOT).apply { isLenient = false }
    return format.parse(text, ParsePosition(0)) != null
}

/** Devuelve el primer error, o null si la ficha se puede guardar. */
fun validateProfile(profile: PlayerProfile): String? = when {
    profile.nombre.isBlank() -> "Escribe tu nombre"
    profile.apellidos.isBlank() -> "Escribe tus apellidos"
    profile.fechaNacimiento.isNotBlank() && !isDate(profile.fechaNacimiento.trim()) ->
        "La fecha de nacimiento debe ser dd/mm/aaaa"
    profile.dorsal.isNotBlank() && profile.dorsal.trim().toIntOrNull() !in 0..99 ->
        "El dorsal debe ser un número del 0 al 99"
    else -> null
}

private fun PlayerProfile.trimmed() = PlayerProfile(
    nombre.trim(), apellidos.trim(), dni.trim(), fechaNacimiento.trim(), telefono.trim(),
    licencia.trim(), club.trim(), categoria.trim(), dorsal.trim(), posicion.trim()
)

/**
 * [account] da la clave del fichero y el nombre del usuario. La clave es el email, que no cambia
 * aunque el servidor en modo demo se reinicie y haya que registrarse otra vez.
 */
class ProfileViewModel(
    private val store: ProfileStore,
    private val account: suspend () -> Pair<String, String>,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val (userId, name) = account()
            val saved = withContext(io) { store.load(userId) }
            _state.value = ProfileState(saved ?: PlayerProfile(nombre = name), editing = saved == null)
        }
    }

    fun edit() = _state.update { it.copy(editing = true) }

    fun save(profile: PlayerProfile) {
        val clean = profile.trimmed()
        val invalid = validateProfile(clean)
        if (invalid != null) {
            _state.value = ProfileState(profile, editing = true, error = invalid)
            return
        }
        viewModelScope.launch {
            _state.value = try {
                val userId = account().first
                withContext(io) { store.save(userId, clean) }
                ProfileState(clean)
            } catch (e: IOException) {
                ProfileState(profile, editing = true, error = ERROR_SAVE)
            }
        }
    }

    companion object {
        const val ERROR_SAVE = "No se ha podido guardar la ficha en el móvil"
    }
}
