package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class LogBroadcastModel(
    val id_log: Int,
    val uname: String,
    val nama: String? = null,
    val waktu_kirim: String,
    val keterangan: String? = null,
    val boleh_hapus: Boolean = false
)

@Serializable
data class HapusBanyakLogRequest(
    val id_log: List<Int>
)
