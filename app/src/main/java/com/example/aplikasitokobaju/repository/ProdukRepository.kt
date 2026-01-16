package com.example.aplikasitokobaju.repository

import com.example.aplikasitokobaju.model.AllProdukResponse
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.service_api.ProdukService
import java.io.IOException

interface ProdukRepository {
    suspend fun insertProduk(produk: Produk)

    suspend fun getProduk(): AllProdukResponse

    suspend fun updateProduk(idProduk: Int, produk: Produk)

    suspend fun deleteProduk(idProduk: Int)

    suspend fun getProdukbyID(idProduk: Int): Produk

    suspend fun getAllProduk(): List<Produk>
}

class NetworkProdukRepository(
    private val produkService: ProdukService
): ProdukRepository {
    override suspend fun insertProduk(produk: Produk) {
        produkService.insertProduk(produk)
    }

    override suspend fun updateProduk(idProduk: Int, produk: Produk) {
        produkService.updateProduk(idProduk, produk)
    }

    override suspend fun deleteProduk(idProduk: Int) {
        try {
            val response = produkService.deleteProduk(idProduk)
            if (!response.isSuccessful) {
                throw IOException(
                    "Failed to delete Produk. HTTP Status code: " +
                            "${response.code()}"
                )
            } else {
                response.message()
                println(response.message())
            }
        } catch (e: Exception){
            throw  e
        }
    }

    override suspend fun getProdukbyID(idProduk: Int): Produk {
        return produkService.getProdukbyID(idProduk).data
    }

    override suspend fun getProduk(): AllProdukResponse =
        produkService.getAllProduk()

    override suspend fun getAllProduk(): List<Produk> {
        return produkService.getAllProduk().data
    }
} 