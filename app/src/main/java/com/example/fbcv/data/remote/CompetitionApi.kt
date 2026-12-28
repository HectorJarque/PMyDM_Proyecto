package com.example.fbcv.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

data class Competition(
    val id: String,
    val tipo: String,
    val nombre: String,
    val categoria: String,
    val fase: String,
    val grupo: String
)

data class StandingRow(
    val equipo: String,
    val partidos: Int,
    val victorias: Int,
    val derrotas: Int,
    val puntosFavor: Int,
    val puntosContra: Int,
    val puntos: Int
)

interface CompetitionApi {

    @GET("api/competiciones")
    suspend fun competitions(): List<Competition>

    @GET("api/competiciones/{id}")
    suspend fun competition(@Path("id") id: String): Competition

    @GET("api/competiciones/{id}/clasificacion")
    suspend fun standings(@Path("id") id: String): List<StandingRow>

    companion object {
        fun create(baseUrl: String): CompetitionApi = retrofit(baseUrl).create(CompetitionApi::class.java)
    }
}
