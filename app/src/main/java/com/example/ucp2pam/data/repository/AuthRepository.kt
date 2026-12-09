package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.model.request.LoginRequest
import com.example.ucp2pam.data.model.request.RegisterRequest
import com.example.ucp2pam.data.model.response.AuthResponse
import com.example.ucp2pam.data.model.response.BaseResponse
import com.example.ucp2pam.data.model.response.UserData
import com.example.ucp2pam.data.remote.ApiService
import com.example.ucp2pam.util.safeApiCall
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    val tokenFlow: Flow<String?> = tokenManager.tokenFlow
    val usernameFlow: Flow<String?> = tokenManager.usernameFlow

    suspend fun login(email: String, password: String): Result<AuthResponse> {
        val result = safeApiCall { api.login(LoginRequest(email, password)) }

        return result.fold(
            onSuccess = { body ->
                val token = body.token
                if (token.isNullOrBlank()) {
                    Result.failure(Exception("Token tidak diterima dari server"))
                } else {
                    tokenManager.saveSession(token, body.user?.username ?: "")
                    Result.success(body)
                }
            },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun register(
        username: String,
        email: String,
        password: String
    ): Result<BaseResponse<UserData>> {
        return safeApiCall { api.register(RegisterRequest(username, email, password)) }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }
}