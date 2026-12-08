package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.ContainerApp

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            val container = ContainerApp.getInstance(aplikasiKonteks())
            AuthViewModel(
                repository = container.ternakRepository,
                tokenManager = container.tokenManager
            )
        }
        initializer {
            val container = ContainerApp.getInstance(aplikasiKonteks())
            HewanViewModel(
                repository = container.ternakRepository
            )
        }
    }
}

fun CreationExtras.aplikasiKonteks() =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!