package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.DetailJadwalModel
import com.example.makanyuk.modeldata.HapusBanyakJadwalRequest
import com.example.makanyuk.modeldata.HasilImporCsvJadwalModel
import com.example.makanyuk.modeldata.ImporCsvJadwalRequest
import com.example.makanyuk.modeldata.JadwalModel
import com.example.makanyuk.modeldata.MatakuliahModel
import com.example.makanyuk.modeldata.RingkasanModel
import com.example.makanyuk.modeldata.TambahJadwalRequest
import com.example.makanyuk.modeldata.TemplateCsvModel
import com.example.makanyuk.modeldata.UbahJadwalRequest
import kotlinx.serialization.json.Json

class JadwalRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun ambilDaftarMatakuliah(): HasilApi<List<MatakuliahModel>> =
        panggilApi(apiService, json) { it.ambilDaftarMatakuliah() }

    suspend fun ambilDaftar(q: String? = null, periodeId: String? = null): HasilApi<List<JadwalModel>> =
        panggilApi(apiService, json) {
            it.ambilDaftarJadwal(
                q = q?.takeIf { kueri -> kueri.isNotBlank() },
                periodeId = periodeId?.takeIf { id -> id.isNotBlank() }
            )
        }

    suspend fun ambilDetail(uname: String, periodeId: String? = null): HasilApi<DetailJadwalModel> =
        panggilApi(apiService, json) {
            it.ambilDetailJadwal(
                uname = uname,
                periodeId = periodeId?.takeIf { id -> id.isNotBlank() }
            )
        }

    suspend fun tambah(
        uname: String,
        hari: String,
        kodeMk: String,
        periodeId: String? = null
    ): HasilApi<JadwalModel> =
        panggilApi(apiService, json) {
            it.tambahJadwal(
                TambahJadwalRequest(
                    uname = uname,
                    hari = hari,
                    kode_mk = kodeMk,
                    periode_id = periodeId?.takeIf { id -> id.isNotBlank() }
                )
            )
        }

    suspend fun ubah(
        uname: String,
        hariLama: String,
        hariBaru: String,
        kodeMk: String? = null,
        kodeMkBaru: String? = null,
        periodeId: String? = null
    ): HasilApi<JadwalModel> =
        panggilApi(apiService, json) {
            it.ubahJadwal(
                uname,
                hariLama,
                UbahJadwalRequest(
                    hari = hariBaru,
                    kode_mk = kodeMk?.takeIf { k -> k.isNotBlank() },
                    kode_mk_baru = kodeMkBaru?.takeIf { k -> k.isNotBlank() },
                    periode_id = periodeId?.takeIf { id -> id.isNotBlank() }
                )
            )
        }

    suspend fun hapus(
        uname: String,
        hari: String,
        kodeMk: String? = null,
        periodeId: String? = null
    ): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.hapusJadwal(
                uname,
                hari,
                kodeMk?.takeIf { k -> k.isNotBlank() },
                periodeId?.takeIf { id -> id.isNotBlank() }
            )
        }

    suspend fun hapusBanyak(daftarPenugasanId: List<String>): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.hapusBanyakJadwal(HapusBanyakJadwalRequest(penugasan_id = daftarPenugasanId))
        }

    suspend fun ambilRingkasan(): HasilApi<RingkasanModel> =
        panggilApi(apiService, json) { it.ambilRingkasan() }

    suspend fun ambilTemplateCsv(): HasilApi<TemplateCsvModel> =
        panggilApi(apiService, json) { it.ambilTemplateCsvJadwal() }

    suspend fun imporCsv(
        kontenCsv: String,
        periodeId: String? = null
    ): HasilApi<HasilImporCsvJadwalModel> =
        panggilApi(apiService, json) {
            it.imporCsvJadwal(
                ImporCsvJadwalRequest(
                    csv = kontenCsv,
                    periode_id = periodeId?.takeIf { id -> id.isNotBlank() }
                )
            )
        }
}
