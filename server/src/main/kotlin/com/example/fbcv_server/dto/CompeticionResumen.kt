package com.example.fbcv_server.dto

data class CompeticionResumen(
    val id: String,
    val tipo: String,
    val nombre: String,
    val categoria: String,
    val fase: String,
    val grupo: String
)
