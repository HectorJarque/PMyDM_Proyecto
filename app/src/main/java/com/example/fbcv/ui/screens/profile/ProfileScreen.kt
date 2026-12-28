package com.example.fbcv.ui.screens.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fbcv.data.PlayerProfile
import com.example.fbcv.data.ProfileStore
import com.example.fbcv.data.SessionManager
import com.example.fbcv.ui.screens.clubs.Crest
import com.example.fbcv.ui.screens.clubs.SectionHeader
import com.example.fbcv.ui.screens.clubs.Spinner
import com.example.fbcv.ui.theme.FbcvBlue
import com.example.fbcv.ui.theme.FbcvOrange
import kotlinx.coroutines.flow.first

private val FormSaver = listSaver<PlayerProfile, String>(
    save = {
        listOf(it.nombre, it.apellidos, it.dni, it.fechaNacimiento, it.telefono,
            it.licencia, it.club, it.categoria, it.dorsal, it.posicion)
    },
    restore = { PlayerProfile(it[0], it[1], it[2], it[3], it[4], it[5], it[6], it[7], it[8], it[9]) }
)

@Composable
fun ProfileScreen() {
    val context = LocalContext.current.applicationContext
    val viewModel: ProfileViewModel = viewModel {
        val session = SessionManager(context)
        ProfileViewModel(
            ProfileStore(context.filesDir),
            { session.userEmail.first() to session.userName.first() }
        )
    }
    val state by viewModel.state.collectAsState()
    val profile = state.profile

    when {
        profile == null -> Spinner()
        state.editing -> ProfileForm(profile, state.error, viewModel::save)
        else -> ProfileCard(profile, viewModel::edit)
    }
}

@Composable
private fun ProfileForm(initial: PlayerProfile, error: String?, onSave: (PlayerProfile) -> Unit) {
    var form by rememberSaveable(stateSaver = FormSaver) { mutableStateOf(initial) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        SectionHeader("MI FICHA FEDERATIVA")
        Column(Modifier.padding(16.dp)) {
            Field("Nombre", form.nombre) { form = form.copy(nombre = it) }
            Field("Apellidos", form.apellidos) { form = form.copy(apellidos = it) }
            Field("DNI", form.dni) { form = form.copy(dni = it) }
            Field("Fecha de nacimiento (dd/mm/aaaa)", form.fechaNacimiento) {
                form = form.copy(fechaNacimiento = it)
            }
            Field("Teléfono", form.telefono, KeyboardType.Phone) { form = form.copy(telefono = it) }
            Field("Número de licencia", form.licencia) { form = form.copy(licencia = it) }
            Field("Club", form.club) { form = form.copy(club = it) }
            Field("Categoría", form.categoria) { form = form.copy(categoria = it) }
            Field("Dorsal", form.dorsal, KeyboardType.Number) { form = form.copy(dorsal = it) }
            Field("Posición", form.posicion) { form = form.copy(posicion = it) }

            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Spacer(Modifier.height(8.dp))
            OrangeButton("Guardar ficha") { onSave(form) }
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    keyboard: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
    )
}

@Composable
private fun ProfileCard(profile: PlayerProfile, onEdit: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Crest(profile.nombre)
            Spacer(Modifier.width(16.dp))
            Text(
                "${profile.nombre} ${profile.apellidos}".uppercase(),
                color = FbcvBlue,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
        SectionHeader("FICHA FEDERATIVA")
        CardRow("Número de licencia", profile.licencia)
        CardRow("Club", profile.club)
        CardRow("Categoría", profile.categoria)
        CardRow("Dorsal", profile.dorsal)
        CardRow("Posición", profile.posicion)
        SectionHeader("DATOS PERSONALES")
        CardRow("DNI", profile.dni)
        CardRow("Fecha de nacimiento", profile.fechaNacimiento)
        CardRow("Teléfono", profile.telefono)
        Column(Modifier.padding(16.dp)) { OrangeButton("Editar ficha", onEdit) }
    }
}

@Composable
private fun CardRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(16.dp, 12.dp)) {
        Text(label, color = FbcvBlue, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(value.ifEmpty { "-" }, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
    HorizontalDivider()
}

@Composable
private fun OrangeButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = FbcvOrange),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text)
    }
}
