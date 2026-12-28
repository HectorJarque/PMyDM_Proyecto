package com.example.fbcv.data

import com.example.fbcv.data.remote.AuthApi
import com.example.fbcv.data.remote.LoginRequest
import com.example.fbcv.data.remote.RegisterRequest

data class User(val id: String, val nombre: String, val email: String)

sealed interface AuthResult {
    data class Success(val user: User) : AuthResult
    data class Failure(val message: String) : AuthResult
}

class AuthRepository(private val api: AuthApi) {

    suspend fun login(email: String, password: String): AuthResult =
        call { api.login(LoginRequest(email.trim(), password)) }

    suspend fun register(name: String, email: String, password: String): AuthResult =
        call { api.register(RegisterRequest(name.trim(), email.trim(), password)) }

    private suspend fun call(request: suspend () -> User): AuthResult =
        when (val result = apiCall(request)) {
            is ApiResult.Success -> AuthResult.Success(result.data)
            is ApiResult.Failure -> AuthResult.Failure(result.message)
        }

    companion object {
        const val ERROR_SERVER = ApiResult.ERROR_SERVER
        const val ERROR_CONNECTION = ApiResult.ERROR_CONNECTION
    }
}
