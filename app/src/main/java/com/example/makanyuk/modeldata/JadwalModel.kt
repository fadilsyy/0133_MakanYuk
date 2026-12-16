package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class JadwalModel(
    val uname: String,
    val nama: String,
    val jenis: String,
    val hari: String
)

@Serializable
data class TambahJadwalRequest(
    val uname: String,
    val hari: String
)

@Serializable
data class UbahJadwalRequest(
    val hari: String
)
