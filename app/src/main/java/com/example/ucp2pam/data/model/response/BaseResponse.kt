package com.example.ucp2pam.data.model.response

data class BaseResponse<T>(
    val success: Boolean? = null,
    val message: String? = null,
    val data: T? = null
)