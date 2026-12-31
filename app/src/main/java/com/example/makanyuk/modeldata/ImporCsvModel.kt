package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class TemplateCsvModel(
    val nama_berkas: String,
    val konten_csv: String
)

@Serializable
data class ImporCsvRequest(
    val csv: String
)

@Serializable
data class HasilImporCsvModel(
    val jumlah_berhasil: Int = 0,
    val jumlah_asisten: Int = 0,
    val jumlah_instruktur: Int = 0
)

@Serializable
data class ImporCsvJadwalRequest(
    val csv: String,
    val periode_id: String? = null
)

@Serializable
data class HasilImporCsvJadwalModel(
    val jumlah_berhasil: Int = 0,
    val jumlah_baris: Int = 0,
    val jumlah_pengguna: Int = 0,
    val periode_id: String = "",
    val semester: String = "",
    val tahun_ajaran: String = ""
)
