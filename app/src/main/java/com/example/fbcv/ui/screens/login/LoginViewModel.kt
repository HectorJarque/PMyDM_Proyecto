package com.example.fbcv.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fbcv.data.AuthRepository
import com.example.fbcv.data.AuthResult
import com.example.fbcv.data.User
import com.example.fbcv.util.AuthValidator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val user: User? = null
)

class LoginViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun submit(registering: Boolean, name: String, email: String, password: String) {
        if (_state.value.loading) return

        val invalid = if (registering) {
            AuthValidator.validateRegister(name, email, password)
        } else {
            AuthValidator.validateLogin(email, password)
        }
        if (invalid != null) {
            _state.value = LoginUiState(error = invalid)
            return
        }

        _state.value = LoginUiState(loading = true)
        viewModelScope.launch {
            val result = if (registering) {
                repository.register(name, email, password)
            } else {
                repository.login(email, password)
            }
            _state.value = when (result) {
                is AuthResult.Success -> LoginUiState(user = result.user)
                is AuthResult.Failure -> LoginUiState(error = result.message)
            }
        }
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
