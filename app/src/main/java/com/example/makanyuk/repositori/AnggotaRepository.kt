package com.example.makanyuk.repositori

import com.example.makanyuk.apiservice.ApiService
import com.example.makanyuk.modeldata.AsistenModel
import com.example.makanyuk.modeldata.HapusBanyakUnameRequest
import com.example.makanyuk.modeldata.HasilImporCsvModel
import com.example.makanyuk.modeldata.ImporCsvRequest
import com.example.makanyuk.modeldata.InstrukturModel
import com.example.makanyuk.modeldata.ResetPasswordRequest
import com.example.makanyuk.modeldata.TambahAnggotaRequest
import com.example.makanyuk.modeldata.TemplateCsvModel
import com.example.makanyuk.modeldata.UbahAnggotaRequest
import kotlinx.serialization.json.Json

class AnggotaRepository(
    private val apiService: ApiService?,
    private val json: Json
) {
    suspend fun ambilDaftarAsisten(q: String? = null): HasilApi<List<AsistenModel>> =
        panggilApi(apiService, json) {
            it.ambilDaftarAsisten(q?.takeIf { kueri -> kueri.isNotBlank() })
        }

    suspend fun tambahAsisten(request: TambahAnggotaRequest): HasilApi<AsistenModel> =
        panggilApi(apiService, json) { it.tambahAsisten(request) }

    suspend fun ubahAsisten(uname: String, request: UbahAnggotaRequest): HasilApi<AsistenModel> =
        panggilApi(apiService, json) { it.ubahAsisten(uname, request) }

    suspend fun hapusAsisten(uname: String): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) { it.hapusAsisten(uname) }

    suspend fun hapusBanyakAsisten(daftarUname: List<String>): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.hapusBanyakAsisten(HapusBanyakUnameRequest(uname = daftarUname))
        }

    suspend fun resetPasswordAsisten(uname: String, passwordBaru: String): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.resetPasswordAsisten(uname, ResetPasswordRequest(password_baru = passwordBaru))
        }

    suspend fun ambilDaftarInstruktur(q: String? = null): HasilApi<List<InstrukturModel>> =
        panggilApi(apiService, json) {
            it.ambilDaftarInstruktur(q?.takeIf { kueri -> kueri.isNotBlank() })
        }

    suspend fun tambahInstruktur(request: TambahAnggotaRequest): HasilApi<InstrukturModel> =
        panggilApi(apiService, json) { it.tambahInstruktur(request) }

    suspend fun ubahInstruktur(uname: String, request: UbahAnggotaRequest): HasilApi<InstrukturModel> =
        panggilApi(apiService, json) { it.ubahInstruktur(uname, request) }

    suspend fun hapusInstruktur(uname: String): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) { it.hapusInstruktur(uname) }

    suspend fun hapusBanyakInstruktur(daftarUname: List<String>): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.hapusBanyakInstruktur(HapusBanyakUnameRequest(uname = daftarUname))
        }

    suspend fun resetPasswordInstruktur(uname: String, passwordBaru: String): HasilApi<Unit> =
        panggilApiTanpaData(apiService, json) {
            it.resetPasswordInstruktur(uname, ResetPasswordRequest(password_baru = passwordBaru))
        }

    suspend fun ambilTemplateCsv(): HasilApi<TemplateCsvModel> =
        panggilApi(apiService, json) { it.ambilTemplateCsv() }

    suspend fun imporCsv(kontenCsv: String): HasilApi<HasilImporCsvModel> =
        panggilApi(apiService, json) { it.imporCsvAnggota(ImporCsvRequest(csv = kontenCsv)) }
}
