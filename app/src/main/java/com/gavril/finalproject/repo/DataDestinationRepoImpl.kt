package com.gavril.finalproject.repo

import android.util.Log
import com.crocodic.core.api.ApiObserver
import com.gavril.finalproject.api.ApiService
import com.gavril.finalproject.api.response.DestinationResponse
import com.gavril.finalproject.model.DataDestination
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class DataDestinationRepoImpl @Inject constructor(private val apiService: ApiService): DataDestinationRepo {
    override fun getDestination(keyword: String): Flow<List<DataDestination>> = flow {
        ApiObserver.run({apiService.getDestination(keyword)},
            false,
            object : ApiObserver.ModelResponseListener<DestinationResponse>{
                override suspend fun onSuccess(response: DestinationResponse) {
                    Log.d("API", "Destination Response: ${response.destination}")
                    emit(response.destination)
                }
                override suspend fun onError(response: DestinationResponse) {
                    emit(emptyList())
                }
            })
    }
    override fun pagingDestination(page: Int, limit: Int): Flow<List<DataDestination>> {
        return flow {
            val response = apiService.pagingDestination(page, limit)
            emit(response.destination)
        }
    }
}