package com.gavril.finalproject.repo

import com.gavril.finalproject.model.DataDestination
import kotlinx.coroutines.flow.Flow

interface DataDestinationRepo {
    fun getDestination(keyword: String): Flow<List<DataDestination>>
    fun pagingDestination(page: Int, limit: Int): Flow<List<DataDestination>>
}