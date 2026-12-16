package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.LogBroadcastModel
import com.example.makanyuk.modeldata.TambahLogRequest
import com.example.makanyuk.modeldata.UbahLogRequest
import kotlinx.serialization.json.Json

class LogRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun ambilDaftar(bulan: Int? = null, q: String? = null): HasilApi<List<LogBroadcastModel>> =
        panggilApi(apiService, json) {
            it.ambilDaftarLog(
                bulan = bulan,
                q = q?.takeIf { kueri -> kueri.isNotBlank() }
            )
        }

    suspend fun tambah(request: TambahLogRequest): HasilApi<LogBroadcastModel> =
        panggilApi(apiService, json) { it.tambahLog(request) }

    suspend fun ubah(idLog: Int, keterangan: String?): HasilApi<LogBroadcastModel> =
        panggilApi(apiService, json) { it.ubahLog(idLog, UbahLogRequest(keterangan = keterangan)) }

    suspend fun hapus(idLog: Int): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) { it.hapusLog(idLog) }
}
