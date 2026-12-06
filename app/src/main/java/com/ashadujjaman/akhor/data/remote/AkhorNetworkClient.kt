package com.ashadujjaman.akhor.data.remote

import android.os.Build
import com.ashadujjaman.akhor.BuildConfig
import com.ashadujjaman.akhor.data.repository.AuthRepository
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.net.URI
import java.util.concurrent.TimeUnit

object AkhorNetworkClient {

    const val PRODUCTION_API_BASE_URL = "https://fs1mdevn97ytaxa1kcqm7zdd.sin.prisma.build/"

    internal fun isEmulatorDevice(): Boolean {
        val brand = Build.BRAND.orEmpty()
        val device = Build.DEVICE.orEmpty()
        val fingerprint = Build.FINGERPRINT.orEmpty()
        val hardware = Build.HARDWARE.orEmpty()
        val model = Build.MODEL.orEmpty()
        val manufacturer = Build.MANUFACTURER.orEmpty()
        val product = Build.PRODUCT.orEmpty()
        return (brand.startsWith("generic") && device.startsWith("generic"))
            || fingerprint.startsWith("generic")
            || fingerprint.startsWith("unknown")
            || fingerprint.equals("robolectric", ignoreCase = true)
            || hardware.contains("goldfish")
            || hardware.contains("ranchu")
            || model.contains("google_sdk")
            || model.contains("Emulator")
            || model.contains("Android SDK built for")
            || manufacturer.contains("Genymotion")
            || product.contains("sdk_gphone")
            || product.contains("sdk")
            || product.contains("emulator")
            || product.contains("simulator")
    }

    fun resolveBaseUrl(
        isEmulator: Boolean = isEmulatorDevice(),
        configuredBaseUrl: String? = null,
        isDebug: Boolean = BuildConfig.DEBUG,
    ): String {
        val raw = (configuredBaseUrl ?: runCatching {
            BuildConfig::class.java.getField("AKHOR_API_BASE_URL").get(null) as? String
        }.getOrNull())?.trim().orEmpty()
        val effective = raw.ifBlank {
            if (isDebug) "http://10.0.2.2:4000/" else PRODUCTION_API_BASE_URL
        }
        val normalized = if (effective.endsWith("/")) effective else "$effective/"
        val parsed = runCatching { URI(normalized) }.getOrNull()
        val host = parsed?.host?.lowercase().orEmpty()

        // Release APKs must never fall back to local dev hosts like 10.0.2.2 / 127.0.0.1 / localhost.
        if (!isDebug && (host == "10.0.2.2" || host == "127.0.0.1" || host == "localhost" || host.isBlank())) {
            return PRODUCTION_API_BASE_URL
        }
        if (isDebug && !isEmulator && host == "10.0.2.2") {
            return normalized.replaceFirst("://10.0.2.2", "://127.0.0.1")
        }
        return normalized
    }

    fun createApiService(
        authRepository: AuthRepository,
        baseUrl: String = resolveBaseUrl(),
    ): AkhorApiService {
        val moshi = Moshi.Builder().build()

        val clientBuilder = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
            .addInterceptor(AuthTokenInterceptor { forceRefresh ->
                authRepository.getIdToken(forceRefresh)
            })

        if (BuildConfig.DEBUG) {
            clientBuilder.addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                }
            )
        }

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(clientBuilder.build())
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AkhorApiService::class.java)
    }
}
