package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class QrHarianModel(
    val kode_qr: String = "",
    val tanggal: String = "",
    val hari: String = "",
    val dibuat_pada: String = "",
    val berlaku_hingga: String = "",
    val jumlah_makan_siang: Int = 0
)

@Serializable
data class ScanQrRequest(
    val kode_qr: String
)

@Serializable
data class ScanQrResponse(
    val pengambilan_id: String = "",
    val tanggal: String = "",
    val hari: String = "",
    val waktu_ambil: String = "",
    val sudah_mengambil: Boolean = false
)
