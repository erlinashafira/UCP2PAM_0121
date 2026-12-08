package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ApiService
import com.example.ternakku.modeldata.ApiErrorResponse
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.modeldata.RegisterResponse
import com.google.gson.Gson
import retrofit2.Response

class TernakRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    private val gson = Gson()

    private fun <T> parseError(response: Response<T>): String {
        return try {
            val rawError = response.errorBody()?.string()
            if (rawError.isNullOrBlank()) {
                "Terjadi kesalahan (kode ${response.code()})"
            } else {
                val parsed = gson.fromJson(rawError, ApiErrorResponse::class.java)
                when {
                    !parsed.errors.isNullOrEmpty() ->
                        parsed.errors.firstOrNull()?.msg ?: "Validasi input gagal"
                    !parsed.message.isNullOrBlank() ->
                        parsed.message
                    else ->
                        "Terjadi kesalahan (kode ${response.code()})"
                }
            }
        } catch (e: Exception) {
            "Gagal memproses respons server (${response.code()})"
        }
    }

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            val body = response.body()
            if (response.isSuccessful && body != null && !body.token.isNullOrBlank()) {
                tokenManager.saveSession(
                    token = body.token,
                    userId = body.user?.id.orEmpty(),
                    username = body.user?.username.orEmpty()
                )
                Result.success(body)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend menyala."))
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(username.trim(), email.trim(), password)
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan backend menyala."))
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }

    suspend fun getAllHewan(): Result<List<Hewan>> {
        return try {
            val response = apiService.getAllHewan()
            val body = response.body()
            if (response.isSuccessful && body != null && body.success) {
                Result.success(body.data.orEmpty())
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memuat data ternak. Periksa koneksi server."))
        }
    }

    suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal mengambil detail ternak."))
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menambahkan data ternak."))
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request)
            val body = response.body()
            if (response.isSuccessful && body?.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal memperbarui data ternak."))
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.message ?: "Data hewan berhasil dihapus")
            } else {
                Result.failure(Exception(parseError(response)))
            }
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menghapus data ternak."))
        }
    }
}