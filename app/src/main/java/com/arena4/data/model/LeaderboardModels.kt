package com.arena4.data.model

import com.google.gson.annotations.SerializedName

data class LeaderboardResponse(
    @SerializedName("meta") val meta: LeaderboardMeta,
    @SerializedName("models") val models: List<LeaderboardModel>
)

data class LeaderboardMeta(
    @SerializedName("leaderboard") val leaderboard: String,
    @SerializedName("source_url") val sourceUrl: String,
    @SerializedName("fetched_at") val fetchedAt: String,
    @SerializedName("last_updated") val lastUpdated: String,
    @SerializedName("model_count") val modelCount: Int
)

data class LeaderboardModel(
    @SerializedName("rank") val rank: Int,
    @SerializedName("model") val model: String,
    @SerializedName("vendor") val vendor: String?,
    @SerializedName("license") val license: String?,
    @SerializedName("score") val score: Double?,
    @SerializedName("ci") val ci: Double?,
    @SerializedName("votes") val votes: Int?,
    @SerializedName("rating") val rating: Double?,
    @SerializedName("rating_lower") val ratingLower: Double?,
    @SerializedName("rating_upper") val ratingUpper: Double?,
    @SerializedName("vote_count") val voteCount: Int?
)

enum class LeaderboardCategory(val id: String, val displayName: String) {
    TEXT("text", "Text Arena"),
    CODE("code", "Code Arena"),
    VISION("vision", "Vision Arena"),
    TEXT_TO_IMAGE("text_to_image", "Text-to-Image"),
    TEXT_TO_VIDEO("text_to_video", "Text-to-Video"),
    IMAGE_EDIT("image_edit", "Image Edit"),
    IMAGE_TO_VIDEO("image_to_video", "Image-to-Video"),
    VIDEO_EDIT("video_edit", "Video Edit"),
    SEARCH("search", "Search Arena"),
    DOCUMENT("document", "Document Arena"),
    AGENT("agent", "Agent Arena"),
    WEBDEV("webdev", "WebDev Arena")
}
