package com.example.makanyuk.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class AdminModel(
    val person_id: String = "",
    val uname: String,
    val nama_admin: String,
    val no_tlpn: String,
    val alamat: String,
    val peran: String,
    val status: String = "Aktif",
    val boleh_hapus: Boolean = false
)

@Serializable
data class TambahAdminRequest(
    val uname: String,
    val password: String,
    val nama_admin: String,
    val no_tlpn: String,
    val alamat: String
)

@Serializable
data class UbahAdminRequest(
    val nama_admin: String,
    val no_tlpn: String,
    val alamat: String,
    val status: String? = null
)

@Serializable
data class HapusBanyakUnameRequest(
    val uname: List<String>
)
