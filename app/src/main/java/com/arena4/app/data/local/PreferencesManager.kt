package com.arena4.app.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val securePrefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "arena4_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val regularPrefs: SharedPreferences = context.getSharedPreferences(
        "arena4_prefs", Context.MODE_PRIVATE
    )

    // Secure preferences (encrypted)
    var authToken: String
        get() = securePrefs.getString(KEY_AUTH_TOKEN, "") ?: ""
        set(value) = securePrefs.edit().putString(KEY_AUTH_TOKEN, value).apply()

    var supabaseAnonKey: String
        get() = securePrefs.getString(KEY_SUPABASE_ANON_KEY, "") ?: ""
        set(value) = securePrefs.edit().putString(KEY_SUPABASE_ANON_KEY, value).apply()

    var cfClearance: String
        get() = securePrefs.getString(KEY_CF_CLEARANCE, "") ?: ""
        set(value) = securePrefs.edit().putString(KEY_CF_CLEARANCE, value).apply()

    var provisionalUserId: String
        get() = securePrefs.getString(KEY_PROVISIONAL_USER_ID, "") ?: ""
        set(value) = securePrefs.edit().putString(KEY_PROVISIONAL_USER_ID, value).apply()

    // Regular preferences
    var isLoggedIn: Boolean
        get() = regularPrefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = regularPrefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply()

    var isDarkTheme: Boolean
        get() = regularPrefs.getBoolean(KEY_DARK_THEME, false)
        set(value) = regularPrefs.edit().putBoolean(KEY_DARK_THEME, value).apply()

    var defaultModelId: String
        get() = regularPrefs.getString(KEY_DEFAULT_MODEL, "") ?: ""
        set(value) = regularPrefs.edit().putString(KEY_DEFAULT_MODEL, value).apply()

    var lastSelectedMode: String
        get() = regularPrefs.getString(KEY_LAST_MODE, "direct") ?: "direct"
        set(value) = regularPrefs.edit().putString(KEY_LAST_MODE, value).apply()

    var tokenExpiryEpoch: Long
        get() = regularPrefs.getLong(KEY_TOKEN_EXPIRY, 0L)
        set(value) = regularPrefs.edit().putLong(KEY_TOKEN_EXPIRY, value).apply()

    fun clearAll() {
        securePrefs.edit().clear().apply()
        regularPrefs.edit().clear().apply()
    }

    fun clearAuth() {
        securePrefs.edit().remove(KEY_AUTH_TOKEN).apply()
        regularPrefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .apply()
    }

    companion object {
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_SUPABASE_ANON_KEY = "supabase_anon_key"
        private const val KEY_CF_CLEARANCE = "cf_clearance"
        private const val KEY_PROVISIONAL_USER_ID = "provisional_user_id"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_DEFAULT_MODEL = "default_model"
        private const val KEY_LAST_MODE = "last_mode"
        private const val KEY_TOKEN_EXPIRY = "token_expiry"
    }
}
