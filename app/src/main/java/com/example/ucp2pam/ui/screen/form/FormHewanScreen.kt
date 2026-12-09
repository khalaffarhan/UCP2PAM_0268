package com.example.ucp2pam.ui.screen.form

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam.ui.state.UiState
import com.example.ucp2pam.ui.viewmodel.HewanViewModel
import com.example.ucp2pam.util.cleanDate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val STATUS_OPTIONS = listOf("tersedia" to "Tersedia", "terjual" to "Terjual")

private fun dateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC") // DatePicker bekerja dalam UTC
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    id: Int?,
    hewanViewModel: HewanViewModel,
    onBack: () -> Unit
) {
    val isEdit = id != null
    val detailState by hewanViewModel.detailState.collectAsStateWithLifecycle()
    val actionState by hewanViewModel.actionState.collectAsStateWithLifecycle()

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }

    var showDatePicker by remember { mutableStateOf(false) }
    // true setelah tombol Simpan ditekan -> hanya saat itu Success memicu navigasi kembali
    var submitted by remember { mutableStateOf(false) }
    // true setelah form terisi data lama (mode edit) -> cegah isi ulang menimpa ketikan user
    var prefilled by remember { mutableStateOf(!isEdit) }

    val snackbar = remember { SnackbarHostState() }

    // Mode edit: ambil data terbaru dari server
    LaunchedEffect(id) {
        hewanViewModel.resetActionState()
        if (id != null) {
            hewanViewModel.resetDetailState()
            hewanViewModel.loadDetail(id)
        }
    }

    // Isi form dengan data lama (hanya sekali, dan hanya jika id cocok)
    LaunchedEffect(detailState) {
        val s = detailState
        if (isEdit && !prefilled && s is UiState.Success && s.data.id == id) {
            nama = s.data.nama
            jenis = s.data.jenis
            tanggalLahir = s.data.tanggalLahir?.let { cleanDate(it) }?.takeIf { it != "-" } ?: ""
            harga = s.data.harga.toString()
            status = s.data.status
            prefilled = true
        }
    }

    // Hasil simpan: sukses -> kembali, gagal -> tampilkan pesan
    LaunchedEffect(actionState) {
        when (val s = actionState) {
            is UiState.Success -> if (submitted) onBack() // Home yang menampilkan snackbar sukses
            is UiState.Error -> {
                submitted = false
                snackbar.showSnackbar(s.message)
                hewanViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    val saving = actionState is UiState.Loading

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                // Mode edit: data belum siap
                isEdit && !prefilled && detailState is UiState.Error -> Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        (detailState as UiState.Error).message,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { id?.let { hewanViewModel.loadDetail(it) } }) {
                        Text("Coba lagi")
                    }
                }

                isEdit && !prefilled -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                else -> Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama hewan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = jenis,
                        onValueChange = { jenis = it },
                        label = { Text("Jenis hewan") },
                        placeholder = { Text("Contoh: Sapi, Kambing, Ayam") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = tanggalLahir,
                        onValueChange = { tanggalLahir = it },
                        label = { Text("Tanggal lahir (opsional)") },
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = harga,
                        onValueChange = { v -> harga = v.filter { it.isDigit() } },
                        label = { Text("Harga (Rp)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(16.dp))

                    Text("Status", style = MaterialTheme.typography.titleSmall)
                    STATUS_OPTIONS.forEach { (value, label) ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = status == value,
                                    onClick = { status = value },
                                    role = Role.RadioButton
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = status == value, onClick = null)
                            Text(label, Modifier.padding(start = 8.dp, top = 12.dp, bottom = 12.dp))
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            submitted = true
                            if (id == null) {
                                hewanViewModel.createHewan(nama, jenis, tanggalLahir, harga, status)
                            } else {
                                hewanViewModel.updateHewan(id, nama, jenis, tanggalLahir, harga, status)
                            }
                        },
                        enabled = !saving,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        if (saving) {
                            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                        } else {
                            Text(if (isEdit) "Simpan Perubahan" else "Simpan")
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        val initialMillis = remember {
            runCatching { dateFormat().parse(tanggalLahir.trim())?.time }.getOrNull()
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { tanggalLahir = dateFormat().format(Date(it)) }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Batal") } }
        ) {
            DatePicker(state = pickerState)
        }
    }
}