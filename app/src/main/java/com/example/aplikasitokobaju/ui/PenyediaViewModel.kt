package com.example.aplikasitokobaju.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.aplikasitokobaju.FashionStoreApp
import com.example.aplikasitokobaju.ui.auth.viewmodel.AuthViewModel
import com.example.aplikasitokobaju.ui.pembeli.viewmodel.DetailViewModel
import com.example.aplikasitokobaju.ui.pembeli.viewmodel.HomeDashboardViewModel
import com.example.aplikasitokobaju.ui.pembeli.viewmodel.RiwayatTransaksiViewModel
import com.example.aplikasitokobaju.ui.penjual.produk.viewmodel.DetailProdukViewModel
import com.example.aplikasitokobaju.ui.penjual.produk.viewmodel.HomeProdukViewModel
import com.example.aplikasitokobaju.ui.penjual.produk.viewmodel.InsertProdukViewModel
import com.example.aplikasitokobaju.ui.penjual.produk.viewmodel.UpdateProdukViewModel
import com.example.aplikasitokobaju.ui.penjual.transaksi.viewmodel.DetailTransaksiViewModel
import com.example.aplikasitokobaju.ui.penjual.transaksi.viewmodel.HomeTransaksiViewModel
import com.example.aplikasitokobaju.ui.penjual.user.viewmodel.DetailUserViewModel
import com.example.aplikasitokobaju.ui.penjual.user.viewmodel.HomeUserViewModel
import com.example.aplikasitokobaju.ui.penjual.user.viewmodel.InsertUserViewModel
import com.example.aplikasitokobaju.ui.penjual.user.viewmodel.UpdateUserViewModel

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(
                aplikasiTokoBaju().containerAuth.authRepository,
                aplikasiTokoBaju().containerAuth.userSession
            )
        }

        // User
        initializer {
            HomeUserViewModel(
                aplikasiTokoBaju().containerUser.userRepository
                ,aplikasiTokoBaju().containerAuth.userSession
            )
        }
        initializer {
            InsertUserViewModel(
                aplikasiTokoBaju().containerUser.userRepository
            )
        }
        initializer {
            DetailUserViewModel(
                createSavedStateHandle(),
                aplikasiTokoBaju().containerUser.userRepository
            )
        }
        initializer {
            UpdateUserViewModel(
                createSavedStateHandle(),
                aplikasiTokoBaju().containerUser.userRepository
            )
        }

        // Produk
        initializer {
            HomeProdukViewModel(
                aplikasiTokoBaju().containerProduk.produkRepository,
                aplikasiTokoBaju().containerAuth.userSession
            )
        }
        initializer {
            InsertProdukViewModel(
                aplikasiTokoBaju().containerProduk.produkRepository
            )
        }
        initializer {
            DetailProdukViewModel(
                createSavedStateHandle(),
                aplikasiTokoBaju().containerProduk.produkRepository
            )
        }
        initializer {
            UpdateProdukViewModel(
                createSavedStateHandle(),
                aplikasiTokoBaju().containerProduk.produkRepository
            )
        }

        // Transaksi
        initializer {
            HomeTransaksiViewModel(
                aplikasiTokoBaju().containerTransaksi.transaksiRepository,
                aplikasiTokoBaju().containerAuth.userSession,
                aplikasiTokoBaju().containerUser.userRepository,
                aplikasiTokoBaju().containerProduk.produkRepository
            )
        }
        initializer {
            DetailTransaksiViewModel(
                createSavedStateHandle(),
                aplikasiTokoBaju().containerTransaksi.transaksiRepository,
                aplikasiTokoBaju().containerUser.userRepository,
                aplikasiTokoBaju().containerProduk.produkRepository
            )
        }

        // Pembeli
        initializer {
            HomeDashboardViewModel(
                aplikasiTokoBaju().containerProduk.produkRepository,
                aplikasiTokoBaju().containerAuth.userSession
            )
        }
        initializer {
            DetailViewModel(
                createSavedStateHandle(),
                aplikasiTokoBaju().containerProduk.produkRepository,
                aplikasiTokoBaju().containerTransaksi.transaksiRepository
            )
        }
        initializer {
            RiwayatTransaksiViewModel(
                aplikasiTokoBaju().containerTransaksi.transaksiRepository,
                aplikasiTokoBaju().containerAuth.userSession,
                aplikasiTokoBaju().containerProduk.produkRepository
            )
        }
    }
}

fun CreationExtras.aplikasiTokoBaju(): FashionStoreApp =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as FashionStoreApp)