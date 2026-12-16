package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.ResponsApi
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import java.io.IOException

sealed class HasilApi<out T> {
    data class Sukses<T>(val data: T, val pesan: String = "") : HasilApi<T>()
    data class Gagal(
        val kode: Int,
        val pesan: String,
        val kesalahan: Map<String, String> = emptyMap()
    ) : HasilApi<Nothing>()

    data object TidakTerhubung : HasilApi<Nothing>()
}

internal suspend fun <T> panggilApi(
    apiService: ApiService?,
    json: Json,
    aksi: suspend (ApiService) -> Response<ResponsApi<T>>
): HasilApi<T> {
    if (apiService == null) return HasilApi.TidakTerhubung
    return try {
        val response = aksi(apiService)
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.data != null) {
                HasilApi.Sukses(body.data, body.pesan)
            } else {
                HasilApi.Gagal(response.code(), body?.pesan.orEmpty())
            }
        } else {
            bacaError(response, json)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: IOException) {
        HasilApi.TidakTerhubung
    } catch (_: Exception) {
        HasilApi.Gagal(kode = 0, pesan = "")
    }
}

internal suspend fun panggilApiTanpaData(
    apiService: ApiService?,
    json: Json,
    aksi: suspend (ApiService) -> Response<ResponsApi<JsonElement>>
): HasilApi<Unit> {
    if (apiService == null) return HasilApi.TidakTerhubung
    return try {
        val response = aksi(apiService)
        if (response.isSuccessful) {
            HasilApi.Sukses(Unit, response.body()?.pesan.orEmpty())
        } else {
            bacaError(response, json)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (_: IOException) {
        HasilApi.TidakTerhubung
    } catch (_: Exception) {
        HasilApi.Gagal(kode = 0, pesan = "")
    }
}

private fun bacaError(response: Response<*>, json: Json): HasilApi.Gagal {
    val raw = response.errorBody()?.string()
    val errorBody = raw?.let {
        runCatching { json.decodeFromString<ResponsApi<JsonElement>>(it) }.getOrNull()
    }
    return HasilApi.Gagal(
        kode = response.code(),
        pesan = errorBody?.pesan.orEmpty(),
        kesalahan = errorBody?.kesalahan.orEmpty()
    )
}
