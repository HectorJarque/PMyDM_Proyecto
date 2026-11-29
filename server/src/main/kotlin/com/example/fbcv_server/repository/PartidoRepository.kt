package com.example.fbcv_server.repository

import com.example.fbcv_server.model.Partido
import org.springframework.data.mongodb.repository.MongoRepository

interface PartidoRepository : MongoRepository<Partido, String> {
    fun findByEnDirectoTrue(): List<Partido>
    fun findByLocalClubIdOrVisitanteClubId(localClubId: String, visitanteClubId: String): List<Partido>
}
