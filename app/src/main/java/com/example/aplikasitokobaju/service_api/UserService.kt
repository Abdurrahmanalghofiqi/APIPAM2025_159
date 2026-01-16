package com.example.aplikasitokobaju.service_api

import com.example.aplikasitokobaju.model.AllUserResponse
import com.example.aplikasitokobaju.model.User
import com.example.aplikasitokobaju.model.UserDetailResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UserService {
    @GET("user")
    suspend fun getAllUser(): AllUserResponse

    @GET("user/{id}")
    suspend fun getUserbyID(
        @Path("id") idUser: Int
    ): UserDetailResponse

    @POST("user/tambah")
    suspend fun insertUser(@Body user: User)

    @PUT("user/{id}")
    suspend fun updateUser(
        @Path("id") idUser: Int,
        @Body user: User
    )

    @DELETE("user/{id}")
    suspend fun deleteUser(
        @Path("id") idUser: Int
    ): Response<Void>
}