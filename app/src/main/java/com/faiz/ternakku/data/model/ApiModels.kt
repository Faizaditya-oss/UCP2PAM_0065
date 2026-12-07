package com.faiz.ternakku.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserInfo
)

data class UserInfo(
    val id: String,
    val username: String
)

data class RegisterResponse(
    val message: String,
    val data: RegisteredUserInfo
)

data class RegisteredUserInfo(
    val id: String,
    val username: String,
    val email: String,
    val createdAt: String?,
    val updatedAt: String?
)

data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String,
    val createdAt: String,
    val updatedAt: String
)

data class HewanRequest(
    val nama: String,
    val jenis: String,
    @SerializedName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Int,
    val status: String
)

data class HewanResponse(
    val success: Boolean,
    val message: String,
    val data: Hewan
)

data class HewanListResponse(
    val success: Boolean,
    val message: String,
    val data: List<Hewan>
)

data class MessageResponse(
    val success: Boolean? = null,
    val message: String
)
