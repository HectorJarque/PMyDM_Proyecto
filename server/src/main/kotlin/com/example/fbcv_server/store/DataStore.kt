package com.example.fbcv_server.store

import com.example.fbcv_server.model.Club
import com.example.fbcv_server.model.Competicion
import com.example.fbcv_server.model.Jugador
import com.example.fbcv_server.model.Partido
import com.example.fbcv_server.model.Usuario

interface DataStore {
    fun clubes(): List<Club>
    fun club(id: String): Club?
    fun clubesPorNombre(texto: String): List<Club>

    fun competiciones(): List<Competicion>
    fun competicion(id: String): Competicion?

    fun partidos(): List<Partido>
    fun partidosEnDirecto(): List<Partido>
    fun partido(id: String): Partido?
    fun partidosDeClub(clubId: String): List<Partido>

    fun jugadoresDeClub(clubId: String): List<Jugador>

    fun usuarioPorEmail(email: String): Usuario?
    fun existeUsuario(email: String): Boolean
    fun guardarUsuario(usuario: Usuario): Usuario

    fun estado(): String
}
