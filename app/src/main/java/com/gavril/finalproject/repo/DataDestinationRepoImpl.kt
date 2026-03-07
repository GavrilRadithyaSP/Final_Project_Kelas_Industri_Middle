package com.gavril.finalproject.repo

import android.util.Log
import com.crocodic.core.api.ApiObserver
import com.gavril.finalproject.api.ApiService
import com.gavril.finalproject.api.response.DestinationResponse
import com.gavril.finalproject.api.response.ProfileData
import com.gavril.finalproject.api.response.ProfileResponse
import com.gavril.finalproject.api.response.RegisterResponse
import com.gavril.finalproject.model.DataDestination
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class DataDestinationRepoImpl @Inject constructor(private val apiService: ApiService): DataDestinationRepo {
    override suspend fun getDestination(token: String, query: String): List<DataDestination> {

        val response = apiService.getDestination(endpoint = "searchWisata", token, query)

        return response.data?.results ?: emptyList()
        /*Flow<List<DataDestination>> = flow {
        ApiObserver.run({apiService.getDestination(endpoint = "searchWisata", token, query)},
            false,
            object : ApiObserver.ModelResponseListener<DestinationResponse>{
                override suspend fun onSuccess(response: DestinationResponse) {
                    Log.d("API", "Destination Response: ${response.data.destination}")
                    emit(response.data.destination)
                }
                override suspend fun onError(response: DestinationResponse) {
                    emit(emptyList())
                }
            })*/
    }
    override suspend fun getAllDestination(token: String): List<DataDestination> {
        val response = apiService.getAllDestination(endpoint = "listwisata", token)
        return response.data.destination
    }

    override suspend fun getProfile(token: String): ProfileData? {
        val response = apiService.getProfile(endpoint = "profile", token)
        return response.data
    }

    override suspend fun register(
        namaLengkap: String,
        email: String,
        nomorHp: String,
        password: String,
        confirmPassword: String
    ): RegisterResponse {
        return apiService.register(endpoint = "register", namaLengkap, email, nomorHp, password, confirmPassword)
    }
    /*override fun pagingDestination(token: String*//*, page: Int, limit: Int*//*): Flow<List<DataDestination>> {
        return flow {
            val response = apiService.pagingDestination(endpoint = "listwisata", token)
            val data = response.data.destination
            *//*if (data.isEmpty()) {
                emit(emptyList())
                return@flow
            }*//*
            emit(data)
        }
    }*/
}