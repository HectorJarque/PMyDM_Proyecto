package com.example.fbcv.ui.screens.competitions

import com.example.fbcv.data.remote.Competition

/** Los pasos para llegar a una competición, en orden. */
val STEPS: List<Pair<String, (Competition) -> String>> = listOf(
    "TIPO" to { it.tipo },
    "COMPETICIÓN" to { it.nombre },
    "CATEGORÍA" to { it.categoria },
    "FASE" to { it.fase },
    "GRUPO" to { it.grupo }
)

private fun matching(all: List<Competition>, chosen: List<String>) =
    all.filter { competition -> chosen.indices.all { STEPS[it].second(competition) == chosen[it] } }

/** Opciones del paso siguiente a lo ya elegido. */
fun optionsFor(all: List<Competition>, chosen: List<String>): List<String> =
    matching(all, chosen).map(STEPS[chosen.size].second).distinct()

fun competitionFor(all: List<Competition>, chosen: List<String>): Competition? =
    if (chosen.size == STEPS.size) matching(all, chosen).firstOrNull() else null
