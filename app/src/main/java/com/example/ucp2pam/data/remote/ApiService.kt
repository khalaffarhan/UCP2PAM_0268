package com.example.ucp2pam.data.remote

import com.example.ucp2pam.data.model.request.HewanRequest
import com.example.ucp2pam.data.model.request.LoginRequest
import com.example.ucp2pam.data.model.request.RegisterRequest
import com.example.ucp2pam.data.model.response.AuthResponse
import com.example.ucp2pam.data.model.response.BaseResponse
import com.example.ucp2pam.data.model.response.Hewan
import com.example.ucp2pam.data.model.response.UserData
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // ---------- AUTH ----------
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<BaseResponse<UserData>>

    // ---------- HEWAN (butuh token) ----------
    @GET("hewan")
    suspend fun getAllHewan(): Response<BaseResponse<List<Hewan>>>

    @GET("hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): Response<BaseResponse<Hewan>>

    @POST("hewan")
    suspend fun createHewan(@Body request: HewanRequest): Response<BaseResponse<Hewan>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<BaseResponse<Hewan>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): Response<BaseResponse<Unit>>
}