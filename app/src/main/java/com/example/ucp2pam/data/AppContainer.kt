package com.example.ucp2pam.data

import android.content.Context
import com.example.ucp2pam.data.local.TokenManager
import com.example.ucp2pam.data.remote.RetrofitClient
import com.example.ucp2pam.data.repository.AuthRepository
import com.example.ucp2pam.data.repository.HewanRepository

class AppContainer(context: Context) {
    private val tokenManager = TokenManager(context.applicationContext)
    private val apiService = RetrofitClient.createApiService(tokenManager)

    val authRepository = AuthRepository(apiService, tokenManager)
    val hewanRepository = HewanRepository(apiService)
}