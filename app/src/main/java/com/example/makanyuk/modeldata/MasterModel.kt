package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class PeriodeModel(
    val periode_id: String,
    val tahun_ajaran: String,
    val semester: String,
    val aktif: Boolean = false,
    val boleh_hapus: Boolean = false
)

@Serializable
data class SimpanPeriodeRequest(
    val tahun_ajaran: String,
    val semester: String,
    val jadikan_aktif: Boolean = false
)

@Serializable
data class HapusBanyakPeriodeRequest(
    val periode_id: List<String>
)
