package com.example.aplikasitokobaju.repository

import com.example.aplikasitokobaju.model.*
import com.example.aplikasitokobaju.service_api.AuthService

interface AuthRepository {
    suspend fun login(email: String, password: String): LoginResponse
    suspend fun register(nama: String, email: String, password: String): AuthResponse
}

class NetworkAuthRepository(
    private val authService: AuthService
) : AuthRepository {

    override suspend fun login(
        email: String,
        password: String
    ): LoginResponse {
        return authService.login(
            LoginRequest(email, password)
        )
    }

    override suspend fun register(
        nama: String,
        email: String,
        password: String
    ): AuthResponse {
        return authService.register(
            RegisterRequest(nama, email, password)
        )
    }
}