package com.example.makanyuk.modeldata

data class AsistenModel(
    val nama: String,
    val uname: String,
    val id_tele: String
)

val contohAsisten = AsistenModel(
    nama = "Andi Pratama",
    uname = "asisten1",
    id_tele = "andi_pratama"
)
