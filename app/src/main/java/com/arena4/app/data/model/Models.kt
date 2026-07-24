package com.arena4.app.data.model

import com.google.gson.annotations.SerializedName

/**
 * API response models for Arena.ai
 * Based on reverse engineering of the platform
 */

// Model information from the initialModels JSON
data class ArenaModel(
    @SerializedName("id") val id: String,
    @SerializedName("publicName") val publicName: String,
    @SerializedName("organization") val organization: String?,
    @SerializedName("rank") val rank: Int?,
    @SerializedName("capabilities") val capabilities: ModelCapabilities?,
    @SerializedName("description") val description: String?,
    @SerializedName("category") val category: String?,
    @SerializedName("eloScore") val eloScore: Double?,
    @SerializedName("confidenceInterval") val confidenceInterval: List<Double>?
)

data class ModelCapabilities(
    @SerializedName("inputCapabilities") val inputCapabilities: CapabilityFlags?,
    @SerializedName("outputCapabilities") val outputCapabilities: CapabilityFlags?
)

data class CapabilityFlags(
    @SerializedName("text") val text: Boolean? = false,
    @SerializedName("image") val image: Boolean? = false,
    @SerializedName("search") val search: Boolean? = false,
    @SerializedName("code") val code: Boolean? = false,
    @SerializedName("reasoning") val reasoning: Boolean? = false,
    @SerializedName("functionCall") val functionCall: Boolean? = false
)

// Chat request/response
data class CreateEvaluationRequest(
    val id: String,
    val mode: String = "direct",
    val modelAId: String,
    val userMessageId: String,
    val modelAMessageId: String,
    val modelBMessageId: String,
    val userMessage: UserMessage,
    val modality: String = "chat",
    val recaptchaV3Token: String = ""
)

data class PostToEvaluationRequest(
    val id: String,
    val modelAId: String,
    val userMessageId: String,
    val modelAMessageId: String,
    val modelBMessageId: String,
    val userMessage: UserMessage,
    val modality: String = "chat",
    val recaptchaV3Token: String = ""
)

data class UserMessage(
    val content: String,
    @SerializedName("experimental_attachments")
    val experimentalAttachments: List<Attachment>? = null,
    val metadata: Map<String, Any>? = null
)

data class Attachment(
    val name: String,
    val contentType: String,
    val url: String
)

// Image upload
data class UploadUrlResponse(
    val success: Boolean,
    val data: UploadUrlData?
)

data class UploadUrlData(
    val uploadUrl: String,
    val key: String
)

data class SignedUrlResponse(
    val success: Boolean,
    val data: SignedUrlData?
)

data class SignedUrlData(
    val url: String
)

// Stream event types from arena.ai
data class StreamMetadata(
    val finishReason: String? = null,
    val usage: Map<String, Int>? = null
)

// Leaderboard
data class LeaderboardEntry(
    val rank: Int,
    val modelName: String,
    val organization: String,
    val eloScore: Double,
    val confidenceInterval: List<Double>?,
    val description: String?,
    val category: String?
)

data class LeaderboardResponse(
    val arena: String,
    val entries: List<LeaderboardEntry>
)

// General API response wrapper
data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val error: String?
)
