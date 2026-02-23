package com.gavril.finalproject.di.modul

import android.content.Context
import com.crocodic.core.data.CoreSession
import com.google.gson.Gson
import com.gavril.finalproject.api.ApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppsModule {

    @Provides
    @Singleton
    fun provideSession(@ApplicationContext context: Context) =
        CoreSession(context)

    @Provides
    @Singleton
    fun provideGson() = Gson()

    @Provides
    @Singleton
    fun provideOkHttp(session: CoreSession): OkHttpClient {

        val logging = HttpLoggingInterceptor()
        logging.level = HttpLoggingInterceptor.Level.BODY

        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val original = chain.request()
                val builder = original.newBuilder()

                val token = session.getString(CoreSession.PREF_UID)
                if (token.isNotEmpty()) {
                    builder.header("Authorization", "Bearer $token")
                }

                chain.proceed(builder.build())
            }
            .addInterceptor(logging)
            .build()
    }
    @Provides
    @Singleton
    fun provideApiService(
        okHttpClient: OkHttpClient,
        gson: Gson
    ): ApiService {

        return Retrofit.Builder()
            .baseUrl("https://script.google.com/macros/s/AKfycbx9gfJuausUXfsI2YEAA3L6Djx71Mbxsx0pE6R-itHBqcLz-iUyyayFVgn6mfusPNMT/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}