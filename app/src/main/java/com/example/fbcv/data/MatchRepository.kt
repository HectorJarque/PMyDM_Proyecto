package com.example.fbcv.data

import com.example.fbcv.data.remote.MatchApi

class MatchRepository(private val api: MatchApi) {
    suspend fun live() = apiCall { api.matches(live = true) }
    suspend fun match(id: String) = apiCall { api.match(id) }
}
