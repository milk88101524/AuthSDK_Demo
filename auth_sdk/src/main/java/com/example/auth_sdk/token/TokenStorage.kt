package com.example.auth_sdk.token

interface TokenStorage {
    suspend fun storeAccessToken(token: String)
    suspend fun getAccessToken(): String?
    suspend fun storeRefreshToken(token: String)
    suspend fun getRefreshToken(): String?
    suspend fun clearAccessToken()
    suspend fun clearToken()
}