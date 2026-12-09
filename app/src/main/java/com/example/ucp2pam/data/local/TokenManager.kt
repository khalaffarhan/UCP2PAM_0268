package com.example.ucp2pam.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "ternakku_prefs")

class TokenManager(private val context: Context) {

    companion object {
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
        private val USERNAME_KEY = stringPreferencesKey("username")
    }

    // Flow: dipakai UI untuk mengamati status login
    val tokenFlow: Flow<String?> = context.dataStore.data.map { it[TOKEN_KEY] }
    val usernameFlow: Flow<String?> = context.dataStore.data.map { it[USERNAME_KEY] }

    // Ambil token sekali (dipakai oleh interceptor)
    suspend fun getToken(): String? = tokenFlow.first()

    suspend fun saveSession(token: String, username: String) {
        context.dataStore.edit {
            it[TOKEN_KEY] = token
            it[USERNAME_KEY] = username
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}