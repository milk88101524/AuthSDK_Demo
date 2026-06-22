package com.example.auth_sdk

import com.example.auth_sdk.api.AuthApi
import com.example.auth_sdk.model.ApiResponse
import com.example.auth_sdk.model.LoginRequest
import com.example.auth_sdk.model.LoginResponse
import com.example.auth_sdk.model.RefreshTokenRequest
import com.example.auth_sdk.model.UserResponse
import com.example.auth_sdk.token.TokenStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthManager(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage,
) {
    companion object {
        fun create(baseUrl: String, tokenStorage: TokenStorage): AuthManager =
            AuthManager(AuthApi(baseUrl), tokenStorage)
    }

    private suspend fun <T> execute(block: suspend () -> ApiResponse<T>): Result<T> =
        withContext(Dispatchers.IO) {
            try {
                val body = block()
                if (body.success && body.data != null) {
                    Result.success(body.data)
                } else {
                    Result.failure(Exception(body.error?.message ?: "Unknown error"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun login(email: String, password: String): Result<LoginResponse> = execute {
        val response = authApi.login(LoginRequest(email, password))
        if (response.success && response.data != null) {
            tokenStorage.storeAccessToken(response.data.accessToken)
            tokenStorage.storeRefreshToken(response.data.refreshToken)
        }
        response
    }

    suspend fun register(email: String, password: String): Result<UserResponse> = execute {
        authApi.register(LoginRequest(email, password))
    }

    suspend fun logout(): Result<String> = execute {
        val accessToken = tokenStorage.getAccessToken() ?: throw Exception("Not logged in")
        val refreshToken = tokenStorage.getRefreshToken() ?: throw Exception("Not logged in")
        val response = authApi.logout(RefreshTokenRequest(refreshToken), accessToken)
        if (response.success) tokenStorage.clearToken()
        response
    }

    suspend fun getCurrentUser(): Result<UserResponse> = execute {
        val accessToken = tokenStorage.getAccessToken() ?: throw Exception("Not logged in")
        authApi.me(accessToken)
    }

    suspend fun refresh(): Result<LoginResponse> = execute {
        val refreshToken = tokenStorage.getRefreshToken() ?: throw Exception("Not logged in")
        val response = authApi.refresh(RefreshTokenRequest(refreshToken))
        if (response.success && response.data != null) {
            tokenStorage.storeAccessToken(response.data.accessToken)
            tokenStorage.storeRefreshToken(response.data.refreshToken)
        }
        response
    }

    suspend fun getAccessToken(): String? = tokenStorage.getAccessToken()

    suspend fun isLoggedIn(): Boolean = tokenStorage.getAccessToken() != null

    /** 僅清除 access token，保留 refresh token，用於測試 401 auto-refresh 流程 */
    suspend fun clearAccessTokenForTest() = tokenStorage.clearAccessToken()
}
