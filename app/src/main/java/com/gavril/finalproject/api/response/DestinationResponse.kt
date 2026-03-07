package com.gavril.finalproject.api.response

import com.crocodic.core.api.ModelResponse
import com.gavril.finalproject.model.DataDestination
import com.google.gson.annotations.SerializedName

data class DestinationResponse (
    @SerializedName("data")
    val data: DataWisata
): ModelResponse()
data class DataWisata (
    @SerializedName("wisataList")
    val destination: List<DataDestination>
)