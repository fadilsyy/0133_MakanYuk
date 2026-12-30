package com.example.makanyuk.repositori

import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.apiservice.KonfigurasiApi
import com.example.makanyuk.apiservice.PembaruToken
import com.example.makanyuk.apiservice.PenyisipToken
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val konteks: Context
    val sesiRepository: SesiRepository
    val authRepository: AuthRepository
    val adminRepository: AdminRepository
    val anggotaRepository: AnggotaRepository
    val jadwalRepository: JadwalRepository
    val logRepository: LogRepository
    val sayaRepository: SayaRepository
    val qrRepository: QrRepository
    val masterRepository: MasterRepository
    val broadcastRepository: BroadcastRepository
}

class DefaultAppContainer(override val konteks: Context) : AppContainer {
    private val json = Json { ignoreUnknownKeys = true }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if ((konteks.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            HttpLoggingInterceptor.Level.BASIC
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    override val sesiRepository: SesiRepository by lazy {
        SesiRepository(konteks)
    }

    private val refreshClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val refreshApiService: ApiService? by lazy {
        buatApiService(refreshClient)
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(PenyisipToken(sesiRepository))
            .authenticator(PembaruToken(sesiRepository, refreshApiService))
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val apiService: ApiService? by lazy {
        buatApiService(okHttpClient)
    }

    override val authRepository: AuthRepository by lazy {
        AuthRepository(refreshApiService, json)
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

    override val qrRepository: QrRepository by lazy {
        QrRepository(apiService, json)
    }

    override val masterRepository: MasterRepository by lazy {
        MasterRepository(apiService, json)
    }

    override val broadcastRepository: BroadcastRepository by lazy {
        BroadcastRepository(apiService, json)
    }

    private fun buatApiService(client: OkHttpClient): ApiService? {
        if (!KonfigurasiApi.alamatValid()) return null
        return Retrofit.Builder()
            .baseUrl(KonfigurasiApi.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ApiService::class.java)
    }
}
