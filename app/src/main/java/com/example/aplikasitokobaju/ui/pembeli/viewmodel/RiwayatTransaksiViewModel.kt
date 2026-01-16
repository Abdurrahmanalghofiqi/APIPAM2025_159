package com.example.aplikasitokobaju.ui.pembeli.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.model.Transaksi
import com.example.aplikasitokobaju.repository.ProdukRepository
import com.example.aplikasitokobaju.repository.TransaksiRepository
import com.example.aplikasitokobaju.utils.UserSession
import kotlinx.coroutines.launch

sealed class RiwayatTransaksiUiState{
    data class Success(
        val transaksi: List<Transaksi>
    ): RiwayatTransaksiUiState()
    object Error: RiwayatTransaksiUiState()
    object Loading: RiwayatTransaksiUiState()
}

class RiwayatTransaksiViewModel(
    private val transaksiRepository: TransaksiRepository,
    private val userSession: UserSession,
    private val produkRepository: ProdukRepository
) : ViewModel() {

    var transaksiUiState: RiwayatTransaksiUiState by mutableStateOf(RiwayatTransaksiUiState.Loading)
        private set

    var produkList by mutableStateOf<List<Produk>>(listOf())
        private set

    private suspend fun loadProduk(){
        produkList = produkRepository.getAllProduk()
        produkList.forEach { produk ->
            println("Produk: ${produk.idProduk}")
        }
    }

    var username by mutableStateOf("")
        private set

    var userRole by mutableStateOf("")
        private set

    init {
        observeUsername()
        observeRole()
        getTransaksi()
        viewModelScope.launch {
            loadProduk()
        }
    }

    private fun observeUsername() {
        viewModelScope.launch {
            userSession.getNama().collect { nama ->
                username = nama ?: ""
            }
        }
    }

    private fun observeRole() {
        viewModelScope.launch {
            userSession.getRole().collect { role ->
                userRole = role ?: ""
            }
        }
    }

    fun getTransaksi() {
        viewModelScope.launch {
            transaksiUiState = RiwayatTransaksiUiState.Loading
            transaksiUiState = try {
                val response = transaksiRepository.getAllRiwayat()

                // SORT Transaksi Terbaru
                val sortedTransaksi = response
                    .sortedByDescending { it.tanggal }

                RiwayatTransaksiUiState.Success(sortedTransaksi)
            } catch (e: Exception) {
                e.printStackTrace()
                RiwayatTransaksiUiState.Error
            }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        viewModelScope.launch {
            userSession.clear()
            onSuccess()
        }
    }
}