package com.gavril.finalproject.model

import com.google.gson.annotations.SerializedName

data class DataDestination(
    @SerializedName("id")
    val id: Int,
    @SerializedName("image_url")
    val image_url: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("lokasi")
    val lokasi: String,
    @SerializedName("deskripsi")
    val deskripsi: String,
)