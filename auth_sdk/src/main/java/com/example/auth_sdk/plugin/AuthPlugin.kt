package com.example.auth_sdk.plugin

import android.util.Log
import com.example.auth_sdk.AuthManager
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.request.bearerAuth
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode

private const val TAG = "AuthPlugin"

class AuthPluginConfig {
    lateinit var authManager: AuthManager
}

val AuthPlugin = createClientPlugin("AuthPlugin", ::AuthPluginConfig) {
    val authManager = pluginConfig.authManager

    // 每個 request 自動帶 access token
    onRequest { request, _ ->
        val token = authManager.getAccessToken()
        if (token != null) {
            Log.d(TAG, "→ ${request.url} | injecting Bearer token")
            request.bearerAuth(token)
        } else {
            Log.w(TAG, "→ ${request.url} | no access token, sending without auth")
        }
    }

    // 收到 401 時自動 refresh 再 retry
    on(io.ktor.client.plugins.api.Send) { request ->
        val response = proceed(request)
        if (response.response.status == HttpStatusCode.Unauthorized) {
            Log.w(TAG, "← 401 ${request.url} | attempting token refresh")
            val refreshResult = authManager.refresh()
            if (refreshResult.isSuccess) {
                Log.d(TAG, "✓ refresh success, retrying ${request.url}")
                request.headers.remove(HttpHeaders.Authorization)
                val newToken = authManager.getAccessToken()
                if (newToken != null) {
                    request.bearerAuth(newToken)
                }
                proceed(request)
            } else {
                Log.e(TAG, "✗ refresh failed: ${refreshResult.exceptionOrNull()?.message}")
                response
            }
        } else {
            response
        }
    }
}
