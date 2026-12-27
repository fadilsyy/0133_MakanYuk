package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class InstrukturModel(
    val uname: String,
    val nama: String,
    val id_tele: String,
    val status: String = "Aktif",
    val boleh_hapus: Boolean = false
)
