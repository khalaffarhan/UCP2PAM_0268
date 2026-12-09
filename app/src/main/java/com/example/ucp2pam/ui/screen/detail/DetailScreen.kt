package com.example.ucp2pam.ui.screen.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ucp2pam.data.model.response.Hewan
import com.example.ucp2pam.ui.state.UiState
import com.example.ucp2pam.ui.viewmodel.HewanViewModel
import com.example.ucp2pam.util.cleanDate
import com.example.ucp2pam.util.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    id: Int,
    hewanViewModel: HewanViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit
) {
    val detailState by hewanViewModel.detailState.collectAsStateWithLifecycle()
    val actionState by hewanViewModel.actionState.collectAsStateWithLifecycle()

    val snackbar = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }
    // Penanda bahwa aksi hapus berasal dari layar ini (agar state lama tidak memicu navigasi)
    var deleting by remember { mutableStateOf(false) }

    // Muat ulang tiap layar dibuka (termasuk setelah kembali dari form edit)
    LaunchedEffect(id) {
        hewanViewModel.resetDetailState()
        hewanViewModel.loadDetail(id)
    }

    LaunchedEffect(actionState) {
        if (!deleting) return@LaunchedEffect
        when (val s = actionState) {
            // Jangan reset: HomeScreen yang menampilkan snackbar "berhasil dihapus"
            is UiState.Success -> onBack()
            is UiState.Error -> {
                deleting = false
                snackbar.showSnackbar(s.message)
                hewanViewModel.resetActionState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    val loaded = detailState is UiState.Success
                    IconButton(onClick = onEdit, enabled = loaded) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(onClick = { showDeleteDialog = true }, enabled = loaded) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when (val s = detailState) {
                is UiState.Idle, is UiState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                is UiState.Error -> Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { hewanViewModel.loadDetail(id) }) { Text("Coba lagi") }
                }

                is UiState.Success -> {
                    // Cegah data hewan lain (state lama) tampil sesaat
                    if (s.data.id != id) {
                        CircularProgressIndicator(Modifier.align(Alignment.Center))
                    } else {
                        DetailContent(s.data)
                    }
                }
            }

            if (actionState is UiState.Loading && deleting) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
        }
    }

    if (showDeleteDialog) {
        val nama = (detailState as? UiState.Success)?.data?.nama ?: "ini"
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus data?") },
            text = { Text("Data \"$nama\" akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    deleting = true
                    hewanViewModel.deleteHewan(id)
                }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") } }
        )
    }
}

@Composable
private fun DetailContent(hewan: Hewan) {
    val tersedia = hewan.status == "tersedia"

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            hewan.nama,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(hewan.jenis, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            hewan.status.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelLarge,
            color = if (tersedia) MaterialTheme.colorScheme.tertiary
            else MaterialTheme.colorScheme.error
        )
        Spacer(Modifier.height(16.dp))

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                InfoRow("ID", hewan.id.toString())
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                InfoRow("Nama", hewan.nama)
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                InfoRow("Jenis", hewan.jenis)
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                InfoRow("Tanggal Lahir", cleanDate(hewan.tanggalLahir))
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                InfoRow("Harga", formatRupiah(hewan.harga))
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                InfoRow("Status", hewan.status.replaceFirstChar { it.uppercase() })
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
    }
}