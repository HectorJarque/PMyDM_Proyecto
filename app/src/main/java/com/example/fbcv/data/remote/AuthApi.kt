package com.example.fbcv.data.remote

import com.example.fbcv.data.User
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(val nombre: String, val email: String, val password: String)

data class ErrorBody(val mensaje: String?)

interface AuthApi {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): User

    @POST("api/auth/registro")
    suspend fun register(@Body request: RegisterRequest): User

    companion object {
        fun create(baseUrl: String): AuthApi = retrofit(baseUrl).create(AuthApi::class.java)
    }
}
