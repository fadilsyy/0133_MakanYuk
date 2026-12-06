package com.example.makanyuk.repositori

import android.content.Context
import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.apiservice.RetrofitClient

interface ContainerApp {
    val tokenStorage: TokenStorage
    val apiService: ApiService
}

class DefaultContainerApp(private val context: Context) : ContainerApp {

    override val tokenStorage: TokenStorage by lazy {
        TokenStorage(context)
    }

    override val apiService: ApiService by lazy {
        RetrofitClient.buatApiService(tokenStorage)
    }
}