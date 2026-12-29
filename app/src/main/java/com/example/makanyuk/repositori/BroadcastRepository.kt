package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.PerangkatRequest
import com.example.makanyuk.modeldata.StatusBroadcastModel
import kotlinx.serialization.json.Json

class BroadcastRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun ambilStatus(): HasilApi<StatusBroadcastModel> =
        panggilApi(apiService, json) { it.ambilStatusBroadcast() }

    suspend fun kirimBroadcast(): HasilApi<StatusBroadcastModel> =
        panggilApi(apiService, json) { it.kirimBroadcast() }

    suspend fun daftarkanPerangkat(fcmToken: String): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.daftarkanPerangkat(PerangkatRequest(fcm_token = fcmToken))
        }

    suspend fun hapusPerangkat(fcmToken: String): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.hapusPerangkat(PerangkatRequest(fcm_token = fcmToken))
        }
}
