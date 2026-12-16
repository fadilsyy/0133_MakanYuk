package com.example.makanyuk.apiservice

import com.example.makanyuk.repositori.SesiRepository
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class PenyisipToken(
    private val sesiRepository: SesiRepository
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.encodedPath.contains("/auth/")) {
            return chain.proceed(request)
        }
        val token = runBlocking { sesiRepository.ambilAccessToken() }
        val requestBaru = if (!token.isNullOrBlank()) {
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }
        return chain.proceed(requestBaru)
    }
}
