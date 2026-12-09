package com.example.ucp2pam.data.repository

import com.example.ucp2pam.data.model.request.HewanRequest
import com.example.ucp2pam.data.model.response.Hewan
import com.example.ucp2pam.data.remote.ApiService
import com.example.ucp2pam.util.safeApiCall

class HewanRepository(private val api: ApiService) {

    suspend fun getAll(): Result<List<Hewan>> =
        safeApiCall(sessionAware = true) { api.getAllHewan() }
            .map { it.data ?: emptyList() }

    suspend fun getById(id: Int): Result<Hewan> =
        safeApiCall(sessionAware = true) { api.getHewanById(id) }
            .mapCatching { it.data ?: throw Exception("Data hewan tidak ditemukan") }

    suspend fun create(request: HewanRequest): Result<Hewan> =
        safeApiCall(sessionAware = true) { api.createHewan(request) }
            .mapCatching { it.data ?: throw Exception("Gagal menambahkan data") }

    suspend fun update(id: Int, request: HewanRequest): Result<Hewan> =
        safeApiCall(sessionAware = true) { api.updateHewan(id, request) }
            .mapCatching { it.data ?: throw Exception("Gagal memperbarui data") }

    suspend fun delete(id: Int): Result<String> =
        safeApiCall(sessionAware = true) { api.deleteHewan(id) }
            .map { it.message ?: "Data berhasil dihapus" }
}