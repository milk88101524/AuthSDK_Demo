package com.example.auth_sdk.api

import com.example.auth_sdk.model.ApiResponse
import com.example.auth_sdk.model.LoginRequest
import com.example.auth_sdk.model.LoginResponse
import com.example.auth_sdk.model.RefreshTokenRequest
import com.example.auth_sdk.model.UserResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class AuthApi(baseUrl: String) {
    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }.config {
        defaultRequest {
            url(baseUrl)
            contentType(ContentType.Application.Json)
        }
    }

    suspend fun login(request: LoginRequest): ApiResponse<LoginResponse> =
        client.post("/auth/login") { setBody(request) }.body()

    suspend fun register(request: LoginRequest): ApiResponse<UserResponse> =
        client.post("/auth/register") { setBody(request) }.body()

    suspend fun refresh(request: RefreshTokenRequest): ApiResponse<LoginResponse> =
        client.post("/auth/refresh") { setBody(request) }.body()

    suspend fun logout(request: RefreshTokenRequest, accessToken: String): ApiResponse<String> =
        client.post("/auth/logout") {
            bearerAuth(accessToken)
            setBody(request)
        }.body()

    suspend fun me(accessToken: String): ApiResponse<UserResponse> =
        client.get("/auth/me") {
            bearerAuth(accessToken)
        }.body()
}
