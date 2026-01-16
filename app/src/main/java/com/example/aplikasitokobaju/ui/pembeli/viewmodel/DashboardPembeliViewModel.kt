package com.example.aplikasitokobaju.ui.pembeli.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.repository.ProdukRepository
import com.example.aplikasitokobaju.utils.UserSession
import kotlinx.coroutines.launch

sealed class HomeDashboardUiState{
    data class Success(
        val produk: List<Produk>
    ): HomeDashboardUiState()
    object Error: HomeDashboardUiState()
    object Loading: HomeDashboardUiState()
}

class HomeDashboardViewModel(
    private val produkRepository: ProdukRepository,
    private val userSession: UserSession
) : ViewModel() {

    var produkUiState: HomeDashboardUiState by mutableStateOf(HomeDashboardUiState.Loading)
        private set

    var username by mutableStateOf("")
        private set

    var userRole by mutableStateOf("")
        private set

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
            produkUiState = HomeDashboardUiState.Loading
            produkUiState = try {
                val response = produkRepository.getProduk()

                // SORT PRODUK TERLARIS
                val sortedProduk = response.data
                    .sortedByDescending { it.terjual }

                HomeDashboardUiState.Success(sortedProduk)
            } catch (e: Exception) {
                e.printStackTrace()
                HomeDashboardUiState.Error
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
