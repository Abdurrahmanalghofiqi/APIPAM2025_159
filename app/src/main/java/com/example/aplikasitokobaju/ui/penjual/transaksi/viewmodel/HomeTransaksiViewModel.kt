package com.example.aplikasitokobaju.ui.penjual.transaksi.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.model.Transaksi
import com.example.aplikasitokobaju.model.User
import com.example.aplikasitokobaju.repository.ProdukRepository
import com.example.aplikasitokobaju.repository.TransaksiRepository
import com.example.aplikasitokobaju.repository.UserRepository
import com.example.aplikasitokobaju.utils.UserSession
import kotlinx.coroutines.launch

sealed class HomeTransaksiUiState{
    data class Success(
        val transaksi: List<Transaksi>
    ): HomeTransaksiUiState()
    object Error: HomeTransaksiUiState()
    object Loading: HomeTransaksiUiState()
}

class HomeTransaksiViewModel(
    private val transaksiRepository: TransaksiRepository,
    private val userSession: UserSession,
    private val userRepository: UserRepository,
    private val produkRepository: ProdukRepository
) : ViewModel() {

    var transaksiUiState: HomeTransaksiUiState by mutableStateOf(HomeTransaksiUiState.Loading)
        private set

    var userList by mutableStateOf<List<User>>(listOf())
        private set

    var produkList by mutableStateOf<List<Produk>>(listOf())
        private set

    private suspend fun loadUser(){
        userList = userRepository.getAllUser()
        userList.forEach { user ->
            println("User: ${user.idUser}")
        }
    }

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

    // ===== HELPER ROLE =====
    val isPenjual: Boolean
        get() = userRole == "PENJUAL"


    init {
        observeUsername()
        observeRole()
        getTransaksi()
        viewModelScope.launch {
            loadUser()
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
            transaksiUiState = HomeTransaksiUiState.Loading
            transaksiUiState = try {
                val response = transaksiRepository.getTransaksi()

                // SORT Transaksi Terbaru
                val sortedTransaksi = response.data
                    .sortedByDescending { it.tanggal }

                HomeTransaksiUiState.Success(sortedTransaksi)
            } catch (e: Exception) {
                e.printStackTrace()
                HomeTransaksiUiState.Error
            }
        }
    }

    fun updateStatusTransaksi(
        idTransaksi: Int,
        status: String
    ) {
        viewModelScope.launch {
            try {
                transaksiRepository.updateTransaksi(idTransaksi, status)
                getTransaksi()
            } catch (e: Exception) {
                e.printStackTrace()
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