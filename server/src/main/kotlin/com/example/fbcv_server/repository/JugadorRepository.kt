package com.example.fbcv_server.repository

import com.example.fbcv_server.model.Jugador
import org.springframework.data.mongodb.repository.MongoRepository

interface JugadorRepository : MongoRepository<Jugador, String> {
    fun findByClubId(clubId: String): List<Jugador>
}
