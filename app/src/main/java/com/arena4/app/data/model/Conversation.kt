package com.arena4.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entities for local conversation persistence
 */

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey
    val id: String,
    val modelId: String,
    val modelName: String,
    val mode: String, // "direct", "battle", "agent"
    val title: String,
    val lastMessageAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val messageCount: Int = 0
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey
    val id: String,
    val conversationId: String,
    val role: String, // "user", "assistant", "system"
    val content: String,
    val reasoningContent: String? = null,
    val modelId: String? = null,
    val images: String? = null, // JSON array of image URLs
    val citations: String? = null, // JSON array of citations
    val createdAt: Long = System.currentTimeMillis(),
    val isLoading: Boolean = false,
    val isError: Boolean = false
)

// Domain model for UI layer
data class Message(
    val id: String,
    val role: MessageRole,
    val content: String,
    val reasoningContent: String? = null,
    val modelId: String? = null,
    val modelName: String? = null,
    val images: List<String> = emptyList(),
    val citations: List<Citation> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val isLoading: Boolean = false,
    val isError: Boolean = false
)

enum class MessageRole {
    USER, ASSISTANT, SYSTEM
}

data class Citation(
    val title: String?,
    val url: String?,
    val favicon: String?
)
