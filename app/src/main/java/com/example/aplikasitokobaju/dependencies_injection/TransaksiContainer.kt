package com.example.aplikasitokobaju.dependencies_injection

import android.content.Context
import com.example.aplikasitokobaju.repository.NetworkTransaksiRepository
import com.example.aplikasitokobaju.repository.TransaksiRepository
import com.example.aplikasitokobaju.service_api.TransaksiService
import com.example.aplikasitokobaju.utils.AuthInterceptor
import com.example.aplikasitokobaju.utils.UserSession
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit

class TransaksiContainer(context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    private val userSession = UserSession(context)

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(userSession))
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:3000/api/")
        .client(okHttpClient)
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType())
        )
        .build()

    val transaksiRepository: TransaksiRepository by lazy {
        NetworkTransaksiRepository(retrofit.create(TransaksiService::class.java))
    }
}