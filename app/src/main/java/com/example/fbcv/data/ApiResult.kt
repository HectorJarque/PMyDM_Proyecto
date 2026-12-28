package com.example.fbcv.data

import com.example.fbcv.data.remote.ErrorBody
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import retrofit2.HttpException
import java.io.IOException

sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Failure(val message: String) : ApiResult<Nothing>

    companion object {
        const val ERROR_SERVER = "El servidor ha devuelto un error. Inténtalo más tarde"
        const val ERROR_CONNECTION = "No se puede conectar con el servidor"
    }
}

/** Traduce los fallos de red a un mensaje para el usuario. */
suspend fun <T> apiCall(request: suspend () -> T): ApiResult<T> =
    try {
        ApiResult.Success(request())
    } catch (e: HttpException) {
        ApiResult.Failure(serverMessage(e) ?: ApiResult.ERROR_SERVER)
    } catch (e: MalformedJsonException) {
        // Hereda de IOException, pero el servidor sí ha contestado.
        ApiResult.Failure(ApiResult.ERROR_SERVER)
    } catch (e: JsonParseException) {
        ApiResult.Failure(ApiResult.ERROR_SERVER)
    } catch (e: IOException) {
        ApiResult.Failure(ApiResult.ERROR_CONNECTION)
    }

private fun serverMessage(e: HttpException): String? =
    try {
        Gson().fromJson(e.response()?.errorBody()?.string(), ErrorBody::class.java)?.mensaje
    } catch (parseError: JsonParseException) {
        null
    }
