package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.LoginRequest
import com.example.makanyuk.modeldata.LogoutRequest
import com.example.makanyuk.modeldata.PerangkatRequest
import com.example.makanyuk.modeldata.RefreshRequest
import com.example.makanyuk.modeldata.RefreshResponse
import com.example.makanyuk.modeldata.SesiModel
import kotlinx.serialization.json.Json

class AuthRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun login(uname: String, password: String): HasilApi<SesiModel> =
        panggilApi(apiService, json) {
            it.login(LoginRequest(uname = uname, password = password))
        }

    suspend fun refreshToken(refreshToken: String): HasilApi<RefreshResponse> =
        panggilApi(apiService, json) {
            it.refreshToken(RefreshRequest(refresh_token = refreshToken))
        }

    suspend fun logout(accessToken: String, refreshToken: String?): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.logout("Bearer $accessToken", LogoutRequest(refresh_token = refreshToken))
        }

    suspend fun hapusPerangkat(accessToken: String, fcmToken: String): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.hapusPerangkat(
                request = PerangkatRequest(fcm_token = fcmToken),
                otorisasi = "Bearer $accessToken"
            )
        }
}
