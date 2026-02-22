package com.gavril.finalproject.api.response

import com.crocodic.core.api.ModelResponse
import com.google.gson.annotations.SerializedName

data class AuthResponse(
    val data: Data
): ModelResponse()

data class Data(
    val token: String?,
    val user: User
): ModelResponse()

data class User(
    val id: Int,
    val nama_lengkap: String,
    val email: String,
    val nomor_hp: Long
): ModelResponse()
/*
data class AuthResponse (
    @SerializedName("token")
    val token: String?,
    @SerializedName("id")
    val id: Int,
    @SerializedName("nama_lengkap")
    val nama_lengkap: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("nomor_hp")
    val nomor_hp: String,
): ModelResponse()*/
