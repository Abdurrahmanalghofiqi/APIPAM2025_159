package com.example.aplikasitokobaju.ui.penjual.transaksi.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.network.HttpException
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.model.Transaksi
import com.example.aplikasitokobaju.model.User
import com.example.aplikasitokobaju.repository.ProdukRepository
import com.example.aplikasitokobaju.repository.TransaksiRepository
import com.example.aplikasitokobaju.repository.UserRepository
import com.example.aplikasitokobaju.ui.penjual.transaksi.view.DestinasiDetailTransaksi
import kotlinx.coroutines.launch
import okio.IOException
import kotlin.collections.forEach

sealed class DetailTransaksiUiState {
    data class Success(val transaksi: Transaksi) : DetailTransaksiUiState()
    object Error : DetailTransaksiUiState()
    object Loading : DetailTransaksiUiState()
}

class DetailTransaksiViewModel (
    savedStateHandle: SavedStateHandle,
    private val transaksiRepository: TransaksiRepository,
    private val userRepository: UserRepository,
    private val produkRepository: ProdukRepository
) : ViewModel(){
    var transaksiDetailState: DetailTransaksiUiState by mutableStateOf(DetailTransaksiUiState.Loading)
        private set

    private val _id: Int = checkNotNull(savedStateHandle[DestinasiDetailTransaksi.ID])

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

    init {
        getTransaksibyID()
        viewModelScope.launch {
            loadUser()
            loadProduk()
        }
    }

    fun getTransaksibyID() {
        viewModelScope.launch {
            transaksiDetailState = DetailTransaksiUiState.Loading
            transaksiDetailState = try {
                val transaksi = transaksiRepository.getTransaksibyID(_id)
                DetailTransaksiUiState.Success(transaksi)
            } catch (e: IOException) {
                DetailTransaksiUiState.Error
            } catch (e: HttpException) {
                DetailTransaksiUiState.Error
            }
        }
    }
}