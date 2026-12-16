package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class LogBroadcastModel(
    val id_log: Int,
    val uname: String,
    val nama: String? = null,
    val waktu_kirim: String,
    val keterangan: String? = null
)

@Serializable
data class TambahLogRequest(
    val uname: String,
    val waktu_kirim: String,
    val keterangan: String? = null
)

@Serializable
data class UbahLogRequest(
    val keterangan: String? = null
)
