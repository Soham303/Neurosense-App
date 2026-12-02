package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.neuroSenseDataStore by preferencesDataStore(name = "neurosense_prefs")

class SessionManager(private val context: Context) {

    companion object {
        private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val KEY_USER_ID = intPreferencesKey("user_id")
        private val KEY_USERNAME = stringPreferencesKey("username")
        private val KEY_EMAIL = stringPreferencesKey("email")
        private val KEY_BASE_URL = stringPreferencesKey("api_base_url")
        private val KEY_DEMO_FALLBACK = booleanPreferencesKey("demo_fallback_enabled")

        const val DEFAULT_BASE_URL = "http://10.0.2.2:8000/api/v1/"
    }

    @Volatile
    var cachedAccessToken: String? = null
        private set

    @Volatile
    var cachedRefreshToken: String? = null
        private set

    @Volatile
    var cachedBaseUrl: String = DEFAULT_BASE_URL
        private set

    @Volatile
    var cachedDemoFallback: Boolean = true
        private set

    val accessTokenFlow: Flow<String?> = context.neuroSenseDataStore.data.map { prefs ->
        prefs[KEY_ACCESS_TOKEN].also { cachedAccessToken = it }
    }

    val refreshTokenFlow: Flow<String?> = context.neuroSenseDataStore.data.map { prefs ->
        prefs[KEY_REFRESH_TOKEN].also { cachedRefreshToken = it }
    }

    val baseUrlFlow: Flow<String> = context.neuroSenseDataStore.data.map { prefs ->
        normalizeBaseUrl(prefs[KEY_BASE_URL] ?: DEFAULT_BASE_URL).also { cachedBaseUrl = it }
    }

    val demoFallbackFlow: Flow<Boolean> = context.neuroSenseDataStore.data.map { prefs ->
        (prefs[KEY_DEMO_FALLBACK] ?: true).also { cachedDemoFallback = it }
    }

    val userProfileFlow: Flow<UserProfile?> = context.neuroSenseDataStore.data.map { prefs ->
        val username = prefs[KEY_USERNAME]
        if (username.isNullOrBlank()) {
            null
        } else {
            UserProfile(
                id = prefs[KEY_USER_ID] ?: 1,
                username = username,
                email = prefs[KEY_EMAIL] ?: "$username@neurosense.ai"
            )
        }
    }

    suspend fun initializeCache() {
        val prefs = context.neuroSenseDataStore.data.first()
        cachedAccessToken = prefs[KEY_ACCESS_TOKEN]
        cachedRefreshToken = prefs[KEY_REFRESH_TOKEN]
        cachedBaseUrl = normalizeBaseUrl(prefs[KEY_BASE_URL] ?: DEFAULT_BASE_URL)
        cachedDemoFallback = prefs[KEY_DEMO_FALLBACK] ?: true
    }

    suspend fun saveTokens(access: String, refresh: String) {
        cachedAccessToken = access
        cachedRefreshToken = refresh
        context.neuroSenseDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = access
            prefs[KEY_REFRESH_TOKEN] = refresh
        }
    }

    suspend fun updateAccessToken(access: String) {
        cachedAccessToken = access
        context.neuroSenseDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = access
        }
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        context.neuroSenseDataStore.edit { prefs ->
            prefs[KEY_USER_ID] = profile.id
            prefs[KEY_USERNAME] = profile.username
            prefs[KEY_EMAIL] = profile.email
        }
    }

    suspend fun saveBaseUrl(url: String) {
        val normalized = normalizeBaseUrl(url)
        cachedBaseUrl = normalized
        context.neuroSenseDataStore.edit { prefs ->
            prefs[KEY_BASE_URL] = normalized
        }
    }

    suspend fun setDemoFallback(enabled: Boolean) {
        cachedDemoFallback = enabled
        context.neuroSenseDataStore.edit { prefs ->
            prefs[KEY_DEMO_FALLBACK] = enabled
        }
    }

    suspend fun clearSession() {
        cachedAccessToken = null
        cachedRefreshToken = null
        context.neuroSenseDataStore.edit { prefs ->
            prefs.remove(KEY_ACCESS_TOKEN)
            prefs.remove(KEY_REFRESH_TOKEN)
            prefs.remove(KEY_USER_ID)
            prefs.remove(KEY_USERNAME)
            prefs.remove(KEY_EMAIL)
        }
    }

    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim().ifBlank { DEFAULT_BASE_URL }
        val withScheme = if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            "http://$trimmed"
        } else {
            trimmed
        }
        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }
}
