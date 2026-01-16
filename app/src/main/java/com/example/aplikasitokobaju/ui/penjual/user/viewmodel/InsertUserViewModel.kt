package com.example.aplikasitokobaju.ui.penjual.user.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasitokobaju.model.User
import com.example.aplikasitokobaju.repository.UserRepository
import kotlinx.coroutines.launch

class InsertUserViewModel(
    private val userRepository: UserRepository
): ViewModel(){
    var uiEvent: InsertUserUiState by mutableStateOf(InsertUserUiState())
        private set

    var uiState: FormState by mutableStateOf(FormState.Idle)
        private set

    fun updateInsertUserState(insertUserUiEvent: InsertUserUiEvent){
        uiEvent = uiEvent.copy(
            insertUserUiEvent = insertUserUiEvent
        )
    }

    fun validateUserFields(): Boolean {
        val event = uiEvent.insertUserUiEvent
        val errorState = FormUserErrorState(
            nama = if (event.nama.isNotEmpty()) null else "Nama User tidak boleh kosong",
            email = if (event.email.isNotEmpty()) null else "Email tidak boleh kosong",
            password = if (event.password.isNotEmpty()) null else "Password tidak boleh kosong",
            role = if (event.role.isNotEmpty()) null else "Role tidak boleh kosong"
        )

        uiEvent = uiEvent.copy(isEntryValid = errorState)
        return errorState.isValid()
    }

    suspend fun insertUser(){
        val currentEvent = uiEvent.insertUserUiEvent

        if (validateUserFields()) {
            viewModelScope.launch {
                uiState = FormState.Loading
                try {
                    userRepository.insertUser(currentEvent.toUser())
                    uiState = FormState.Success("Data Berhasil Disimpan")
                } catch (e: Exception) {
                    uiState = FormState.Error("Data Gagal Disimpan")
                }
            }
        } else {
            uiState = FormState.Error("Data Tidak Valid")
        }
    }
}

sealed class FormState {
    object Idle : FormState()
    object Loading : FormState()
    data class Success(val message: String) : FormState()
    data class Error(val message: String) : FormState()
}

data class InsertUserUiEvent(
    val idUser: Int = 0,
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val role: String = ""
)

data class InsertUserUiState(
    val insertUserUiEvent: InsertUserUiEvent = InsertUserUiEvent(),
    val isEntryValid: FormUserErrorState = FormUserErrorState()
)

fun InsertUserUiEvent.toUser(): User = User(
    idUser = idUser,
    nama = nama,
    email = email,
    password = password,
    role = role
)

fun User.toInsertUserUiEvent(): InsertUserUiEvent = InsertUserUiEvent(
    idUser = idUser,
    nama = nama,
    email = email,
    password = password ?: "",
    role = role
)

fun User.toUiStateUser(): InsertUserUiState = InsertUserUiState(
    insertUserUiEvent = toInsertUserUiEvent()
)

data class FormUserErrorState(
    val nama: String? = null,
    val email: String? = null,
    val password: String? = null,
    val role: String? = null
){
    fun isValid() : Boolean {
        return nama == null
                && email == null
                && password == null
                && role == null
    }
}