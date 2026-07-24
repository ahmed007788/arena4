package com.arena4.app.data.repository

import com.arena4.app.data.model.ArenaModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModelRepository @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val gson: Gson
) {
    private var cachedModels: List<ArenaModel> = emptyList()
    private var lastFetchTime: Long = 0L
    private val cacheDurationMs = 5 * 60 * 1000L // 5 minutes

    /**
     * Fetch available models from arena.ai
     * Models are embedded in the page HTML as initialModels JSON
     */
    suspend fun getModels(forceRefresh: Boolean = false): Result<List<ArenaModel>> {
        if (!forceRefresh && cachedModels.isNotEmpty() &&
            (System.currentTimeMillis() - lastFetchTime) < cacheDurationMs
        ) {
            return Result.success(cachedModels)
        }

        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url("https://arena.ai/")
                    .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
                    .build()

                val response = okHttpClient.newCall(request).execute()
                val html = response.body?.string() ?: return@withContext Result.failure(Exception("Empty response"))

                // Extract initialModels from HTML
                val models = extractModelsFromHtml(html)

                if (models.isNotEmpty()) {
                    cachedModels = models
                    lastFetchTime = System.currentTimeMillis()
                    Result.success(models)
                } else {
                    // Fallback: provide a curated list of known models
                    Result.success(getFallbackModels())
                }
            } catch (e: Exception) {
                // Return cached or fallback on error
                if (cachedModels.isNotEmpty()) {
                    Result.success(cachedModels)
                } else {
                    Result.success(getFallbackModels())
                }
            }
        }
    }

    fun getCachedModels(): List<ArenaModel> = cachedModels

    /**
     * Get models filtered by capability
     */
    fun getModelsByCapability(
        models: List<ArenaModel>,
        capability: String
    ): List<ArenaModel> {
        return models.filter { model ->
            val caps = model.capabilities?.outputCapabilities
            when (capability) {
                "text" -> caps?.text == true
                "image" -> caps?.image == true
                "search" -> caps?.search == true
                "code" -> caps?.code == true
                else -> true
            }
        }
    }

    private fun extractModelsFromHtml(html: String): List<ArenaModel> {
        return try {
            // Try to find initialModels JSON in the page
            val pattern = Regex("""initialModels["\s:=]+(\[.*?\])\s*,\s*["']initialModel""")
            val match = pattern.find(html)
            if (match != null) {
                val jsonStr = match.groupValues[1]
                    .replace("\\\"", "\"")
                    .replace("\\n", "")
                val listType = object : TypeToken<List<ArenaModel>>() {}.type
                gson.fromJson(jsonStr, listType) ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Fallback model list with known arena.ai models
     */
    private fun getFallbackModels(): List<ArenaModel> {
        return listOf(
            createModel("claude-opus-4-6", "Claude Opus 4.6", "Anthropic", 1, "text", true),
            createModel("claude-sonnet-4-6", "Claude Sonnet 4.6", "Anthropic", 2, "text", true),
            createModel("gemini-3-pro", "Gemini 3 Pro", "Google", 4, "text", true),
            createModel("gpt-5-4", "GPT-5.4 High", "OpenAI", 6, "text", true),
            createModel("grok-4-20", "Grok 4.20", "xAI", 7, "text", true),
            createModel("claude-opus-4-6-code", "Claude Opus 4.6 (Code)", "Anthropic", 1, "code", false, true),
            createModel("gemini-3-pro-vision", "Gemini 3 Pro Vision", "Google", 3, "image", false, false, true),
            createModel("gpt-5-vision", "GPT-5 Vision", "OpenAI", 5, "image", false, false, true),
            createModel("claude-sonnet-4-6-search", "Claude Sonnet 4.6 Search", "Anthropic", 2, "search", false, false, false, true),
        )
    }

    private fun createModel(
        id: String, name: String, org: String, rank: Int,
        category: String, text: Boolean = false, code: Boolean = false,
        image: Boolean = false, search: Boolean = false
    ): ArenaModel {
        return ArenaModel(
            id = id,
            publicName = name,
            organization = org,
            rank = rank,
            capabilities = com.arena4.app.data.model.ModelCapabilities(
                inputCapabilities = com.arena4.app.data.model.CapabilityFlags(text = text, image = image),
                outputCapabilities = com.arena4.app.data.model.CapabilityFlags(
                    text = text || code,
                    image = image,
                    search = search,
                    code = code
                )
            ),
            description = "Model by $org",
            category = category,
            eloScore = 1500.0 - (rank * 10.0),
            confidenceInterval = listOf(5.0, 5.0)
        )
    }
}
