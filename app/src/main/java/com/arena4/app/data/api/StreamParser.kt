package com.arena4.app.data.api

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import okio.BufferedSource
import java.io.EOFException

/**
 * Parses Arena.ai's custom SSE-like streaming format.
 *
 * Format:
 * - a0:"text_chunk" -> Text content
 * - ag:"reasoning" -> Reasoning/thinking content
 * - ac:{...} -> Citations
 * - a2:[...] -> Image generation
 * - ad:{...} -> Metadata/finish
 * - a3:"error" -> Error
 * - data: {...} -> Standard SSE JSON
 */

sealed class StreamEvent {
    data class Text(val content: String) : StreamEvent()
    data class Reasoning(val content: String) : StreamEvent()
    data class Citation(val data: Map<String, Any>) : StreamEvent()
    data class Image(val urls: List<String>) : StreamEvent()
    data class Metadata(val data: Map<String, Any>) : StreamEvent()
    data class Error(val message: String) : StreamEvent()
    data class StandardSSE(val data: Map<String, Any>) : StreamEvent()
    object Done : StreamEvent()
    object KeepAlive : StreamEvent()
}

class StreamParser(private val gson: Gson = Gson()) {

    /**
     * Parse a single line from the stream
     */
    fun parseLine(line: String): StreamEvent? {
        if (line.isBlank()) return null

        // Standard SSE "data:" prefix
        val data = if (line.startsWith("data:")) {
            line.removePrefix("data:").trim()
        } else {
            line.trim()
        }

        if (data == "[DONE]") return StreamEvent.Done
        if (data.startsWith(":")) return StreamEvent.KeepAlive // comment/keepalive

        return when {
            data.startsWith("ag:") -> {
                val content = try {
                    gson.fromJson(data.removePrefix("ag:"), String::class.java)
                } catch (e: Exception) {
                    data.removePrefix("ag:")
                }
                StreamEvent.Reasoning(content)
            }
            data.startsWith("a0:") -> {
                val content = try {
                    gson.fromJson(data.removePrefix("a0:"), String::class.java)
                } catch (e: Exception) {
                    data.removePrefix("a0:")
                }
                StreamEvent.Text(content)
            }
            data.startsWith("ac:") -> {
                try {
                    val jsonData = gson.fromJson(data.removePrefix("ac:"), Map::class.java)
                    @Suppress("UNCHECKED_CAST")
                    StreamEvent.Citation(jsonData as Map<String, Any>)
                } catch (e: Exception) {
                    null
                }
            }
            data.startsWith("a2:") -> {
                try {
                    val items = gson.fromJson(data.removePrefix("a2:"), Array::class.java)
                    val urls = items.filterIsInstance<Map<*, *>>()
                        .mapNotNull { it["image"] as? String }
                    StreamEvent.Image(urls)
                } catch (e: Exception) {
                    null
                }
            }
            data.startsWith("ad:") -> {
                try {
                    val jsonData = gson.fromJson(data.removePrefix("ad:"), Map::class.java)
                    @Suppress("UNCHECKED_CAST")
                    StreamEvent.Metadata(jsonData as Map<String, Any>)
                } catch (e: Exception) {
                    null
                }
            }
            data.startsWith("a3:") -> {
                val message = try {
                    gson.fromJson(data.removePrefix("a3:"), String::class.java)
                } catch (e: Exception) {
                    data.removePrefix("a3:")
                }
                StreamEvent.Error(message)
            }
            data.startsWith("{") -> {
                try {
                    val jsonData = gson.fromJson(data, Map::class.java)
                    @Suppress("UNCHECKED_CAST")
                    StreamEvent.StandardSSE(jsonData as Map<String, Any>)
                } catch (e: Exception) {
                    null
                }
            }
            else -> null
        }
    }

    /**
     * Suspend function to parse a stream from BufferedSource
     */
    suspend fun parseStream(
        source: BufferedSource,
        onEvent: suspend (StreamEvent) -> Unit
    ) {
        try {
            while (!source.exhausted()) {
                val line = source.readUtf8Line() ?: break
                val event = parseLine(line)
                if (event != null) {
                    onEvent(event)
                    if (event is StreamEvent.Done) break
                }
            }
        } catch (e: EOFException) {
            // Stream ended
        } catch (e: Exception) {
            onEvent(StreamEvent.Error(e.message ?: "Unknown stream error"))
        }
    }
}

/**
 * Build a streaming request body for arena.ai
 */
object RequestBodyBuilder {
    fun createEvaluationBody(
        sessionId: String,
        modelId: String,
        userId: String,
        modelAMessageId: String,
        modelBMessageId: String,
        content: String,
        modality: String = "chat",
        recaptchaToken: String = "",
        attachments: List<Map<String, String>>? = null
    ): String {
        val sb = StringBuilder()
        sb.appendLine("{")
        sb.appendLine("\"id\":\"$sessionId\",")
        sb.appendLine("\"mode\":\"direct\",")
        sb.appendLine("\"modelAId\":\"$modelId\",")
        sb.appendLine("\"userMessageId\":\"$userId\",")
        sb.appendLine("\"modelAMessageId\":\"$modelAMessageId\",")
        sb.appendLine("\"modelBMessageId\":\"$modelBMessageId\",")
        sb.appendLine("\"userMessage\":{")
        sb.appendLine("\"content\":${Gson().toJson(content)},")
        if (attachments != null && attachments.isNotEmpty()) {
            sb.appendLine("\"experimental_attachments\":${Gson().toJson(attachments)},")
        }
        sb.appendLine("\"metadata\":{}")
        sb.appendLine("},")
        sb.appendLine("\"modality\":\"$modality\",")
        sb.appendLine("\"recaptchaV3Token\":\"$recaptchaToken\"")
        sb.appendLine("}")
        return sb.toString()
    }
}
