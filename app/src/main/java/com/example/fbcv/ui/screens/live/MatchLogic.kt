package com.example.fbcv.ui.screens.live

import com.example.fbcv.data.remote.Match
import com.example.fbcv.data.remote.Shooting
import com.example.fbcv.data.remote.Tally
import kotlin.math.roundToInt

/** Busca por club, equipo o categoría. */
fun filterMatches(matches: List<Match>, query: String): List<Match> {
    val text = query.trim()
    if (text.isEmpty()) return matches
    return matches.filter { match ->
        listOf(match.local.nombre, match.visitante.nombre, match.categoria.orEmpty())
            .any { it.contains(text, ignoreCase = true) }
    }
}

/** Tiros de un equipo a partir de los de sus jugadores. */
fun total(tallies: List<Tally>): Shooting {
    val made = tallies.sumOf { it.aciertos }
    val tried = tallies.sumOf { it.intentos }
    return Shooting(made, tried, if (tried == 0) 0 else (made * 100.0 / tried).roundToInt())
}
