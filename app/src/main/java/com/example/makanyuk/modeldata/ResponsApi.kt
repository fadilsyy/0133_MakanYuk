package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class ResponsApi<T>(
    val pesan: String = "",
    val data: T? = null,
    val kesalahan: Map<String, String>? = null
)
