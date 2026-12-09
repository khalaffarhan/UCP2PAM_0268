package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.data.model.request.HewanRequest
import com.example.ucp2pam.data.model.response.Hewan
import com.example.ucp2pam.data.repository.AuthRepository
import com.example.ucp2pam.data.repository.HewanRepository
import com.example.ucp2pam.ui.state.UiState
import com.example.ucp2pam.util.SessionExpiredException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

class HewanViewModel(
    private val hewanRepository: HewanRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    // ---------- READ (list + search) ----------
    private val _listState = MutableStateFlow<UiState<List<Hewan>>>(UiState.Idle)
    val listState: StateFlow<UiState<List<Hewan>>> = _listState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredList: StateFlow<List<Hewan>> = combine(_listState, _searchQuery) { state, query ->
        val all = (state as? UiState.Success)?.data ?: emptyList()
        val q = query.trim()
        if (q.isEmpty()) all
        else all.filter {
            it.nama.contains(q, ignoreCase = true) || it.jenis.contains(q, ignoreCase = true)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ---------- READ (detail) ----------
    private val _detailState = MutableStateFlow<UiState<Hewan>>(UiState.Idle)
    val detailState: StateFlow<UiState<Hewan>> = _detailState.asStateFlow()

    // ---------- CREATE / UPDATE / DELETE ----------
    private val _actionState = MutableStateFlow<UiState<String>>(UiState.Idle)
    val actionState: StateFlow<UiState<String>> = _actionState.asStateFlow()

    fun onSearchChange(query: String) { _searchQuery.value = query }

    fun loadHewan() {
        viewModelScope.launch {
            _listState.value = UiState.Loading
            hewanRepository.getAll().fold(
                onSuccess = { _listState.value = UiState.Success(it) },
                onFailure = { _listState.value = UiState.Error(handleFailure(it)) }
            )
        }
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            hewanRepository.getById(id).fold(
                onSuccess = { _detailState.value = UiState.Success(it) },
                onFailure = { _detailState.value = UiState.Error(handleFailure(it)) }
            )
        }
    }

    fun createHewan(
        nama: String, jenis: String, tanggalLahir: String, harga: String, status: String
    ) {
        val request = buildRequest(nama, jenis, tanggalLahir, harga, status) ?: return
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            hewanRepository.create(request).fold(
                onSuccess = {
                    _actionState.value = UiState.Success("Data berhasil ditambahkan")
                    loadHewan()
                },
                onFailure = { _actionState.value = UiState.Error(handleFailure(it)) }
            )
        }
    }

    fun updateHewan(
        id: Int, nama: String, jenis: String, tanggalLahir: String, harga: String, status: String
    ) {
        val request = buildRequest(nama, jenis, tanggalLahir, harga, status) ?: return
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            hewanRepository.update(id, request).fold(
                onSuccess = {
                    _actionState.value = UiState.Success("Data berhasil diperbarui")
                    loadHewan()
                },
                onFailure = { _actionState.value = UiState.Error(handleFailure(it)) }
            )
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _actionState.value = UiState.Loading
            hewanRepository.delete(id).fold(
                onSuccess = {
                    _actionState.value = UiState.Success(it)
                    loadHewan()
                },
                onFailure = { _actionState.value = UiState.Error(handleFailure(it)) }
            )
        }
    }

    fun resetActionState() { _actionState.value = UiState.Idle }
    fun resetDetailState() { _detailState.value = UiState.Idle }

    // ---------- Helper ----------

    // Validasi form. Kalau tidak valid -> set Error dan return null
    private fun buildRequest(
        nama: String, jenis: String, tanggalLahir: String, harga: String, status: String
    ): HewanRequest? {
        val hargaInt = harga.trim().toIntOrNull()
        val error = when {
            nama.isBlank() -> "Nama hewan wajib diisi"
            jenis.isBlank() -> "Jenis hewan wajib diisi"
            hargaInt == null || hargaInt <= 0 -> "Harga harus berupa angka lebih dari 0"
            tanggalLahir.isNotBlank() && !isValidDate(tanggalLahir.trim()) ->
                "Format tanggal harus YYYY-MM-DD"
            else -> null
        }
        if (error != null) {
            _actionState.value = UiState.Error(error)
            return null
        }
        return HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggalLahir.trim().ifEmpty { null },
            harga = hargaInt!!,
            status = status
        )
    }

    private fun isValidDate(value: String): Boolean = try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(value)
        true
    } catch (e: Exception) {
        false
    }

    // Kalau token ditolak server -> hapus sesi, NavHost akan kembali ke Login
    private fun handleFailure(error: Throwable): String {
        if (error is SessionExpiredException) {
            viewModelScope.launch { authRepository.logout() }
        }
        return error.message ?: "Terjadi kesalahan"
    }
}