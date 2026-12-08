package com.example.ternakku.repositori

import android.content.Context
import com.example.ternakku.apiservice.RetrofitClient

class ContainerApp(context: Context) {
    val tokenManager: TokenManager = TokenManager(context.applicationContext)
    val ternakRepository: TernakRepository = TernakRepository(
        apiService = RetrofitClient.apiService,
        tokenManager = tokenManager
    )

    companion object {
        @Volatile
        private var INSTANCE: ContainerApp? = null

        fun getInstance(context: Context): ContainerApp {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ContainerApp(context).also { INSTANCE = it }
            }
        }
    }
}