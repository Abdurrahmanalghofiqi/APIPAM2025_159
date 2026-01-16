package com.example.aplikasitokobaju.utils

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_session")

class UserSession(private val context: Context) {

    companion object {
        val TOKEN = stringPreferencesKey("token")
        val ROLE = stringPreferencesKey("role")
        val NAMA = stringPreferencesKey("nama")
    }

    suspend fun saveSession(token: String, role: String, nama: String) {
        context.dataStore.edit {
            it[TOKEN] = token
            it[ROLE] = role
            it[NAMA] = nama
        }
    }

    fun getToken(): Flow<String?> =
        context.dataStore.data.map { it[TOKEN] }

    fun getRole(): Flow<String?> =
        context.dataStore.data.map { it[ROLE] }

    fun getNama(): Flow<String?> =
        context.dataStore.data.map { it[NAMA] }

    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
