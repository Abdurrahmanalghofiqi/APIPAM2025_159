package com.example.aplikasitokobaju.ui.penjual.user.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasitokobaju.repository.UserRepository
import com.example.aplikasitokobaju.ui.penjual.user.view.DestinasiUpdateUser
import kotlinx.coroutines.launch

class UpdateUserViewModel (
    savedStateHandle: SavedStateHandle,
    private val userRepository: UserRepository
): ViewModel(){
    var updateUserUiState by mutableStateOf(InsertUserUiState())
        private set

    private val _id: Int = checkNotNull(savedStateHandle[DestinasiUpdateUser.ID])

    init {
        viewModelScope.launch {
            updateUserUiState = userRepository.getUserbyID(_id)
                .toUiStateUser()
        }
    }

    fun updateInsertUserState(insertUserUiEvent: InsertUserUiEvent){
        updateUserUiState = InsertUserUiState(insertUserUiEvent = insertUserUiEvent)
    }

    fun validateUserFields(): Boolean {
        val event = updateUserUiState.insertUserUiEvent
        val errorState = FormUserErrorState(
            nama = if (event.nama.isNotEmpty()) null else "Nama User tidak boleh kosong",
            email = if (event.email.isNotEmpty()) null else "Email tidak boleh kosong",
            role = if (event.role.isNotEmpty()) null else "Role tidak boleh kosong"
        )

        updateUserUiState = updateUserUiState.copy(isEntryValid = errorState)
        return errorState.isValid()
    }

    suspend fun updateUser(){
        val currentEvent = updateUserUiState.insertUserUiEvent

        if (validateUserFields()){
            viewModelScope.launch {
                try {
                    userRepository.updateUser(_id, currentEvent.toUser())
                }catch (e: Exception){
                    e.printStackTrace()
                }
            }
        }
    }
}