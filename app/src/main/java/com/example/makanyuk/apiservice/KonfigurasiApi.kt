package com.example.makanyuk.apiservice

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object KonfigurasiApi {
    const val BASE_URL = "<BASE-URL>"

    fun alamatValid(): Boolean {
        val url = BASE_URL.toHttpUrlOrNull() ?: return false
        return BASE_URL.endsWith("/") && (url.scheme == "http" || url.scheme == "https")
    }
}
