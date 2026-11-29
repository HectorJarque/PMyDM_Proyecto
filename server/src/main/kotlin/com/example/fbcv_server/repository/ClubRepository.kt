package com.example.fbcv_server.repository

import com.example.fbcv_server.model.Club
import org.springframework.data.mongodb.repository.MongoRepository

interface ClubRepository : MongoRepository<Club, String> {
    fun findByNombreContainingIgnoreCase(nombre: String): List<Club>
}
