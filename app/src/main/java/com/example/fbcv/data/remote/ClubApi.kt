package com.example.fbcv.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class Club(
    val id: String,
    val nombre: String,
    val escudo: String? = null,
    val contacto: Contact? = null,
    val equipacion: Kit? = null,
    val equipos: List<Team> = emptyList()
)

data class Contact(val persona: String?, val telefono: String?, val email: String?)

data class Kit(val camiseta: String?, val pantalones: String?)

data class Team(
    val equipoId: String,
    val nombre: String,
    val categoria: String? = null,
    val grupo: String? = null,
    val competicionId: String? = null
)

data class Shooting(val aciertos: Int, val intentos: Int, val porcentaje: Int)

data class PlayerStats(
    val partidosJugados: Int,
    val puntosTotales: Int,
    val minutosTotales: Int,
    val minutosPorPartido: Int
)

data class Player(val id: String, val nombre: String, val estadisticas: PlayerStats)

data class ClubStats(
    val equipo: String,
    val partidos: Int,
    val victorias: Int,
    val derrotas: Int,
    val puntosFavor: Int,
    val puntosFavorPorPartido: Int,
    val puntosContra: Int,
    val puntosContraPorPartido: Int,
    val tirosLibres: Shooting,
    val tiros2: Shooting,
    val tiros3: Shooting,
    val jugadores: List<Player>
)

data class MatchTeam(val clubId: String? = null, val nombre: String, val escudo: String? = null)

data class Venue(val nombre: String, val direccion: String?)

data class Match(
    val id: String,
    val local: MatchTeam,
    val visitante: MatchTeam,
    val puntosLocal: Int? = null,
    val puntosVisitante: Int? = null,
    /** Formato aaaa-mm-dd. */
    val fecha: String,
    val hora: String,
    val jornada: String? = null,
    val categoria: String? = null,
    val fase: String? = null,
    val pabellon: Venue? = null,
    val enDirecto: Boolean = false,
    /** Solo en partidos empezados. */
    val estadisticas: MatchStats? = null
)

interface ClubApi {

    @GET("api/clubes")
    suspend fun search(@Query("nombre") nombre: String): List<Club>

    @GET("api/clubes/{id}")
    suspend fun club(@Path("id") id: String): Club

    @GET("api/clubes/{id}/estadisticas")
    suspend fun stats(@Path("id") id: String, @Query("equipoId") equipoId: String?): ClubStats

    @GET("api/clubes/{id}/partidos")
    suspend fun matches(@Path("id") id: String): List<Match>

    companion object {
        fun create(baseUrl: String): ClubApi = retrofit(baseUrl).create(ClubApi::class.java)
    }
}
