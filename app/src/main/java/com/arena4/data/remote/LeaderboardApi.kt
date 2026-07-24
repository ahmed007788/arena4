package com.arena4.data.remote

import com.arena4.data.model.LeaderboardResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface LeaderboardApi {
    @GET("arena-ai-leaderboards/data/{date}/{category}.json")
    suspend fun getLeaderboard(
        @Path("date") date: String,
        @Path("category") category: String
    ): LeaderboardResponse

    @GET("arena-ai-leaderboards/data/latest.json")
    suspend fun getLatestSnapshot(): Map<String, String>
}
