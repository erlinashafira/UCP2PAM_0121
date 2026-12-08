package com.example.ternakku.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.viewmodel.HewanViewModel

@Composable
fun HalamanEntry(
    viewModel: HewanViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }

    LaunchedEffect(uiState.isActionSuccess) {
        if (uiState.isActionSuccess) {
            viewModel.resetActionSuccess()
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = "Tambah Hewan Ternak",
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
            submitLabel = "Simpan",
            onSubmit = {
                viewModel.createHewan(nama, jenis, tanggalLahir, harga, status)
            },
            modifier = modifier.padding(innerPadding)
        )
    }
}

@Composable
fun FormHewanBody(
    nama: String,
    onNamaChange: (String) -> Unit,
    jenis: String,
    onJenisChange: (String) -> Unit,
    tanggalLahir: String,
    onTanggalLahirChange: (String) -> Unit,
    harga: String,
    onHargaChange: (String) -> Unit,
    status: String,
    onStatusChange: (String) -> Unit,
    errorMessage: String?,
    isLoading: Boolean,
    submitLabel: String,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = nama,
            onValueChange = onNamaChange,
            label = { Text("Nama Hewan") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = jenis,
            onValueChange = onJenisChange,
            label = { Text("Jenis (misal: Sapi, Kambing)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = tanggalLahir,
            onValueChange = onTanggalLahirChange,
            label = { Text("Tanggal Lahir (YYYY-MM-DD, opsional)") },
            placeholder = { Text("2025-05-10") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = harga,
            onValueChange = onHargaChange,
            label = { Text("Harga (Rp)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Status", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("tersedia", "terjual").forEach { itemStatus ->
                FilterChip(
                    selected = status == itemStatus,
                    onClick = { onStatusChange(itemStatus) },
                    label = { Text(itemStatus.replaceFirstChar { it.uppercase() }) }
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSubmit,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(submitLabel)
            }
        }
    }
}