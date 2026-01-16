package com.example.aplikasitokobaju.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AllProdukResponse(
    val status: Boolean,
    val message: String,
    val data: List<Produk>
)

@Serializable
data class ProdukDetailResponse(
    val status: Boolean,
    val message: String,
    val data: Produk
)

@Serializable
data class Produk (
    @SerialName("id_produk")
    val idProduk: Int,

    @SerialName("nama_produk")
    val namaProduk: String,

    @SerialName("jenis_fashion")
    val jenisFashion: String,

    @SerialName("harga")
    val harga: Int,

    @SerialName("stok")
    val stok: Int,

    @SerialName("terjual")
    val terjual: Int
)