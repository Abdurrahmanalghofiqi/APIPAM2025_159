package com.example.aplikasitokobaju.ui.pembeli.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.network.HttpException
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.repository.ProdukRepository
import com.example.aplikasitokobaju.repository.TransaksiRepository
import com.example.aplikasitokobaju.ui.pembeli.view.DestinasiDetail
import kotlinx.coroutines.launch
import okio.IOException

sealed class DetailUiState {
    data class Success(val produk: Produk) : DetailUiState()
    object Error : DetailUiState()
    object Loading : DetailUiState()
}

class DetailViewModel (
    savedStateHandle: SavedStateHandle,
    private val produkRepository: ProdukRepository,
    private val transaksiRepository: TransaksiRepository
) : ViewModel(){
    var produkDetailState: DetailUiState by mutableStateOf(DetailUiState.Loading)
        private set

    var checkoutMessage by mutableStateOf("")
        private set

    var isCheckoutSuccess by mutableStateOf(false)
        private set

    private val _id: Int = checkNotNull(savedStateHandle[DestinasiDetail.ID])

    init {
        getProdukbyID()
    }

    fun getProdukbyID() {
        viewModelScope.launch {
            produkDetailState = DetailUiState.Loading
            produkDetailState = try {
                val user = produkRepository.getProdukbyID(_id)
                DetailUiState.Success(user)
            } catch (e: IOException) {
                DetailUiState.Error
            } catch (e: HttpException) {
                DetailUiState.Error
            }
        }
    }

    fun checkoutProduk() {
        viewModelScope.launch {
            try {
                val response = transaksiRepository.checkoutProduk(_id)
                checkoutMessage = response.message
                isCheckoutSuccess = true
            } catch (e: Exception) {
                checkoutMessage = "Checkout gagal"
                isCheckoutSuccess = false
            }
        }
    }
}