package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.QrHarianModel
import com.example.makanyuk.modeldata.ScanQrRequest
import com.example.makanyuk.modeldata.ScanQrResponse
import kotlinx.serialization.json.Json

class QrRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun ambilQrHarian(): HasilApi<QrHarianModel> =
        panggilApi(apiService, json) { it.ambilQrHarian() }

    suspend fun scanQr(kodeQr: String): HasilApi<ScanQrResponse> =
        panggilApi(apiService, json) { it.scanQr(ScanQrRequest(kode_qr = kodeQr)) }
}
