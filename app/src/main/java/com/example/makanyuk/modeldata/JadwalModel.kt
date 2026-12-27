package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class MatakuliahModel(
    val kode_mk: String,
    val nama_matakuliah: String
)

@Serializable
data class JadwalModel(
    val penugasan_id: String = "",
    val uname: String,
    val nama: String,
    val jenis: String,
    val kode_mk: String = "",
    val nama_matakuliah: String = "",
    val hari: String
)

@Serializable
data class TambahJadwalRequest(
    val uname: String,
    val hari: String,
    val kode_mk: String
)

@Serializable
data class UbahJadwalRequest(
    val hari: String,
    val kode_mk: String? = null,
    val kode_mk_baru: String? = null
)
