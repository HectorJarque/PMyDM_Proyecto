package com.example.fbcv_server.store

/** Nombres de los JSON de src/main/resources/datos, tal cual están escritos en disco. */
object Ficheros {
    const val CLUBES = "Clubes"
    const val COMPETICIONES = "Competiciones"
    const val PARTIDOS = "Partidos"
    const val JUGADORES = "Jugadores"
    const val USUARIOS = "Usuarios"

    val TODOS = listOf(CLUBES, COMPETICIONES, PARTIDOS, JUGADORES, USUARIOS)
}
