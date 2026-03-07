package com.gavril.finalproject.repo

import com.gavril.finalproject.api.response.ProfileData
import com.gavril.finalproject.api.response.ProfileResponse
import com.gavril.finalproject.api.response.RegisterResponse
import com.gavril.finalproject.model.DataDestination
import kotlinx.coroutines.flow.Flow

interface DataDestinationRepo {
    suspend fun register(namaLengkap: String, email:String, nomorHp: String, password: String, confirmPassword: String): RegisterResponse
    suspend fun getDestination(token: String, query: String): List<DataDestination>
    suspend fun getAllDestination(token: String): List<DataDestination>
    suspend fun getProfile(token: String): ProfileData?
}