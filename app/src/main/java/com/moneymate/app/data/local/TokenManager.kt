package com.moneymate.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "moneymate_prefs")

class TokenManager(private val context: Context) {
    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val USER_NAME_KEY = stringPreferencesKey("user_name")
        private val USER_EMAIL_KEY = stringPreferencesKey("user_email")
        private val CURRENCY_KEY = stringPreferencesKey("currency")
        private val DARK_MODE_KEY = booleanPreferencesKey("dark_mode")
        private val SERVER_URL_KEY = stringPreferencesKey("server_url")
        const val DEFAULT_BASE_URL = "http://192.168.1.3:5000/"
    }

    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[TOKEN_KEY] }
    val userNameFlow: Flow<String> = context.dataStore.data.map { it[USER_NAME_KEY] ?: "Moaz Elkersh" }
    val currencyFlow: Flow<String> = context.dataStore.data.map { it[CURRENCY_KEY] ?: "EGP" }
    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { it[DARK_MODE_KEY] ?: false }
    val serverUrlFlow: Flow<String> = context.dataStore.data.map { it[SERVER_URL_KEY] ?: DEFAULT_BASE_URL }

    fun getTokenSync(): String? = runBlocking {
        context.dataStore.data.first()[TOKEN_KEY]
    }

    fun getServerUrlSync(): String = runBlocking {
        val raw = context.dataStore.data.first()[SERVER_URL_KEY] ?: DEFAULT_BASE_URL
        if (raw.endsWith("/")) raw else "$raw/"
    }

    suspend fun saveSession(token: String, name: String, email: String, currency: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
            prefs[USER_NAME_KEY] = name
            prefs[USER_EMAIL_KEY] = email
            prefs[CURRENCY_KEY] = currency
        }
    }

    suspend fun updateUserProfile(name: String, currency: String) {
        context.dataStore.edit { prefs ->
            prefs[USER_NAME_KEY] = name
            prefs[CURRENCY_KEY] = currency
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[DARK_MODE_KEY] = enabled
        }
    }

    suspend fun setServerUrl(url: String) {
        val cleaned = url.trim().let { if (it.endsWith("/")) it else "$it/" }
        context.dataStore.edit { prefs ->
            prefs[SERVER_URL_KEY] = cleaned
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(TOKEN_KEY)
            prefs.remove(USER_NAME_KEY)
            prefs.remove(USER_EMAIL_KEY)
        }
    }
}
