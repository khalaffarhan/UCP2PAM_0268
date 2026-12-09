package com.example.ucp2pam.util

import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

// Dilempar saat token ditolak server (401/403) -> UI harus kembali ke Login
class SessionExpiredException(message: String) : Exception(message)

suspend fun <T> safeApiCall(
    sessionAware: Boolean = false,
    call: suspend () -> Response<T>
): Result<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) Result.success(body)
            else Result.failure(Exception("Respon server kosong"))
        } else {
            val message = parseErrorMessage(response.errorBody()?.string(), response.code())
            val expired = sessionAware && (response.code() == 401 || response.code() == 403)
            if (expired) Result.failure(SessionExpiredException(message))
            else Result.failure(Exception(message))
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: UnknownHostException) {
        Result.failure(Exception("Tidak ada koneksi internet"))
    } catch (e: SocketTimeoutException) {
        Result.failure(Exception("Koneksi timeout, coba lagi"))
    } catch (e: IOException) {
        Result.failure(Exception("Gagal terhubung ke server"))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
    }
}

fun parseErrorMessage(errorBody: String?, code: Int): String {
    if (!errorBody.isNullOrBlank()) {
        try {
            val json = JsonParser.parseString(errorBody).asJsonObject

            // Format 1: { "message": "..." }
            val message = json.get("message")
            if (message != null && !message.isJsonNull) return message.asString

            // Format 2: { "errors": [ { "msg": "..." } ] }
            val errors = json.getAsJsonArray("errors")
            if (errors != null && errors.size() > 0) {
                return errors.mapNotNull {
                    it.asJsonObject.get("msg")?.asString
                }.joinToString("\n")
            }
        } catch (_: Exception) {
            // body bukan JSON, lanjut ke pesan default
        }
    }
    return when (code) {
        400 -> "Data yang dikirim tidak valid"
        401 -> "Email atau password salah"
        403 -> "Sesi berakhir, silakan login ulang"
        404 -> "Data tidak ditemukan"
        500 -> "Terjadi kesalahan di server"
        else -> "Terjadi kesalahan (kode $code)"
    }
}