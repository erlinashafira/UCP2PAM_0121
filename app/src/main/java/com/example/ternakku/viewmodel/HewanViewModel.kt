package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HewanUiState(
    val isLoading: Boolean = false,
    val hewanList: List<Hewan> = emptyList(),
    val filteredList: List<Hewan> = emptyList(),
    val searchQuery: String = "",
    val selectedStatusFilter: String = "semua",
    val selectedHewan: Hewan? = null,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val isActionSuccess: Boolean = false
)

class HewanViewModel(
    private val repository: TernakRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState.asStateFlow()

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = repository.getAllHewan()
            result.onSuccess { list ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    hewanList = list,
                    filteredList = applyFilter(
                        list,
                        _uiState.value.searchQuery,
                        _uiState.value.selectedStatusFilter
                    )
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Gagal memuat data"
                )
            }
        }
    }

    fun loadHewanById(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = repository.getHewanById(id)
            result.onSuccess { hewan ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    selectedHewan = hewan
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Gagal memuat detail hewan"
                )
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        val current = _uiState.value
        _uiState.value = current.copy(
            searchQuery = query,
            filteredList = applyFilter(current.hewanList, query, current.selectedStatusFilter)
        )
    }

    fun onStatusFilterChange(status: String) {
        val current = _uiState.value
        _uiState.value = current.copy(
            selectedStatusFilter = status,
            filteredList = applyFilter(current.hewanList, current.searchQuery, status)
        )
    }

    private fun applyFilter(
        list: List<Hewan>,
        query: String,
        status: String
    ): List<Hewan> {
        return list.filter { item ->
            val cocokQuery = query.isBlank() ||
                    item.nama.contains(query, ignoreCase = true) ||
                    item.jenis.contains(query, ignoreCase = true)
            val cocokStatus = status == "semua" || item.status.equals(status, ignoreCase = true)
            cocokQuery && cocokStatus
        }
    }

    fun createHewan(
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Nama, jenis, dan harga (> 0) wajib diisi dengan benar"
            )
            return
        }

        val tgl = tanggalLahir.trim().ifBlank { null }
        if (tgl != null && !Regex("""\d{4}-\d{2}-\d{2}""").matches(tgl)) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Format tanggal lahir harus YYYY-MM-DD (contoh: 2025-05-10)"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val req = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = tgl,
                harga = harga,
                status = status
            )
            val result = repository.createHewan(req)
            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    actionMessage = "Data ternak berhasil ditambahkan",
                    isActionSuccess = true
                )
                loadHewan()
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Gagal menambahkan data"
                )
            }
        }
    }

    fun updateHewan(
        id: Int,
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) {
        val harga = hargaText.toIntOrNull()
        if (nama.isBlank() || jenis.isBlank() || harga == null || harga <= 0) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Nama, jenis, dan harga (> 0) wajib diisi dengan benar"
            )
            return
        }

        val tgl = tanggalLahir.trim().ifBlank { null }
        if (tgl != null && !Regex("""\d{4}-\d{2}-\d{2}""").matches(tgl)) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Format tanggal lahir harus YYYY-MM-DD (contoh: 2025-05-10)"
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val req = HewanRequest(
                nama = nama.trim(),
                jenis = jenis.trim(),
                tanggalLahir = tgl,
                harga = harga,
                status = status
            )
            val result = repository.updateHewan(id, req)
            result.onSuccess { updated ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    selectedHewan = updated,
                    actionMessage = "Data ternak berhasil diperbarui",
                    isActionSuccess = true
                )
                loadHewan()
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Gagal memperbarui data"
                )
            }
        }
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val result = repository.deleteHewan(id)
            result.onSuccess { msg ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    selectedHewan = null,
                    actionMessage = msg,
                    isActionSuccess = true
                )
                loadHewan()
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = err.message ?: "Gagal menghapus data"
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, actionMessage = null)
    }

    fun resetActionSuccess() {
        _uiState.value = _uiState.value.copy(isActionSuccess = false)
    }
}