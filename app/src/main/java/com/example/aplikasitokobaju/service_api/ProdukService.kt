package com.example.aplikasitokobaju.service_api

import com.example.aplikasitokobaju.model.AllProdukResponse
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.model.ProdukDetailResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProdukService {
    @GET("produk")
    suspend fun getAllProduk(): AllProdukResponse

    @GET("produk/{id}")
    suspend fun getProdukbyID(
        @Path("id") idProduk: Int
    ): ProdukDetailResponse

    @POST("produk/tambah")
    suspend fun insertProduk(@Body produk: Produk)

    @PUT("produk/{id}")
    suspend fun updateProduk(
        @Path("id") idUser: Int,
        @Body produk: Produk
    )

    @DELETE("produk/{id}")
    suspend fun deleteProduk(
        @Path("id") idProduk: Int
    ): Response<Void>
}