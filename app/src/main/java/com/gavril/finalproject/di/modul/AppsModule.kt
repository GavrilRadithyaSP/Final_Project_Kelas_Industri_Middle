package com.gavril.finalproject.di.modul

import android.content.Context
import com.crocodic.core.data.CoreSession
import com.crocodic.core.helper.NetworkHelper
import com.gavril.finalproject.api.ApiService
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
class AppsModule {
    @Singleton
    @Provides
    fun provideCoreSession(@ApplicationContext context: Context) = CoreSession(context)
    @Singleton
    @Provides
    fun provideGson() = Gson()
    @Singleton
    @Provides
    fun provideApiService(): ApiService{
        return NetworkHelper.provideApiService(
            baseUrl = "https://script.google.com/macros/s/AKfycbx9gfJuausUXfsI2YEAA3L6Djx71Mbxsx0pE6R-itHBqcLz-iUyyayFVgn6mfusPNMT/",
            okHttpClient = NetworkHelper.provideOkHttpClient(),
            converterFactory = listOf(GsonConverterFactory.create())
        )
    }
    fun providesOkHttp(session: CoreSession): OkHttpClient{
        return NetworkHelper.provideOkHttpClient().newBuilder().apply {
            addInterceptor {
                val original = it.request()
                val requestBuilder = original.newBuilder()
                    .header("Content-Type","application/json")
                    .method(original.method,original.body)
                val token = session.getString(CoreSession.PREF_UID)
                if (token.isNotEmpty()){
                    requestBuilder.header("Authorization","Bearer $token")
                }
                val request = requestBuilder.build()
                it.proceed(request)
            }
        }.build()
    }
}