package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class StatusBroadcastModel(
    val aktif: Boolean = false,
    val fcm_tersedia: Boolean = false,
    val dalam_jam_operasional: Boolean = false,
    val tanggal: String? = null,
    val hari: String? = null,
    val berlaku_hingga: String? = null,
    val dimulai_pada: String? = null,
    val terakhir_kirim: String? = null,
    val putaran: Int = 0,
    val jadwal_berikutnya: String? = null,
    val sisa_penerima: Int = 0,
    val penerima_punya_perangkat: Int = 0,
    val jumlah_terkirim: Int? = null
)

@Serializable
data class PerangkatRequest(
    val fcm_token: String
)
