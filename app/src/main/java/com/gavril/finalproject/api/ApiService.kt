package com.gavril.finalproject.api

import com.gavril.finalproject.api.request.LoginData
import com.gavril.finalproject.api.request.LoginRequest
import com.gavril.finalproject.api.response.AuthResponse
import com.gavril.finalproject.api.response.DestinationResponse
import com.gavril.finalproject.api.response.ProfileResponse
import com.gavril.finalproject.api.response.RegisterResponse
import com.gavril.finalproject.api.response.SearchData
import com.gavril.finalproject.api.response.SearchResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @FormUrlEncoded
    @POST("exec")
    suspend fun register(
        @Query("endpoint") endpoint: String = "register",
        @Field("nama_lengkap") namaLengkap: String,
        @Field("email") email: String,
        @Field("nomor_hp") nomorHp: String,
        @Field("password") password: String,
        @Field("confirm_password") confirmPassword: String,
    ): RegisterResponse

    @POST("exec")
    suspend fun login(
        @Query("endpoint") endpoint: String = "login",
        @Body request: LoginRequest
    ): AuthResponse
    @POST("exec")
    suspend fun getDestination(
        @Query("endpoint") endpoint: String = "searchWisata",
        @Query("token") token: String,
        @Query("query") query: String
    ): SearchResponse
    @POST("exec")
    suspend fun getAllDestination(
        @Query("endpoint") endpoint: String = "listwisata",
        @Query("token") token: String,
//        @Query("page") page: Int,
//        @Query("limit") limit: Int,
    ): DestinationResponse
    @POST("exec")
    suspend fun getProfile(
        @Query("endpoint") endpoint: String = "profile",
        @Query("token") token: String
    ): ProfileResponse
}