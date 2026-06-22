package com.example.auth_sdk.token

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "auth_tokens")

class DataStoreTokenStorage(context: Context) : TokenStorage {
    private val context = context.applicationContext

    private val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
    private val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")

    override suspend fun storeAccessToken(token: String) {
        context.dataStore.edit { prefs -> prefs[ACCESS_TOKEN_KEY] = token }
    }

    override suspend fun getAccessToken(): String? {
        return context.dataStore.data.map { prefs -> prefs[ACCESS_TOKEN_KEY] }.first()
    }

    override suspend fun storeRefreshToken(token: String) {
        context.dataStore.edit { prefs -> prefs[REFRESH_TOKEN_KEY] = token }
    }

    override suspend fun getRefreshToken(): String? {
        return context.dataStore.data.map { prefs -> prefs[REFRESH_TOKEN_KEY] }.first()
    }

    override suspend fun clearAccessToken() {
        context.dataStore.edit { prefs -> prefs.remove(ACCESS_TOKEN_KEY) }
    }

    override suspend fun clearToken() {
        context.dataStore.edit { prefs -> prefs.clear() }
    }
}
