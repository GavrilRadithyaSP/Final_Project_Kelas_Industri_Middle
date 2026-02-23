package com.gavril.finalproject.api.request

data class LoginRequest(
    val email: String,
    val password: String
)

data class User(
    val id: Int,
    val nama_lengkap: String,
    val email: String,
    val nomor_hp: String
)

data class LoginData(
    val token: String,
    val user: User
)