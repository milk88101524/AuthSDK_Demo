package com.example.authdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.auth_sdk.AuthManager
import com.example.auth_sdk.plugin.AuthPlugin
import com.example.auth_sdk.token.DataStoreTokenStorage
import com.example.authdemo.ui.theme.AuthDemoTheme
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.url
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class MainActivity : ComponentActivity() {
    private lateinit var authVM: AuthViewModel
    private lateinit var booksVM: BooksViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val authManager = AuthManager.create(
            "http://10.0.2.2:8000",
            DataStoreTokenStorage(this)
        )
        authVM = AuthViewModel(authManager)

        // 帶 AuthPlugin 的 Ktor client，call /books 時自動帶 Bearer token
        val authenticatedClient = HttpClient(CIO) {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
            install(AuthPlugin) {
                this.authManager = authManager
            }
            defaultRequest {
                url("http://10.0.2.2:8000")
            }
        }
        booksVM = BooksViewModel(BookApi(authenticatedClient))

        enableEdgeToEdge()
        setContent {
            AuthDemoTheme {
                HomePage(authVM = authVM, booksVM = booksVM)
            }
        }
    }
}
