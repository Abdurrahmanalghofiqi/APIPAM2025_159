package com.example.aplikasitokobaju.service_api

import com.example.aplikasitokobaju.model.*
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("login")
    suspend fun login(
        @Body request: LoginRequest
    ): LoginResponse

    @POST("register")
    suspend fun register(
        @Body request: RegisterRequest
    ): AuthResponse
}


