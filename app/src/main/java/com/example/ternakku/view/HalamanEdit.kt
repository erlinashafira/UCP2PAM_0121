package com.example.ternakku.view

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ternakku.viewmodel.HewanViewModel

@Composable
fun HalamanEdit(
    hewanId: Int,
    viewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val hewan = uiState.selectedHewan

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }

    LaunchedEffect(hewanId) {
        if (hewan == null || hewan.id != hewanId) {
            viewModel.loadHewanById(hewanId)
        }
    }

    LaunchedEffect(hewan) {
        hewan?.let {
            nama = it.nama
            jenis = it.jenis
            tanggalLahir = it.tanggalLahir.orEmpty()
            harga = it.harga.toString()
            status = it.status
        }
    }

    LaunchedEffect(uiState.isActionSuccess) {
        if (uiState.isActionSuccess) {
            viewModel.resetActionSuccess()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = "Edit Hewan Ternak",
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        FormHewanBody(
            nama = nama,
            onNamaChange = { nama = it; viewModel.clearMessages() },
            jenis = jenis,
            onJenisChange = { jenis = it; viewModel.clearMessages() },
            tanggalLahir = tanggalLahir,
            onTanggalLahirChange = { tanggalLahir = it; viewModel.clearMessages() },
            harga = harga,
            onHargaChange = { harga = it.filter { ch -> ch.isDigit() }; viewModel.clearMessages() },
            status = status,
            onStatusChange = { status = it },
            errorMessage = uiState.errorMessage,
            isLoading = uiState.isLoading,
            submitLabel = "Perbarui",
            onSubmit = {
                viewModel.updateHewan(hewanId, nama, jenis, tanggalLahir, harga, status)
            },
            modifier = modifier.padding(innerPadding)
        )
    }
}