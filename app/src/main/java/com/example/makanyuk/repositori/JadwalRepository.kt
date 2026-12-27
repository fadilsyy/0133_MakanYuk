package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.JadwalModel
import com.example.makanyuk.modeldata.MatakuliahModel
import com.example.makanyuk.modeldata.RingkasanModel
import com.example.makanyuk.modeldata.TambahJadwalRequest
import com.example.makanyuk.modeldata.UbahJadwalRequest
import kotlinx.serialization.json.Json

class JadwalRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun ambilDaftarMatakuliah(): HasilApi<List<MatakuliahModel>> =
        panggilApi(apiService, json) { it.ambilDaftarMatakuliah() }

    suspend fun ambilDaftar(q: String? = null): HasilApi<List<JadwalModel>> =
        panggilApi(apiService, json) {
            it.ambilDaftarJadwal(q?.takeIf { kueri -> kueri.isNotBlank() })
        }

    suspend fun tambah(uname: String, hari: String, kodeMk: String): HasilApi<JadwalModel> =
        panggilApi(apiService, json) {
            it.tambahJadwal(TambahJadwalRequest(uname = uname, hari = hari, kode_mk = kodeMk))
        }

    suspend fun ubah(
        uname: String,
        hariLama: String,
        hariBaru: String,
        kodeMk: String? = null,
        kodeMkBaru: String? = null
    ): HasilApi<JadwalModel> =
        panggilApi(apiService, json) {
            it.ubahJadwal(
                uname,
                hariLama,
                UbahJadwalRequest(
                    hari = hariBaru,
                    kode_mk = kodeMk?.takeIf { k -> k.isNotBlank() },
                    kode_mk_baru = kodeMkBaru?.takeIf { k -> k.isNotBlank() }
                )
            )
        }

    suspend fun hapus(uname: String, hari: String, kodeMk: String? = null): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.hapusJadwal(uname, hari, kodeMk?.takeIf { k -> k.isNotBlank() })
        }

    suspend fun ambilRingkasan(): HasilApi<RingkasanModel> =
        panggilApi(apiService, json) { it.ambilRingkasan() }
}
