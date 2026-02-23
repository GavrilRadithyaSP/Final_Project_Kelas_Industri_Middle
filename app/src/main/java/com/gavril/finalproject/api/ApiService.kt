package com.gavril.finalproject.api

import com.gavril.finalproject.api.request.LoginData
import com.gavril.finalproject.api.request.LoginRequest
import com.gavril.finalproject.api.response.AuthResponse
import com.gavril.finalproject.api.response.DestinationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @POST("exec")
    suspend fun login(
        @Query("endpoint") endpoint: String = "login",
        @Body request: LoginRequest
    ): AuthResponse
    @GET("?endpoint=searchWisata")
    suspend fun getDestination(
        @Query("keyword") keyword: String
    ): DestinationResponse
    @GET("?endpoint=listwisata")
    suspend fun pagingDestination(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): DestinationResponse
}