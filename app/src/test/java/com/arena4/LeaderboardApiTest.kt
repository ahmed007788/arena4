package com.arena4

import com.arena4.data.model.LeaderboardModel
import com.arena4.data.model.LeaderboardResponse
import com.arena4.data.model.LeaderboardMeta
import com.arena4.data.remote.LeaderboardApi
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.*

/**
 * Test class for verifying the Leaderboard API integration.
 * This tests the data models and validates the API response structure.
 */
class LeaderboardApiTest {

    @Test
    fun `test leaderboard model structure`() {
        val model = LeaderboardModel(
            rank = 1,
            model = "claude-fable-5",
            vendor = "Anthropic",
            license = "proprietary",
            score = 1509.0,
            ci = 9.0,
            votes = 4350,
            rating = null,
            ratingLower = null,
            ratingUpper = null,
            voteCount = null
        )

        assertEquals(1, model.rank)
        assertEquals("claude-fable-5", model.model)
        assertEquals("Anthropic", model.vendor)
        assertEquals(1509.0, model.score, 0.01)
        assertEquals(9.0, model.ci, 0.01)
        assertEquals(4350, model.votes)
    }

    @Test
    fun `test leaderboard response structure`() {
        val meta = LeaderboardMeta(
            leaderboard = "text",
            sourceUrl = "https://arena.ai/leaderboard/text",
            fetchedAt = "2026-07-10T05:44:35Z",
            lastUpdated = "Jul 1, 2026",
            modelCount = 20
        )

        val models = listOf(
            LeaderboardModel(
                rank = 1,
                model = "claude-fable-5",
                vendor = "Anthropic",
                license = "proprietary",
                score = 1509.0,
                ci = 9.0,
                votes = 4350,
                rating = null,
                ratingLower = null,
                ratingUpper = null,
                voteCount = null
            )
        )

        val response = LeaderboardResponse(meta = meta, models = models)

        assertEquals("text", response.meta.leaderboard)
        assertEquals(1, response.models.size)
        assertEquals("claude-fable-5", response.models[0].model)
    }

    @Test
    fun `test leaderboard with rating fields`() {
        val model = LeaderboardModel(
            rank = 1,
            model = "test-model",
            vendor = "TestVendor",
            license = "open-source",
            score = null,
            ci = null,
            votes = null,
            rating = 1200.0,
            ratingLower = 1190.0,
            ratingUpper = 1210.0,
            voteCount = 500
        )

        assertEquals(1200.0, model.rating, 0.01)
        assertEquals(1190.0, model.ratingLower, 0.01)
        assertEquals(1210.0, model.ratingUpper, 0.01)
        assertEquals(500, model.voteCount)
    }

    @Test
    fun `test top 3 models have expected properties`() {
        val topModels = listOf(
            LeaderboardModel(1, "claude-fable-5", "Anthropic", "proprietary", 1509.0, 9.0, 4350, null, null, null, null),
            LeaderboardModel(2, "claude-opus-4-6-thinking", "Anthropic", "proprietary", 1504.0, 4.0, 55102, null, null, null, null),
            LeaderboardModel(3, "claude-opus-4-7-thinking", "Anthropic", "proprietary", 1502.0, 4.0, 41868, null, null, null, null)
        )

        // Check that models are in descending order of score
        for (i in 0 until topModels.size - 1) {
            assertTrue(topModels[i].score!! >= topModels[i + 1].score!!)
        }

        // Check all scores are in expected range (1200-1600 for Arena ELO)
        topModels.forEach { model ->
            assertTrue(model.score!! >= 1200)
            assertTrue(model.score!! <= 1600)
        }
    }
}
