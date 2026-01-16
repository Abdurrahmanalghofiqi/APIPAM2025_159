package com.example.aplikasitokobaju.ui.penjual.produk.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.network.HttpException
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.repository.ProdukRepository
import com.example.aplikasitokobaju.utils.UserSession
import kotlinx.coroutines.launch
import java.io.IOException

sealed class HomeProdukUiState{
    data class Success(
        val produk: List<Produk>
    ): HomeProdukUiState()
    object Error: HomeProdukUiState()
    object Loading: HomeProdukUiState()
}

class HomeProdukViewModel(
    private val produkRepository: ProdukRepository,
    private val userSession: UserSession
) : ViewModel() {

    var produkUiState: HomeProdukUiState by mutableStateOf(HomeProdukUiState.Loading)
        private set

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
        getProduk()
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

    fun getProduk() {
        viewModelScope.launch {
            produkUiState = HomeProdukUiState.Loading
            produkUiState = try {
                val response = produkRepository.getProduk()

                // SORT PRODUK TERLARIS
                val sortedProduk = response.data
                    .sortedByDescending { it.terjual }

                HomeProdukUiState.Success(sortedProduk)
            } catch (e: Exception) {
                e.printStackTrace()
                HomeProdukUiState.Error
            }
        }
    }

    fun deleteProduk(idProduk: Int) {
        // HANYA PENJUAL BOLEH HAPUS
        if (!isPenjual) return

        viewModelScope.launch {
            try {
                produkRepository.deleteProduk(idProduk)
                getProduk() // refresh
            } catch (e: IOException) {
                produkUiState = HomeProdukUiState.Error
            } catch (e: HttpException) {
                produkUiState = HomeProdukUiState.Error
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
