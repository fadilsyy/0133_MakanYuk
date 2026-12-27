package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class SayaModel(
    val uname: String,
    val nama: String,
    val jenis: String,
    val id_tele: String,
    val hari: List<String> = emptyList(),
    val hari_ini: String,
    val berjadwal_hari_ini: Boolean,
    val sudah_mengambil: Boolean
)

@Serializable
data class GantiPasswordRequest(
    val password_lama: String,
    val password_baru: String
)

@Serializable
data class TokenBaruResponse(
    val access_token: String,
    val refresh_token: String
)
