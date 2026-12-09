package com.example.ucp2pam.util

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Int): String =
    NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
    }.format(value)

// Backend mengirim DATEONLY (YYYY-MM-DD) atau kadang ISO penuh; ambil 10 karakter pertama
fun cleanDate(value: String?): String =
    if (value.isNullOrBlank()) "-" else value.take(10)