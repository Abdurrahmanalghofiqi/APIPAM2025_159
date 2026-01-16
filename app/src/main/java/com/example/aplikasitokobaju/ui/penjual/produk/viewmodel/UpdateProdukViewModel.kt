package com.example.aplikasitokobaju.ui.penjual.produk.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasitokobaju.repository.ProdukRepository
import com.example.aplikasitokobaju.ui.penjual.produk.view.DestinasiUpdateProduk
import kotlinx.coroutines.launch

class UpdateProdukViewModel (
    savedStateHandle: SavedStateHandle,
    private val produkRepository: ProdukRepository
): ViewModel(){
    var updateProdukUiState by mutableStateOf(InsertProdukUiState())
        private set

    private val _id: Int = checkNotNull(savedStateHandle[DestinasiUpdateProduk.ID])

    init {
        viewModelScope.launch {
            updateProdukUiState = produkRepository.getProdukbyID(_id)
                .toUiStateProduk()
        }
    }

    fun updateInsertProdukState(insertProdukUiEvent: InsertProdukUiEvent){
        updateProdukUiState = InsertProdukUiState(insertProdukUiEvent = insertProdukUiEvent)
    }

    fun validateProdukFields(): Boolean {
        val event = updateProdukUiState.insertProdukUiEvent
        val errorState = FormProdukErrorState(
            namaProduk = if (event.namaProduk.isNotEmpty()) null else "Nama produk wajib diisi",
            jenisFashion = if (event.jenisFashion.isNotEmpty()) null else "Jenis fashion wajib diisi",
            harga = if (event.harga > 0) null else "Harga wajib diisi",
            stok = if (event.stok > 0) null else "Stok wajib diisi",
            terjual = if (event.terjual > 0) null else "Terjual wajib diisi minimal 1",
        )

        updateProdukUiState = updateProdukUiState.copy(isEntryValid = errorState)
        return errorState.isValid()
    }

    suspend fun updateProduk(){
        val currentEvent = updateProdukUiState.insertProdukUiEvent

        if (validateProdukFields()){
            viewModelScope.launch {
                try {
                    produkRepository.updateProduk(_id, currentEvent.toProduk())
                }catch (e: Exception){
                    e.printStackTrace()
                }
            }
        }
    }
}