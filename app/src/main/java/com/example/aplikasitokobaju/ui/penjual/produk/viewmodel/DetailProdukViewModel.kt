package com.example.aplikasitokobaju.ui.penjual.produk.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.network.HttpException
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.repository.ProdukRepository
import com.example.aplikasitokobaju.ui.penjual.produk.view.DestinasiDetailProduk
import kotlinx.coroutines.launch
import okio.IOException

sealed class DetailProdukUiState {
    data class Success(val produk: Produk) : DetailProdukUiState()
    object Error : DetailProdukUiState()
    object Loading : DetailProdukUiState()
}

class DetailProdukViewModel (
    savedStateHandle: SavedStateHandle,
    private val produkRepository: ProdukRepository
) : ViewModel(){
    var produkDetailState: DetailProdukUiState by mutableStateOf(DetailProdukUiState.Loading)
        private set

    private val _id: Int = checkNotNull(savedStateHandle[DestinasiDetailProduk.ID])

    init {
        getProdukbyID()
    }

    fun getProdukbyID() {
        viewModelScope.launch {
            produkDetailState = DetailProdukUiState.Loading
            produkDetailState = try {
                val user = produkRepository.getProdukbyID(_id)
                DetailProdukUiState.Success(user)
            } catch (e: IOException) {
                DetailProdukUiState.Error
            } catch (e: HttpException) {
                DetailProdukUiState.Error
            }
        }
    }
}