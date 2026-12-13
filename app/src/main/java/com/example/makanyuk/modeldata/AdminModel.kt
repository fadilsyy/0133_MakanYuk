package com.example.makanyuk.modeldata

data class AdminModel(
    val nama_admin: String,
    val uname: String,
    val no_tlpn: String,
    val alamat: String,
    val peran: String
)

val contohSuperAdmin = AdminModel(
    nama_admin = "Budi Santoso",
    uname = "superadmin",
    no_tlpn = "081234567890",
    alamat = "Yogyakarta",
    peran = "Super Admin"
)

val contohAdmin = AdminModel(
    nama_admin = "Budi Santoso",
    uname = "admin1",
    no_tlpn = "081234567890",
    alamat = "Yogyakarta",
    peran = "Admin"
)
