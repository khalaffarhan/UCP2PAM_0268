package com.example.ucp2pam.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.model.response.AuthResponse
import com.example.ucp2pam.data.repository.AuthRepository
import com.example.ucp2pam.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<AuthResponse>>(UiState.Idle)
    val loginState: StateFlow<UiState<AuthResponse>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val registerState: StateFlow<UiState<String>> = _registerState.asStateFlow()

    // null = masih membaca DataStore, true = sudah login, false = belum login
    val isLoggedIn: StateFlow<Boolean?> = repository.tokenFlow
        .map { !it.isNullOrBlank() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val username: StateFlow<String> = repository.usernameFlow
        .map { it ?: "" }
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Error("Email dan password wajib diisi")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _loginState.value = UiState.Error("Format email tidak valid")
            return
        }

        viewModelScope.launch {
            _loginState.value = UiState.Loading
            repository.login(email.trim(), password).fold(
                onSuccess = { _loginState.value = UiState.Success(it) },
                onFailure = { _loginState.value = UiState.Error(it.message ?: "Login gagal") }
            )
        }
    }

    fun register(username: String, email: String, password: String) {
        val error = when {
            username.isBlank() || email.isBlank() || password.isBlank() ->
                "Semua field wajib diisi"
            username.trim().length < 3 -> "Username minimal 3 karakter"
            username.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Format email tidak valid"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        if (error != null) {
            _registerState.value = UiState.Error(error)
            return
        }

        viewModelScope.launch {
            _registerState.value = UiState.Loading
            repository.register(username.trim(), email.trim(), password).fold(
                onSuccess = {
                    _registerState.value =
                        UiState.Success(it.message ?: "Registrasi berhasil, silakan login")
                },
                onFailure = {
                    _registerState.value = UiState.Error(it.message ?: "Registrasi gagal")
                }
            )
        }
    }

    fun resetLoginState() { _loginState.value = UiState.Idle }
    fun resetRegisterState() { _registerState.value = UiState.Idle }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }
}