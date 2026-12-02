package com.ashadujjaman.akhor.data.remote

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Attaches the Firebase Auth Bearer ID token to outbound requests when a user is signed in.
 */
class AuthTokenInterceptor(
    private val tokenProvider: suspend (forceRefresh: Boolean) -> String?,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = runCatching { runBlocking { tokenProvider(false) } }.getOrNull()
        val request = if (!token.isNullOrBlank()) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }

        val response = chain.proceed(request)
        if (response.code == 401 && !token.isNullOrBlank()) {
            val refreshed = runCatching { runBlocking { tokenProvider(true) } }.getOrNull()
            if (!refreshed.isNullOrBlank() && refreshed != token) {
                response.close()
                val retryRequest = original.newBuilder()
                    .header("Authorization", "Bearer $refreshed")
                    .build()
                return chain.proceed(retryRequest)
            }
        }
        return response
    }
}
