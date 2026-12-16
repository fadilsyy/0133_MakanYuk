package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.JadwalModel
import com.example.makanyuk.modeldata.RingkasanModel
import com.example.makanyuk.modeldata.TambahJadwalRequest
import com.example.makanyuk.modeldata.UbahJadwalRequest
import kotlinx.serialization.json.Json

class JadwalRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun ambilDaftar(q: String? = null): HasilApi<List<JadwalModel>> =
        panggilApi(apiService, json) {
            it.ambilDaftarJadwal(q?.takeIf { kueri -> kueri.isNotBlank() })
        }

    suspend fun tambah(uname: String, hari: String): HasilApi<JadwalModel> =
        panggilApi(apiService, json) {
            it.tambahJadwal(TambahJadwalRequest(uname = uname, hari = hari))
        }

    suspend fun ubah(uname: String, hariLama: String, hariBaru: String): HasilApi<JadwalModel> =
        panggilApi(apiService, json) {
            it.ubahJadwal(uname, hariLama, UbahJadwalRequest(hari = hariBaru))
        }

    suspend fun hapus(uname: String, hari: String): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) { it.hapusJadwal(uname, hari) }

    suspend fun ambilRingkasan(): HasilApi<RingkasanModel> =
        panggilApi(apiService, json) { it.ambilRingkasan() }
}
