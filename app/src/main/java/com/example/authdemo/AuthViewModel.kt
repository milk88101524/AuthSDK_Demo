package com.example.authdemo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.auth_sdk.AuthManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authManager: AuthManager,
) : ViewModel() {

    private val _status = MutableStateFlow("")
    val status: StateFlow<String> = _status.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            authManager.login(email, password)
                .onSuccess { _status.value = "Login success" }
                .onFailure { _status.value = "Error: ${it.message}" }
        }
    }

    fun register(email: String, password: String) {
        viewModelScope.launch {
            authManager.register(email, password)
                .onSuccess { _status.value = "Register success: ${it.email}" }
                .onFailure { _status.value = "Error: ${it.message}" }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authManager.logout()
                .onSuccess { _status.value = it }
                .onFailure { _status.value = "Error: ${it.message}" }
        }
    }

    fun getCurrentUser() {
        viewModelScope.launch {
            authManager.getCurrentUser()
                .onSuccess { _status.value = "User: ${it.email}" }
                .onFailure { _status.value = "Error: ${it.message}" }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            authManager.refresh()
                .onSuccess { _status.value = "Refresh success: ${it.accessToken}" }
                .onFailure { _status.value = "Error: ${it.message}" }
        }
    }

    fun clearAccessTokenForTest() {
        viewModelScope.launch {
            authManager.clearAccessTokenForTest()
            _status.value = "[Test] Access token cleared, refresh token kept"
        }
    }
}
