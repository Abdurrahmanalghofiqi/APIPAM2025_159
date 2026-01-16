package com.example.aplikasitokobaju.repository

import com.example.aplikasitokobaju.model.AllTransaksiResponse
import com.example.aplikasitokobaju.model.CheckoutRequest
import com.example.aplikasitokobaju.model.CheckoutResponse
import com.example.aplikasitokobaju.model.Transaksi
import com.example.aplikasitokobaju.service_api.TransaksiService

interface TransaksiRepository {
    suspend fun checkoutProduk(idProduk: Int): CheckoutResponse

    suspend fun getTransaksi(): AllTransaksiResponse

    suspend fun updateTransaksi(idTransaksi: Int, status: String)

    suspend fun getTransaksibyID(idTransaksi: Int): Transaksi

    suspend fun getAllTransaksi(): List<Transaksi>

    suspend fun getAllRiwayat(): List<Transaksi>
}

class NetworkTransaksiRepository(
    private val transaksiService: TransaksiService
): TransaksiRepository {
    override suspend fun checkoutProduk(idProduk: Int): CheckoutResponse {
        return transaksiService.checkoutProduk(
            CheckoutRequest(id_produk = idProduk)
        )
    }

    override suspend fun updateTransaksi(idTransaksi: Int, status: String) {
        transaksiService.updateTransaksi(
            idTransaksi,
            mapOf("status" to status)
        )
    }

    override suspend fun getTransaksibyID(idTransaksi: Int): Transaksi {
        return transaksiService.getTransaksibyID(idTransaksi).data
    }

    override suspend fun getTransaksi(): AllTransaksiResponse =
        transaksiService.getAllTransaksi()

    override suspend fun getAllTransaksi(): List<Transaksi> {
        return transaksiService.getAllTransaksi().data
    }

    override suspend fun getAllRiwayat(): List<Transaksi> {
        return transaksiService.getAllRiwayat().data
    }
} 