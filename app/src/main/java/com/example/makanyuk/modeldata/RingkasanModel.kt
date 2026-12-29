package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RingkasanModel(
    val hari: String,
    val tanggal: String = "",
    val jumlah_makan_siang: Int,
    val sudah_mengambil: Int = 0,
    val belum_mengambil: Int = 0,
    val periode_id: String? = null,
    val tahun_ajaran: String? = null,
    val semester: String? = null
)
