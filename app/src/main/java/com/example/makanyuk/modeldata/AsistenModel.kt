package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class AsistenModel(
    val uname: String,
    val nama: String,
    val id_tele: String,
    val status: String = "Aktif",
    val boleh_hapus: Boolean = false
)

@Serializable
data class TambahAnggotaRequest(
    val uname: String,
    val password: String,
    val nama: String,
    val id_tele: String
)

@Serializable
data class UbahAnggotaRequest(
    val nama: String,
    val id_tele: String,
    val status: String? = null
)

@Serializable
data class ResetPasswordRequest(
    val password_baru: String
)
