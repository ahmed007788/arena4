package com.arena4.app.data.repository

import com.arena4.app.data.api.ArenaApi
import com.arena4.app.data.api.StreamEvent
import com.arena4.app.data.api.StreamParser
import com.arena4.app.data.local.ConversationDao
import com.arena4.app.data.local.MessageDao
import com.arena4.app.data.local.PreferencesManager
import com.arena4.app.data.model.*
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepository @Inject constructor(
    private val api: ArenaApi,
    private val conversationDao: ConversationDao,
    private val messageDao: MessageDao,
    private val prefs: PreferencesManager,
    private val gson: Gson,
    private val okHttpClient: OkHttpClient
) {
    private val textMediaType = "text/plain;charset=UTF-8".toMediaType()

    // Conversations
    fun getAllConversations(): Flow<List<ConversationEntity>> =
        conversationDao.getAllConversations()

    fun getConversation(id: String): Flow<ConversationEntity?> =
        conversationDao.getConversationFlow(id)

    suspend fun getConversationById(id: String): ConversationEntity? =
        conversationDao.getConversation(id)

    fun getMessages(conversationId: String): Flow<List<MessageEntity>> =
        messageDao.getMessagesByConversation(conversationId)

    suspend fun deleteConversation(id: String) {
        messageDao.deleteMessagesByConversation(id)
        conversationDao.deleteConversationById(id)
    }

    /**
     * Create a new chat session and stream the response
     */
    suspend fun createChatStream(
        modelId: String,
        content: String,
        modality: String = "chat",
        attachments: List<Attachment>? = null,
        onEvent: suspend (StreamEvent) -> Unit
    ): Result<String> {
        return try {
            val sessionId = generateUUID7()
            val userMessageId = generateUUID7()
            val modelAMessageId = generateUUID7()
            val modelBMessageId = generateUUID7()
            val authToken = prefs.authToken

            if (authToken.isBlank()) {
                return Result.failure(Exception("Not authenticated"))
            }

            val request = CreateEvaluationRequest(
                id = sessionId,
                mode = "direct",
                modelAId = modelId,
                userMessageId = userMessageId,
                modelAMessageId = modelAMessageId,
                modelBMessageId = modelBMessageId,
                userMessage = UserMessage(
                    content = content,
                    experimentalAttachments = attachments,
                    metadata = emptyMap()
                ),
                modality = modality,
                recaptchaV3Token = ""
            )

            val jsonBody = gson.toJson(request)
                .toRequestBody(textMediaType)

            val requestBuilder = Request.Builder()
                .url("https://arena.ai/nextjs-api/stream/create-evaluation")
                .addHeader("Content-Type", "text/plain;charset=UTF-8")
                .addHeader("Cookie", "arena-auth-prod-v1=$authToken")
                .post(jsonBody)

            val httpRequest = requestBuilder.build()
            val call = okHttpClient.newCall(httpRequest)

            val response = call.execute()
            if (!response.isSuccessful) {
                return Result.failure(
                    Exception("API error: ${response.code()} ${response.message()}")
                )
            }

            val body = response.body ?: return Result.failure(Exception("Empty response body"))

            // Save conversation
            conversationDao.insertConversation(
                ConversationEntity(
                    id = sessionId,
                    modelId = modelId,
                    modelName = modelId,
                    mode = "direct",
                    title = content.take(50),
                    messageCount = 1
                )
            )

            // Save user message
            messageDao.insertMessage(
                MessageEntity(
                    id = userMessageId,
                    conversationId = sessionId,
                    role = "user",
                    content = content,
                    createdAt = System.currentTimeMillis()
                )
            )

            // Stream the response
            val parser = StreamParser(gson)
            val assistantMessageId = modelAMessageId
            val fullResponse = StringBuilder()
            val reasoningSb = StringBuilder()

            // Insert placeholder for assistant message
            messageDao.insertMessage(
                MessageEntity(
                    id = assistantMessageId,
                    conversationId = sessionId,
                    role = "assistant",
                    content = "",
                    modelId = modelId,
                    isLoading = true,
                    createdAt = System.currentTimeMillis()
                )
            )

            parser.parseStream(body.source()) { event ->
                when (event) {
                    is StreamEvent.Text -> {
                        fullResponse.append(event.content)
                        onEvent(event)
                    }
                    is StreamEvent.Reasoning -> {
                        reasoningSb.append(event.content)
                        onEvent(event)
                    }
                    is StreamEvent.Done -> {
                        // Update the message with final content
                        messageDao.updateMessage(
                            MessageEntity(
                                id = assistantMessageId,
                                conversationId = sessionId,
                                role = "assistant",
                                content = fullResponse.toString(),
                                reasoningContent = reasoningSb.toString().ifEmpty { null },
                                modelId = modelId,
                                isLoading = false,
                                createdAt = System.currentTimeMillis()
                            )
                        )
                        onEvent(StreamEvent.Done)
                    }
                    is StreamEvent.Error -> {
                        messageDao.updateMessage(
                            MessageEntity(
                                id = assistantMessageId,
                                conversationId = sessionId,
                                role = "assistant",
                                content = fullResponse.toString(),
                                modelId = modelId,
                                isLoading = false,
                                isError = true,
                                createdAt = System.currentTimeMillis()
                            )
                        )
                        onEvent(event)
                    }
                    else -> onEvent(event)
                }
            }

            Result.success(sessionId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Continue an existing conversation
     */
    suspend fun continueChat(
        conversationId: String,
        modelId: String,
        content: String,
        modality: String = "chat",
        attachments: List<Attachment>? = null,
        onEvent: suspend (StreamEvent) -> Unit
    ): Result<String> {
        return try {
            val userMessageId = generateUUID7()
            val modelAMessageId = generateUUID7()
            val modelBMessageId = generateUUID7()
            val authToken = prefs.authToken

            if (authToken.isBlank()) {
                return Result.failure(Exception("Not authenticated"))
            }

            val request = PostToEvaluationRequest(
                id = conversationId,
                modelAId = modelId,
                userMessageId = userMessageId,
                modelAMessageId = modelAMessageId,
                modelBMessageId = modelBMessageId,
                userMessage = UserMessage(
                    content = content,
                    experimentalAttachments = attachments,
                    metadata = emptyMap()
                ),
                modality = modality,
                recaptchaV3Token = ""
            )

            val jsonBody = gson.toJson(request)
                .toRequestBody(textMediaType)

            val httpRequest = Request.Builder()
                .url("https://arena.ai/nextjs-api/stream/post-to-evaluation/$conversationId")
                .addHeader("Content-Type", "text/plain;charset=UTF-8")
                .addHeader("Cookie", "arena-auth-prod-v1=$authToken")
                .post(jsonBody)
                .build()

            val call = okHttpClient.newCall(httpRequest)
            val response = call.execute()

            if (!response.isSuccessful) {
                return Result.failure(
                    Exception("API error: ${response.code()} ${response.message()}")
                )
            }

            val body = response.body ?: return Result.failure(Exception("Empty response"))

            // Save user message
            messageDao.insertMessage(
                MessageEntity(
                    id = userMessageId,
                    conversationId = conversationId,
                    role = "user",
                    content = content,
                    createdAt = System.currentTimeMillis()
                )
            )

            // Stream the response
            val parser = StreamParser(gson)
            val fullResponse = StringBuilder()
            val reasoningSb = StringBuilder()

            messageDao.insertMessage(
                MessageEntity(
                    id = modelAMessageId,
                    conversationId = conversationId,
                    role = "assistant",
                    content = "",
                    modelId = modelId,
                    isLoading = true,
                    createdAt = System.currentTimeMillis()
                )
            )

            parser.parseStream(body.source()) { event ->
                when (event) {
                    is StreamEvent.Text -> {
                        fullResponse.append(event.content)
                        onEvent(event)
                    }
                    is StreamEvent.Reasoning -> {
                        reasoningSb.append(event.content)
                        onEvent(event)
                    }
                    is StreamEvent.Done -> {
                        messageDao.updateMessage(
                            MessageEntity(
                                id = modelAMessageId,
                                conversationId = conversationId,
                                role = "assistant",
                                content = fullResponse.toString(),
                                reasoningContent = reasoningSb.toString().ifEmpty { null },
                                modelId = modelId,
                                isLoading = false,
                                createdAt = System.currentTimeMillis()
                            )
                        )
                        onEvent(StreamEvent.Done)
                    }
                    is StreamEvent.Error -> {
                        messageDao.updateMessage(
                            MessageEntity(
                                id = modelAMessageId,
                                conversationId = conversationId,
                                role = "assistant",
                                content = fullResponse.toString(),
                                modelId = modelId,
                                isLoading = false,
                                isError = true,
                                createdAt = System.currentTimeMillis()
                            )
                        )
                        onEvent(event)
                    }
                    else -> onEvent(event)
                }
            }

            Result.success(conversationId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Generate a UUID v7 for arena.ai compatibility
     */
    private fun generateUUID7(): String {
        val timestampMs = System.currentTimeMillis()
        val randomBytes = UUID.randomUUID().toString()
        return "$timestampMs-${randomBytes.substring(9)}"
    }
}
