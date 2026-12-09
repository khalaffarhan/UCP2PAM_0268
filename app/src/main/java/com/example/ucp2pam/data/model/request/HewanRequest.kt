package com.example.ucp2pam.data.model.request

import com.google.gson.annotations.SerializedName

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,   // format YYYY-MM-DD
    val harga: Int,
    val status: String           // "tersedia" atau "terjual"
)