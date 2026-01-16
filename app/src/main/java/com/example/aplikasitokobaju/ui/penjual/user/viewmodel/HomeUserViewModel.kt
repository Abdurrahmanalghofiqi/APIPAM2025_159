package com.example.aplikasitokobaju.ui.penjual.user.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.network.HttpException
import com.example.aplikasitokobaju.model.User
import com.example.aplikasitokobaju.repository.UserRepository
import com.example.aplikasitokobaju.utils.UserSession
import kotlinx.coroutines.launch
import java.io.IOException

sealed class HomeuiState{
    data class Success(
        val user: List<User>
    ): HomeuiState()
    object Error: HomeuiState()
    object Loading: HomeuiState()
}

class HomeUserViewModel(
    private val userRepository: UserRepository,
    private val userSession: UserSession
): ViewModel(){
    var userUiState: HomeuiState by mutableStateOf(HomeuiState.Loading)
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
        getUser()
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

    fun getUser() {
        viewModelScope.launch {
            userUiState = HomeuiState.Loading
            userUiState = try {
                val response = userRepository.getUser()
                HomeuiState.Success(response.data)
            } catch (e: Exception) {
                e.printStackTrace()
                HomeuiState.Error
            }
        }
    }

    fun deleteUser(idUser: Int){
        // HANYA PENJUAL BOLEH HAPUS
        if (!isPenjual) return

        viewModelScope.launch {
            try {
                userRepository.deleteUser(idUser)
                getUser()
            } catch (e: IOException){
                HomeuiState.Error
            } catch (e: HttpException){
                HomeuiState.Error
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