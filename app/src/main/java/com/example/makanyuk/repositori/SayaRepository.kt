package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.GantiPasswordRequest
import com.example.makanyuk.modeldata.SayaModel
import com.example.makanyuk.modeldata.TokenBaruResponse
import kotlinx.serialization.json.Json

class SayaRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun ambilSaya(): HasilApi<SayaModel> =
        panggilApi(apiService, json) { it.ambilSaya() }

    suspend fun gantiPassword(
        passwordLama: String,
        passwordBaru: String
    ): HasilApi<TokenBaruResponse> =
        panggilApi(apiService, json) {
            it.gantiPassword(
                GantiPasswordRequest(
                    password_lama = passwordLama,
                    password_baru = passwordBaru
                )
            )
        }
}
