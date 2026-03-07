package com.gavril.finalproject.api.response

data class ProfileResponse (
    val massage: String?,
    val data: ProfileData?
)
data class ProfileData(
    val id: Int?,
    val nama_lengkap: String?,
    val email: String?,
    val nomor_hp: String?,
    val rowIndex: Int?
)