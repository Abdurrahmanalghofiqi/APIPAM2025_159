package com.example.aplikasitokobaju.ui.penjual.user.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.network.HttpException
import com.example.aplikasitokobaju.model.User
import com.example.aplikasitokobaju.repository.UserRepository
import com.example.aplikasitokobaju.ui.penjual.user.view.DestinasiDetailUser
import kotlinx.coroutines.launch
import okio.IOException

sealed class DetailUserUiState {
    data class Success(val user: User) : DetailUserUiState()
    object Error : DetailUserUiState()
    object Loading : DetailUserUiState()
}

class DetailUserViewModel (
    savedStateHandle: SavedStateHandle,
    private val userRepository: UserRepository
) : ViewModel(){
    var userDetailState: DetailUserUiState by mutableStateOf(DetailUserUiState.Loading)
        private set

    private val _id: Int = checkNotNull(savedStateHandle[DestinasiDetailUser.ID])

    init {
        getUserbyID()
    }

    fun getUserbyID() {
        viewModelScope.launch {
            userDetailState = DetailUserUiState.Loading
            userDetailState = try {
                val user = userRepository.getUserbyID(_id)
                DetailUserUiState.Success(user)
            } catch (e: IOException) {
                DetailUserUiState.Error
            } catch (e: HttpException) {
                DetailUserUiState.Error
            }
        }
    }
}