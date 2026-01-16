package com.example.aplikasitokobaju.ui.penjual.produk.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasitokobaju.model.Produk
import com.example.aplikasitokobaju.repository.ProdukRepository
import kotlinx.coroutines.launch

class InsertProdukViewModel(
    private val produkRepository: ProdukRepository
) : ViewModel() {

    var uiEvent: InsertProdukUiState by mutableStateOf(InsertProdukUiState())
        private set

    var uiState: FormProdukState by mutableStateOf(FormProdukState.Idle)
        private set

    fun updateInsertProdukState(event: InsertProdukUiEvent) {
        uiEvent = uiEvent.copy(insertProdukUiEvent = event)
    }

    fun validateProdukFields(): Boolean {
        val event = uiEvent.insertProdukUiEvent

        val errorState = FormProdukErrorState(
            namaProduk = if (event.namaProduk.isNotEmpty()) null else "Nama produk wajib diisi",
            jenisFashion = if (event.jenisFashion.isNotEmpty()) null else "Jenis fashion wajib diisi",
            harga = if (event.harga > 0) null else "Harga wajib diisi",
            stok = if (event.stok > 0) null else "Stok wajib diisi",
            terjual = if (event.terjual > 0) null else "Terjual wajib diisi minimal 1",
        )

        uiEvent = uiEvent.copy(isEntryValid = errorState)
        return errorState.isValid()
    }

    suspend fun insertProduk(){
        val currentEvent = uiEvent.insertProdukUiEvent

        if (validateProdukFields()) {
            viewModelScope.launch {
                uiState = FormProdukState.Loading
                try {
                    produkRepository.insertProduk(currentEvent.toProduk())
                    uiState = FormProdukState.Success("Data Berhasil Disimpan")
                } catch (e: Exception) {
                    uiState = FormProdukState.Error("Data Gagal Disimpan")
                }
            }
        } else {
            uiState = FormProdukState.Error("Data Tidak Valid")
        }
    }
}

sealed class FormProdukState {
    object Idle : FormProdukState()
    object Loading : FormProdukState()
    data class Success(val message: String) : FormProdukState()
    data class Error(val message: String) : FormProdukState()
}

data class InsertProdukUiEvent(
    val idProduk: Int = 0,
    val namaProduk: String = "",
    val jenisFashion: String = "",
    val harga: Int = 0,
    val stok: Int = 0,
    val terjual: Int = 0,
)

data class InsertProdukUiState(
    val insertProdukUiEvent: InsertProdukUiEvent = InsertProdukUiEvent(),
    val isEntryValid: FormProdukErrorState = FormProdukErrorState()
)

fun InsertProdukUiEvent.toProduk(): Produk = Produk(
    idProduk = idProduk,
    namaProduk = namaProduk,
    jenisFashion = jenisFashion,
    harga = harga,
    stok = stok,
    terjual = terjual
)

fun Produk.toInsertProdukUiEvent(): InsertProdukUiEvent = InsertProdukUiEvent(
    idProduk = idProduk,
    namaProduk = namaProduk,
    jenisFashion = jenisFashion,
    harga = harga,
    stok = stok,
    terjual = terjual
)

fun Produk.toUiStateProduk(): InsertProdukUiState = InsertProdukUiState(
    insertProdukUiEvent = toInsertProdukUiEvent()
)

data class FormProdukErrorState(
    val namaProduk: String? = null,
    val jenisFashion: String? = null,
    val harga: String? = null,
    val stok: String? = null,
    val terjual: String? = null,
) {
    fun isValid(): Boolean =
        namaProduk == null &&
                jenisFashion == null &&
                harga == null &&
                stok == null &&
                terjual == null
}
