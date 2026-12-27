package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.HapusBanyakMatakuliahRequest
import com.example.makanyuk.modeldata.HapusBanyakPeriodeRequest
import com.example.makanyuk.modeldata.MatakuliahModel
import com.example.makanyuk.modeldata.PeriodeModel
import com.example.makanyuk.modeldata.SimpanPeriodeRequest
import com.example.makanyuk.modeldata.TambahMatakuliahRequest
import com.example.makanyuk.modeldata.UbahMatakuliahRequest
import kotlinx.serialization.json.Json

class MasterRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun ambilDaftarMatakuliah(q: String? = null): HasilApi<List<MatakuliahModel>> =
        panggilApi(apiService, json) {
            it.ambilDaftarMatakuliah(q?.takeIf { kueri -> kueri.isNotBlank() })
        }

    suspend fun tambahMatakuliah(request: TambahMatakuliahRequest): HasilApi<MatakuliahModel> =
        panggilApi(apiService, json) { it.tambahMatakuliah(request) }

    suspend fun ubahMatakuliah(
        kodeMk: String,
        request: UbahMatakuliahRequest
    ): HasilApi<MatakuliahModel> =
        panggilApi(apiService, json) { it.ubahMatakuliah(kodeMk, request) }

    suspend fun hapusMatakuliah(kodeMk: String): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) { it.hapusMatakuliah(kodeMk) }

    suspend fun hapusBanyakMatakuliah(daftarKodeMk: List<String>): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.hapusBanyakMatakuliah(HapusBanyakMatakuliahRequest(kode_mk = daftarKodeMk))
        }

    suspend fun ambilDaftarPeriode(q: String? = null): HasilApi<List<PeriodeModel>> =
        panggilApi(apiService, json) {
            it.ambilDaftarPeriode(q?.takeIf { kueri -> kueri.isNotBlank() })
        }

    suspend fun tambahPeriode(request: SimpanPeriodeRequest): HasilApi<PeriodeModel> =
        panggilApi(apiService, json) { it.tambahPeriode(request) }

    suspend fun ubahPeriode(
        periodeId: String,
        request: SimpanPeriodeRequest
    ): HasilApi<PeriodeModel> =
        panggilApi(apiService, json) { it.ubahPeriode(periodeId, request) }

    suspend fun aktifkanPeriode(periodeId: String): HasilApi<PeriodeModel> =
        panggilApi(apiService, json) { it.aktifkanPeriode(periodeId) }

    suspend fun hapusPeriode(periodeId: String): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) { it.hapusPeriode(periodeId) }

    suspend fun hapusBanyakPeriode(daftarPeriodeId: List<String>): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.hapusBanyakPeriode(HapusBanyakPeriodeRequest(periode_id = daftarPeriodeId))
        }
}
