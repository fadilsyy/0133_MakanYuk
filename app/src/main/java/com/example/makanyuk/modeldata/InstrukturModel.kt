package com.example.makanyuk.modeldata

data class InstrukturModel(
    val nama: String,
    val uname: String,
    val id_tele: String
)

val contohInstruktur = InstrukturModel(
    nama = "Siti Rahma",
    uname = "instruktur1",
    id_tele = "siti_rahma"
)
