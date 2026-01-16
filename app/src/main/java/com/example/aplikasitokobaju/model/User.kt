package com.example.aplikasitokobaju.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AllUserResponse(
    val status: Boolean,
    val message: String,
    val data: List<User>
)

@Serializable
data class UserDetailResponse(
    val status: Boolean,
    val message: String,
    val data: User
)

@Serializable
data class User(
    @SerialName("id_user")
    val idUser: Int,
    val nama: String,
    val email: String,
    val password: String? = null,
    val role: String,
)
