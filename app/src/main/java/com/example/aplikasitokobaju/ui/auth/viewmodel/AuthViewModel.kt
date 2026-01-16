package com.example.aplikasitokobaju.ui.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplikasitokobaju.repository.AuthRepository
import com.example.aplikasitokobaju.utils.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

sealed class AuthNavigation {
    object Idle : AuthNavigation()
    object ToHomeUser : AuthNavigation()          // PENJUAL
    object ToDashboardPembeli : AuthNavigation() // PEMBELI
}

class AuthViewModel(
    private val repository: AuthRepository,
    private val userSession: UserSession
) : ViewModel() {

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state

    private val _navigation = MutableStateFlow<AuthNavigation>(AuthNavigation.Idle)
    val navigation: StateFlow<AuthNavigation> = _navigation

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                val response = repository.login(email, password)

                println("LOGIN TOKEN: ${response.token}")
                println("LOGIN ROLE: ${response.role}")

                userSession.saveSession(
                    token = response.token,
                    role = response.role,
                    nama = response.nama
                )

                _state.value = AuthState.Success

                _navigation.value = when (response.role) {
                    "PENJUAL" -> AuthNavigation.ToHomeUser
                    "PEMBELI" -> AuthNavigation.ToDashboardPembeli
                    else -> AuthNavigation.Idle
                }

            } catch (e: Exception) {
                _state.value = AuthState.Error(
                    e.message ?: "Login gagal"
                )
            }
        }
    }

    fun register(nama: String, email: String, password: String) {
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                repository.register(nama, email, password)
                _state.value = AuthState.Success
            } catch (e: Exception) {
                _state.value = AuthState.Error(
                    e.message ?: "Registrasi gagal"
                )
            }
        }
    }

    fun resetState() {
        _state.value = AuthState.Idle
    }

    fun resetNavigation() {
        _navigation.value = AuthNavigation.Idle
    }
}
