package com.example.fbcv.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class Tally(val aciertos: Int, val intentos: Int)

data class MatchPlayer(
    val nombre: String,
    val puntos: Int,
    val minutos: Int,
    val tirosLibres: Tally,
    val tiros2: Tally,
    val tiros3: Tally
)

data class TeamMatchStats(val jugadores: List<MatchPlayer>)

data class MatchStats(val local: TeamMatchStats, val visitante: TeamMatchStats)

interface MatchApi {

    @GET("api/partidos")
    suspend fun matches(@Query("enDirecto") live: Boolean): List<Match>

    @GET("api/partidos/{id}")
    suspend fun match(@Path("id") id: String): Match

    companion object {
        fun create(baseUrl: String): MatchApi = retrofit(baseUrl).create(MatchApi::class.java)
    }
}
