package com.d3ifcool.freelanceos.core.network

import android.os.Build
import com.d3ifcool.freelanceos.core.network.api.AuthApiService
import com.d3ifcool.freelanceos.core.network.api.JobApiService
import com.d3ifcool.freelanceos.core.network.api.ProposalApiService
import com.d3ifcool.freelanceos.core.network.interceptor.AuthInterceptor
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // IP Wi-Fi laptop untuk pengujian di HP fisik
    var physicalDeviceUrl: String = "http://172.20.10.2:8000/"

    // IP virtual router bawaan emulator Android Studio
    var emulatorUrl: String = "http://10.0.2.2:8000/"


    /**
     * URL kustom yang dapat diatur secara manual kapan saja
     */
    var customBaseUrl: String? = null

    /**
     * Otomatis mendeteksi apakah aplikasi sedang berjalan di Emulator atau di HP fisik asli
     */
    val isEmulator: Boolean
        get() = (Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu"))

    val defaultBaseUrl: String
        get() = customBaseUrl ?: if (isEmulator) emulatorUrl else physicalDeviceUrl

    /**
     * Memperbarui alamat IP laptop secara dinamis dengan port (default: 8000)
     */
    fun setServerIp(ip: String, port: Int = 8000) {
        val cleanIp = ip.removePrefix("http://").removePrefix("https://").trimEnd('/')
        customBaseUrl = "http://$cleanIp:$port/"
    }

    @Volatile
    var authToken: String? = null

    val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private var cachedOkHttpClient: OkHttpClient? = null

    fun getOrCreateOkHttpClient(
        tokenProvider: () -> String? = { authToken },
        isDebug: Boolean = true
    ): OkHttpClient {
        return cachedOkHttpClient ?: synchronized(this) {
            cachedOkHttpClient ?: createOkHttpClient(tokenProvider, isDebug).also {
                cachedOkHttpClient = it
            }
        }
    }

    fun createOkHttpClient(
        tokenProvider: () -> String? = { authToken },
        isDebug: Boolean = true
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (isDebug) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
        }

        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenProvider))
            .addInterceptor(loggingInterceptor)
            .build()
    }

    fun createRetrofit(
        baseUrl: String = defaultBaseUrl,
        okHttpClient: OkHttpClient = getOrCreateOkHttpClient()
    ): Retrofit {
        val normalizedBaseUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val contentType = "application/json".toMediaType()

        return Retrofit.Builder()
            .baseUrl(normalizedBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    val authApiService: AuthApiService
        get() = createRetrofit().create(AuthApiService::class.java)

    val jobApiService: JobApiService
        get() = createRetrofit().create(JobApiService::class.java)

    val proposalApiService: ProposalApiService
        get() = createRetrofit().create(ProposalApiService::class.java)
}
