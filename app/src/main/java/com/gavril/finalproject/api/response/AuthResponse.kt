package com.gavril.finalproject.api.response

data class AuthResponse(
    val code: Int,
    val status: String,
    val message: String,
    val data: AuthData?
)

data class AuthData(
    val token: String?,
    val user: User?
)

data class RegisterResponse (
    val message: String,
    val data: RegisterData
)

data class RegisterData(
    val token: String,
    val user: User
)

data class User(
    val id: Int,
    val nama_lengkap: String,
    val email: String,
    val nomor_hp: String   //UBAH jadi String (WAJIB)
)