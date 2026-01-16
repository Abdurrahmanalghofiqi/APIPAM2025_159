package com.example.aplikasitokobaju.utils

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val userSession: UserSession
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        val url = request.url.toString()

        if (url.contains("/api/auth/login") || url.contains("/api/auth/register")) {
            return chain.proceed(request)
        }

        val token = runBlocking {
            userSession.getToken().first()
        }

        val newRequest = request.newBuilder().apply {
            if (!token.isNullOrEmpty()) {
                addHeader("Authorization", "Bearer $token")
            }
        }.build()

        return chain.proceed(newRequest)
    }
}