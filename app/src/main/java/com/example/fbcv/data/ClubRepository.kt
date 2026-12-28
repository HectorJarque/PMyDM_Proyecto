package com.example.fbcv.data

import com.example.fbcv.data.remote.ClubApi

class ClubRepository(private val api: ClubApi) {
    suspend fun search(name: String) = apiCall { api.search(name.trim()) }
    suspend fun club(id: String) = apiCall { api.club(id) }
    suspend fun stats(id: String, teamId: String?) = apiCall { api.stats(id, teamId) }
    suspend fun matches(id: String) = apiCall { api.matches(id) }
}
