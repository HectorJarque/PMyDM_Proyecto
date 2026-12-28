package com.example.fbcv_server.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document(collection = "partidos")
data class Partido(
    @Id val id: String? = null,
    val competicionId: String? = null,
    val categoria: String? = null,
    val fase: String? = null,
    val local: EquipoPartido,
    val visitante: EquipoPartido,
    val puntosLocal: Int? = null,
    val puntosVisitante: Int? = null,
    val fecha: String,
    val hora: String,
    val jornada: String? = null,
    val pabellon: Pabellon? = null,
    val enDirecto: Boolean = false,
    val estadisticas: EstadisticasPartido? = null
)

data class EquipoPartido(
    val clubId: String? = null,
    val nombre: String,
    val escudo: String? = null
)

data class Pabellon(
    val nombre: String,
    val direccion: String? = null
)

data class EstadisticasPartido(
    val local: EstadisticasEquipoPartido = EstadisticasEquipoPartido(),
    val visitante: EstadisticasEquipoPartido = EstadisticasEquipoPartido()
)

data class EstadisticasEquipoPartido(val jugadores: List<JugadorPartido> = emptyList())

data class JugadorPartido(
    val jugadorId: String? = null,
    val nombre: String,
    val puntos: Int = 0,
    val minutos: Int = 0,
    val tirosLibres: Tiro = Tiro(),
    val tiros2: Tiro = Tiro(),
    val tiros3: Tiro = Tiro()
)
