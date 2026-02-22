package com.gavril.finalproject.api.response

import com.crocodic.core.api.ModelResponse
import com.gavril.finalproject.model.DataDestination
import com.google.gson.annotations.SerializedName

data class DestinationResponse (
    @SerializedName("wisataList")
    val destination: List<DataDestination>
): ModelResponse()