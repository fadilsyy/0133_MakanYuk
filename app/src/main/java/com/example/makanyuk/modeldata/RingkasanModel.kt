package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RingkasanModel(
    val hari: String,
    val jumlah_makan_siang: Int
)
