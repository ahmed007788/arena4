package com.arena4.app.data.repository

import com.arena4.app.data.api.ArenaApi
import com.arena4.app.data.local.PreferencesManager
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val api: ArenaApi,
    private val prefs: PreferencesManager,
    private val gson: Gson
) {
    private val textMediaType = "text/plain;charset=UTF-8".toMediaType()

    /**
     * Attempt anonymous sign-up with Turnstile token
     * This mirrors how arena.ai creates anonymous sessions
     */
    suspend fun anonymousSignUp(
        turnstileToken: String,
        provisionalUserId: String = UUID.randomUUID().toString()
    ): Result<String> {
        return try {
            // Store provisional user ID
            prefs.provisionalUserId = provisionalUserId

            // Build sign-up payload based on LMArenaBridge analysis
            val payload = mapOf(
                "turnstileToken" to turnstileToken,
                "provisionalUserId" to provisionalUserId
            )
            val body = gson.toJson(payload)
                .toRequestBody(textMediaType)

            val response = api.anonymousSignUp(body = gson.toJson(payload))

            if (response.isSuccessful) {
                // Parse cookies from response headers
                val setCookieHeader = response.headers().get("set-cookie")
                val authToken = parseAuthCookie(setCookieHeader)

                if (authToken != null) {
                    prefs.authToken = authToken
                    prefs.isLoggedIn = true
                    Result.success(authToken)
                } else {
                    // Try to extract from response body
                    val bodyStr = response.body()?.string()
                    if (bodyStr != null) {
                        val extractedToken = extractTokenFromBody(bodyStr)
                        if (extractedToken != null) {
                            prefs.authToken = extractedToken
                            prefs.isLoggedIn = true
                            Result.success(extractedToken)
                        } else {
                            Result.failure(Exception("No auth token in response"))
                        }
                    } else {
                        Result.failure(Exception("Empty response"))
                    }
                }
            } else {
                Result.failure(Exception("Sign up failed: ${response.code()} ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun isLoggedIn(): Boolean = prefs.isLoggedIn

    fun getAuthToken(): String = prefs.authToken

    fun logout() {
        prefs.clearAuth()
    }

    private fun parseAuthCookie(setCookieHeader: String?): String? {
        if (setCookieHeader == null) return null
        val regex = Regex("arena-auth-prod-v1=([^;]+)")
        val match = regex.find(setCookieHeader)
        return match?.groupValues?.getOrNull(1)
    }

    private fun extractTokenFromBody(body: String): String? {
        return try {
            val json = gson.fromJson(body, Map::class.java)
            @Suppress("UNCHECKED_CAST")
            (json as? Map<String, Any>)?.get("token") as? String
        } catch (e: Exception) {
            null
        }
    }

    companion object {
        const val TURNSTILE_SITEKEY = "0x4AAAAAAA65vWDmG-O_lPtT"
        const val RECAPTCHA_SITEKEY = "6Led_uYrAAAAAKjxDIF58fgFtX3t8loNAK85bW9I"
        const val RECAPTCHA_V2_SITEKEY = "6Ld7ePYrAAAAAB34ovoFoDau1fqCJ6IyOjFEQaMn"
    }
}
