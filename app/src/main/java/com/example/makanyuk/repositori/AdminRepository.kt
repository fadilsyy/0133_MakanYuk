package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.AdminModel
import com.example.makanyuk.modeldata.TambahAdminRequest
import com.example.makanyuk.modeldata.UbahAdminRequest
import kotlinx.serialization.json.Json

class AdminRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun ambilDaftar(q: String? = null): HasilApi<List<AdminModel>> =
        panggilApi(apiService, json) {
            it.ambilDaftarAdmin(q?.takeIf { kueri -> kueri.isNotBlank() })
        }

    suspend fun tambah(request: TambahAdminRequest): HasilApi<AdminModel> =
        panggilApi(apiService, json) { it.tambahAdmin(request) }

    suspend fun ubah(uname: String, request: UbahAdminRequest): HasilApi<AdminModel> =
        panggilApi(apiService, json) { it.ubahAdmin(uname, request) }

    suspend fun hapus(uname: String): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) { it.hapusAdmin(uname) }
}
