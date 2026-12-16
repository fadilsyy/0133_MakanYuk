package com.example.makanyuk.apiservice

import com.example.makanyuk.modeldata.RefreshRequest
import com.example.makanyuk.repositori.SesiRepository
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

class PembaruToken(
    private val sesiRepository: SesiRepository,
    private val refreshApiService: ApiService?
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.url.encodedPath.contains("/auth/")) {
            return null
        }
        if (hitungPercobaan(response) >= 2) {
            runBlocking { sesiRepository.hapusSesi(berakhir = true) }
            return null
        }

        synchronized(this) {
            val tokenGagal = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
                ?.trim()
            val tokenSekarang = runBlocking { sesiRepository.ambilAccessToken() }
            if (!tokenSekarang.isNullOrBlank() && tokenSekarang != tokenGagal) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $tokenSekarang")
                    .build()
            }

            val refreshToken = runBlocking { sesiRepository.ambilRefreshToken() }
            if (refreshToken.isNullOrBlank()) {
                runBlocking { sesiRepository.hapusSesi(berakhir = true) }
                return null
            }

            val api = refreshApiService ?: return null
            val responsRefresh = try {
                runBlocking {
                    api.refreshToken(RefreshRequest(refresh_token = refreshToken))
                }
            } catch (_: IOException) {
                return null
            } catch (_: Exception) {
                return null
            }

            if (responsRefresh.isSuccessful) {
                val tokenBaru = responsRefresh.body()?.data?.access_token
                if (!tokenBaru.isNullOrBlank()) {
                    runBlocking { sesiRepository.perbaruiAccessToken(tokenBaru) }
                    return response.request.newBuilder()
                        .header("Authorization", "Bearer $tokenBaru")
                        .build()
                }
                return null
            }

            if (responsRefresh.code() == 400 || responsRefresh.code() == 401) {
                runBlocking { sesiRepository.hapusSesi(berakhir = true) }
            }
            return null
        }
    }

    private fun hitungPercobaan(response: Response): Int {
        var jumlah = 1
        var sebelumnya = response.priorResponse
        while (sebelumnya != null) {
            jumlah++
            sebelumnya = sebelumnya.priorResponse
        }
        return jumlah
    }
}
