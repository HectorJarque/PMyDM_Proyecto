package com.example.fbcv.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "session")

class SessionManager(private val context: Context) {

    private val idKey = stringPreferencesKey("user_id")
    private val nameKey = stringPreferencesKey("user_name")
    private val emailKey = stringPreferencesKey("user_email")

    // Se mira el id del servidor: las sesiones del login simulado anterior no valen.
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { it[idKey] != null }
    val userName: Flow<String> = context.dataStore.data.map { it[nameKey] ?: "" }
    val userId: Flow<String> = context.dataStore.data.map { it[idKey].orEmpty() }
    val userEmail: Flow<String> = context.dataStore.data.map { it[emailKey].orEmpty().lowercase() }

    suspend fun saveSession(user: User) {
        context.dataStore.edit {
            it[idKey] = user.id
            it[nameKey] = user.nombre
            it[emailKey] = user.email
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
