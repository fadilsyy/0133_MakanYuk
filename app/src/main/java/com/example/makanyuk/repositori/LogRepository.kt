package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.HapusBanyakLogRequest
import com.example.makanyuk.modeldata.LogBroadcastModel
import kotlinx.serialization.json.Json

class LogRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun ambilDaftar(bulan: String? = null, q: String? = null): HasilApi<List<LogBroadcastModel>> =
        panggilApi(apiService, json) {
            it.ambilDaftarLog(
                bulan = bulan,
                q = q?.takeIf { kueri -> kueri.isNotBlank() }
            )
        }

    suspend fun hapus(idLog: Int): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) { it.hapusLog(idLog) }

    suspend fun hapusBanyak(daftarId: List<Int>): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.hapusBanyakLog(HapusBanyakLogRequest(id_log = daftarId))
        }
}
