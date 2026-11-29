package com.example.fbcv_server.repository

import com.example.fbcv_server.model.Competicion
import org.springframework.data.mongodb.repository.MongoRepository

interface CompeticionRepository : MongoRepository<Competicion, String>
