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

@Serializable
data class ItemMonitoringPengambilan(
    val person_id: String = "",
    val uname: String,
    val nama: String,
    val jenis: String,
    val sudah_mengambil: Boolean = false,
    val waktu_ambil: String? = null,
    val pengambilan_id: String? = null
)

@Serializable
data class MonitoringPengambilanModel(
    val hari: String,
    val tanggal: String = "",
    val jumlah_makan_siang: Int = 0,
    val sudah_mengambil: Int = 0,
    val belum_mengambil: Int = 0,
    val daftar: List<ItemMonitoringPengambilan> = emptyList()
)
