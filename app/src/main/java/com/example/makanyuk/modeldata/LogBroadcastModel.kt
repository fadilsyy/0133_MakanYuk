package com.example.makanyuk.modeldata

data class LogBroadcastModel(
    val penerima: String,
    val waktu_kirim: String,
    val keterangan: String
)

val contohLogBroadcast = LogBroadcastModel(
    penerima = "Andi Pratama (asisten1)",
    waktu_kirim = "13 Desember 2026 12.00 WIB",
    keterangan = "Notifikasi makan siang terkirim"
)
