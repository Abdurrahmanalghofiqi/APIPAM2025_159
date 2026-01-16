package com.example.aplikasitokobaju.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AllTransaksiResponse(
    val status: Boolean,
    val message: String,
    val data: List<Transaksi>
)

@Serializable
data class TransaksiDetailResponse(
    val status: Boolean,
    val message: String,
    val data: Transaksi
)

@Serializable
data class Transaksi (
    @SerialName("id_transaksi")
    val idTransaksi: Int,

    @SerialName("id_user")
    val idUser: Int,

    @SerialName("id_produk")
    val idProduk: Int,

    @SerialName("tanggal")
    val tanggal: String,

    @SerialName("status")
    val status: String
)

@Serializable
data class CheckoutRequest(
    val id_produk: Int
)

@Serializable
data class CheckoutResponse(
    val message: String,
    val id_transaksi: Int
)