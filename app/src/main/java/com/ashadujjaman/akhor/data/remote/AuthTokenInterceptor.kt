package com.ashadujjaman.akhor.data.remote

import android.os.Build
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Attaches the Firebase Auth Bearer ID token to outbound requests when a user is signed in.
 */
class AuthTokenInterceptor(
    private val tokenProvider: suspend (forceRefresh: Boolean) -> String?,
) : Interceptor {

    private val deviceId: String by lazy {
        val raw = "${Build.MANUFACTURER}_${Build.MODEL}_${Build.ID}".replace(Regex("[^a-zA-Z0-9_-]"), "_")
        "android_${raw.take(48)}"
    }

    private val deviceName: String by lazy {
        "${Build.MANUFACTURER} ${Build.MODEL}".trim().ifBlank { "Android App" }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = runCatching { runBlocking { tokenProvider(false) } }.getOrNull()
        val builder = original.newBuilder()
            .header("X-Device-Id", deviceId)
            .header("X-Device-Platform", "ANDROID")
            .header("X-Device-Name", deviceName)
        if (!token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }
        val request = builder.build()

        val response = chain.proceed(request)
        if (response.code == 401 && !token.isNullOrBlank()) {
            val refreshed = runCatching { runBlocking { tokenProvider(true) } }.getOrNull()
            if (!refreshed.isNullOrBlank() && refreshed != token) {
                response.close()
                val retryRequest = original.newBuilder()
                    .header("X-Device-Id", deviceId)
                    .header("X-Device-Platform", "ANDROID")
                    .header("X-Device-Name", deviceName)
                    .header("Authorization", "Bearer $refreshed")
                    .build()
                return chain.proceed(retryRequest)
            }
        }
        return response
    }
}
