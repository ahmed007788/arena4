package com.arena4.app.data.api

import com.arena4.app.data.model.*
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

/**
 * Retrofit API interface for Arena.ai
 * Based on reverse-engineered endpoints from LMArenaBridge
 */

interface ArenaApi {

    // ==================== Auth ====================

    @POST("nextjs-api/sign-up")
    suspend fun anonymousSignUp(
        @Header("Content-Type") contentType: String = "text/plain;charset=UTF-8",
        @Body body: String
    ): Response<ResponseBody>

    // ==================== Chat ====================

    @POST("nextjs-api/stream/create-evaluation")
    suspend fun createEvaluation(
        @Header("Content-Type") contentType: String = "text/plain;charset=UTF-8",
        @Body request: CreateEvaluationRequest
    ): Response<ResponseBody>

    @POST("nextjs-api/stream/post-to-evaluation/{sessionId}")
    suspend fun postToEvaluation(
        @Path("sessionId") sessionId: String,
        @Header("Content-Type") contentType: String = "text/plain;charset=UTF-8",
        @Body request: PostToEvaluationRequest
    ): Response<ResponseBody>

    @PUT("nextjs-api/stream/retry-evaluation-session-message/{sessionId}/messages/{messageId}")
    suspend fun retryEvaluationMessage(
        @Path("sessionId") sessionId: String,
        @Path("messageId") messageId: String,
        @Header("Content-Type") contentType: String = "text/plain;charset=UTF-8",
        @Body body: Map<String, Any> = emptyMap()
    ): Response<ResponseBody>

    // ==================== Image Upload ====================

    @POST
    suspend fun requestUploadUrl(
        @Url url: String = "https://arena.ai/?mode=direct",
        @Header("Next-Action") nextAction: String,
        @Header("Content-Type") contentType: String = "text/plain;charset=UTF-8",
        @Body body: String
    ): Response<ResponseBody>

    @POST
    suspend fun getSignedUrl(
        @Url url: String = "https://arena.ai/?mode=direct",
        @Header("Next-Action") nextAction: String,
        @Header("Content-Type") contentType: String = "text/plain;charset=UTF-8",
        @Body body: String
    ): Response<ResponseBody>

    @PUT
    suspend fun uploadToR2(
        @Url url: String,
        @Header("Content-Type") contentType: String,
        @Body body: okhttp3.RequestBody
    ): Response<ResponseBody>
}
