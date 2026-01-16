package com.example.aplikasitokobaju.service_api

import com.example.aplikasitokobaju.model.AllTransaksiResponse
import com.example.aplikasitokobaju.model.CheckoutRequest
import com.example.aplikasitokobaju.model.CheckoutResponse
import com.example.aplikasitokobaju.model.Transaksi
import com.example.aplikasitokobaju.model.TransaksiDetailResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface TransaksiService {
    @GET("transaksi")
    suspend fun getAllTransaksi(): AllTransaksiResponse

    @GET("transaksi/riwayat")
    suspend fun getAllRiwayat(): AllTransaksiResponse

    @GET("transaksi/{id}")
    suspend fun getTransaksibyID(
        @Path("id") idTransaksi: Int
    ): TransaksiDetailResponse

    @POST("transaksi/tambah")
    suspend fun checkoutProduk(@Body body: CheckoutRequest): CheckoutResponse

    @PUT("transaksi/{id}/status")
    suspend fun updateTransaksi(
        @Path("id") idTransaksi: Int,
        @Body body: Map<String, String>
    )
}