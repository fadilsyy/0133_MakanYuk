package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class MatakuliahModel(
    val kode_mk: String,
    val nama_matakuliah: String,
    val boleh_hapus: Boolean = false
)

@Serializable
data class TambahMatakuliahRequest(
    val kode_mk: String,
    val nama_matakuliah: String
)

@Serializable
data class UbahMatakuliahRequest(
    val nama_matakuliah: String
)

@Serializable
data class JadwalModel(
    val penugasan_id: String = "",
    val uname: String,
    val nama: String,
    val jenis: String,
    val status: String = "Aktif",
    val kode_mk: String = "",
    val nama_matakuliah: String = "",
    val hari: String,
    val periode_id: String = "",
    val tahun_ajaran: String = "",
    val semester: String = "",
    val created_at: String = "",
    val boleh_hapus: Boolean = false
)

@Serializable
data class ItemDetailJadwal(
    val penugasan_id: String,
    val kode_mk: String,
    val nama_matakuliah: String,
    val hari: String,
    val created_at: String = "",
    val boleh_hapus: Boolean = false
)

@Serializable
data class DetailJadwalModel(
    val person_id: String = "",
    val uname: String,
    val nama: String,
    val jenis: String,
    val status: String = "Aktif",
    val periode_id: String,
    val tahun_ajaran: String = "",
    val semester: String = "",
    val boleh_hapus_semua: Boolean = false,
    val daftar_jadwal: List<ItemDetailJadwal> = emptyList()
)

@Serializable
data class HapusBanyakJadwalRequest(
    val penugasan_id: List<String>
)

@Serializable
data class HapusBanyakMatakuliahRequest(
    val kode_mk: List<String>
)

@Serializable
data class TambahJadwalRequest(
    val uname: String,
    val hari: String,
    val kode_mk: String,
    val periode_id: String? = null
)

@Serializable
data class UbahJadwalRequest(
    val hari: String,
    val kode_mk: String? = null,
    val kode_mk_baru: String? = null,
    val periode_id: String? = null
)
