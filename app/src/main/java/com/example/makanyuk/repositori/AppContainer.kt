package com.example.makanyuk.repositori

import android.content.Context
import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.apiservice.KonfigurasiApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

interface AppContainer {
    val konteks: Context
    val sesiRepository: SesiRepository
    val authRepository: AuthRepository
    val adminRepository: AdminRepository
    val anggotaRepository: AnggotaRepository
    val jadwalRepository: JadwalRepository
    val logRepository: LogRepository
    val sayaRepository: SayaRepository
}

class DefaultAppContainer(override val konteks: Context) : AppContainer {
    private val json = Json { ignoreUnknownKeys = true }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val apiService: ApiService? = if (KonfigurasiApi.alamatValid()) {
        Retrofit.Builder()
            .baseUrl(KonfigurasiApi.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ApiService::class.java)
    } else {
        null
    }

    override val sesiRepository: SesiRepository by lazy {
        SesiRepository(konteks)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, json)
    }

    override val adminRepository: AdminRepository by lazy {
        AdminRepository(apiService, json)
    }

    override val anggotaRepository: AnggotaRepository by lazy {
        AnggotaRepository(apiService, json)
    }

    override val jadwalRepository: JadwalRepository by lazy {
        JadwalRepository(apiService, json)
    }

    override val logRepository: LogRepository by lazy {
        LogRepository(apiService, json)
    }

    override val sayaRepository: SayaRepository by lazy {
        SayaRepository(apiService, json)
    }
}
