package com.example.fbcv.data

import com.example.fbcv.data.remote.Competition
import com.example.fbcv.data.remote.CompetitionApi
import com.example.fbcv.data.remote.StandingRow

data class Standings(val competition: Competition, val rows: List<StandingRow>)

class CompetitionRepository(private val api: CompetitionApi) {
    suspend fun competitions() = apiCall { api.competitions() }
    suspend fun standings(id: String) = apiCall { Standings(api.competition(id), api.standings(id)) }
}
