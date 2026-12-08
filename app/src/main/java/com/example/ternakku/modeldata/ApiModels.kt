package com.example.ternakku.modeldata

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserData(
    val id: String,
    val username: String,
    val email: String? = null
)

data class RegisterResponse(
    val message: String? = null,
    val data: UserData? = null
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserData? = null
)

data class ValidationErrorItem(
    val msg: String? = null,
    val path: String? = null
)

data class ApiErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<ValidationErrorItem>? = null
)

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Int,
    val status: String = "tersedia"
)

data class HewanListResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: List<Hewan>? = null
)

data class HewanDetailResponse(
    val success: Boolean = false,
    val message: String? = null,
    val data: Hewan? = null
)

data class BasicResponse(
    val success: Boolean? = null,
    val message: String? = null
)