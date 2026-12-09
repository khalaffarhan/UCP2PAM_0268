package com.example.ucp2pam.data.model.response

data class AuthResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserData? = null
)

data class UserData(
    val id: String? = null,
    val username: String? = null,
    val email: String? = null
)