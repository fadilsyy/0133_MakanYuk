package com.example.makanyuk.modeldata

data class JadwalModel(
    val nama: String,
    val jenis: String,
    val hari: String
)

val contohJadwal = JadwalModel(
    nama = "Andi Pratama",
    jenis = "Asisten",
    hari = "Senin"
)

const val contohJumlahMakanSiang = 1
