package com.example.ternakku.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.TernakRepository
import com.example.ternakku.repositori.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isRegisterSuccess: Boolean = false
)

class AuthViewModel(
    private val repository: TernakRepository,
    tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val tokenState: StateFlow<String?> = tokenManager.tokenFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val usernameState: StateFlow<String?> = tokenManager.usernameFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Email dan password wajib diisi")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _uiState.value = _uiState.value.copy(errorMessage = "Format email tidak valid")
            return
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.login(email, password)
            result.onSuccess { res ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    successMessage = res.message ?: "Login berhasil"
                )
            }.onFailure { err ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    errorMessage = err.message ?: "Login gagal"
                )
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        when {
            username.trim().length < 3 -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Username minimal 3 karakter")
                return
            }
            username.trim().contains(" ") -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Username tidak boleh mengandung spasi")
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Format email tidak valid")
                return
            }
            password.length < 8 -> {
                _uiState.value = _uiState.value.copy(errorMessage = "Password minimal 8 karakter")
                return
            }
        }

        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            val result = repository.register(username, email, password)
            result.onSuccess { res ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    successMessage = res.message ?: "Registrasi berhasil, silakan login",
                    isRegisterSuccess = true
                )
            }.onFailure { err ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    errorMessage = err.message ?: "Registrasi gagal"
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.value = AuthUiState()
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun resetRegisterState() {
        _uiState.value = _uiState.value.copy(isRegisterSuccess = false)
    }
}