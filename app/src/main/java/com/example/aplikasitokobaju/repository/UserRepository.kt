package com.example.aplikasitokobaju.repository

import com.example.aplikasitokobaju.model.AllUserResponse
import com.example.aplikasitokobaju.model.User
import com.example.aplikasitokobaju.service_api.UserService
import java.io.IOException

interface UserRepository {
    suspend fun insertUser(user: User)

    suspend fun getUser(): AllUserResponse

    suspend fun updateUser(idUser: Int, user: User)

    suspend fun deleteUser(idUser: Int)

    suspend fun getUserbyID(idUser: Int): User

    suspend fun getAllUser(): List<User>
}

class NetworkUserRepository(
    private val userService: UserService
): UserRepository {
    override suspend fun insertUser(user: User) {
        userService.insertUser(user)
    }

    override suspend fun updateUser(idUser: Int, user: User) {
        userService.updateUser(idUser, user)
    }

    override suspend fun deleteUser(idUser: Int) {
        try {
            val response = userService.deleteUser(idUser)
            if (!response.isSuccessful) {
                throw IOException(
                    "Failed to delete User. HTTP Status code: " +
                            "${response.code()}"
                )
            } else {
                response.message()
                println(response.message())
            }
        } catch (e: Exception){
            throw  e
        }
    }

    override suspend fun getUserbyID(idUser: Int): User {
        return userService.getUserbyID(idUser).data
    }

    override suspend fun getUser(): AllUserResponse =
        userService.getAllUser()

    override suspend fun getAllUser(): List<User> {
        return userService.getAllUser().data
    }
} 