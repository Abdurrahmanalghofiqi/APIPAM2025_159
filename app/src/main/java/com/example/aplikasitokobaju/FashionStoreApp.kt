package com.example.aplikasitokobaju

import android.app.Application
import com.example.aplikasitokobaju.dependencies_injection.AuthContainer
import com.example.aplikasitokobaju.dependencies_injection.ProdukContainer
import com.example.aplikasitokobaju.dependencies_injection.TransaksiContainer
import com.example.aplikasitokobaju.dependencies_injection.UserContainer

class FashionStoreApp : Application() {

    lateinit var containerAuth: AuthContainer
    lateinit var containerUser: UserContainer
    lateinit var containerProduk: ProdukContainer
    lateinit var containerTransaksi: TransaksiContainer

    override fun onCreate() {
        super.onCreate()
        containerAuth = AuthContainer(this)
        containerUser = UserContainer(this)
        containerProduk = ProdukContainer(this)
        containerTransaksi = TransaksiContainer(this)
    }
}
