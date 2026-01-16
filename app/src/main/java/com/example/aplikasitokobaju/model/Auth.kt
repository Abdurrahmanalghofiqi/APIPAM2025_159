package com.example.aplikasitokobaju.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginResponse(
    @SerialName("id_user")
    val idUser: Int,
    val nama: String,
    val email: String,
    val role: String,
    val token: String
)

@Serializable
data class AuthResponse(
    val message: String
)
