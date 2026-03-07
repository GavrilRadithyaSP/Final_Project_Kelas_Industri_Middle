package com.gavril.finalproject.api.response

import com.gavril.finalproject.model.DataDestination

data class SearchResponse (
    val data: SearchData?
)

data class SearchData (
    val results: List<DataDestination>
)