package com.example.makanyuk.apiservice

import com.example.makanyuk.modeldata.AdminModel
import com.example.makanyuk.modeldata.AsistenModel
import com.example.makanyuk.modeldata.DetailJadwalModel
import com.example.makanyuk.modeldata.GantiPasswordRequest
import com.example.makanyuk.modeldata.HapusBanyakJadwalRequest
import com.example.makanyuk.modeldata.HapusBanyakLogRequest
import com.example.makanyuk.modeldata.HapusBanyakMatakuliahRequest
import com.example.makanyuk.modeldata.HapusBanyakPeriodeRequest
import com.example.makanyuk.modeldata.HapusBanyakUnameRequest
import com.example.makanyuk.modeldata.HasilImporCsvJadwalModel
import com.example.makanyuk.modeldata.HasilImporCsvModel
import com.example.makanyuk.modeldata.ImporCsvJadwalRequest
import com.example.makanyuk.modeldata.ImporCsvRequest
import com.example.makanyuk.modeldata.InstrukturModel
import com.example.makanyuk.modeldata.JadwalModel
import com.example.makanyuk.modeldata.LogBroadcastModel
import com.example.makanyuk.modeldata.LoginRequest
import com.example.makanyuk.modeldata.LogoutRequest
import com.example.makanyuk.modeldata.MatakuliahModel
import com.example.makanyuk.modeldata.PerangkatRequest
import com.example.makanyuk.modeldata.PeriodeModel
import com.example.makanyuk.modeldata.QrHarianModel
import com.example.makanyuk.modeldata.RefreshRequest
import com.example.makanyuk.modeldata.RefreshResponse
import com.example.makanyuk.modeldata.ResetPasswordRequest
import com.example.makanyuk.modeldata.ResponsApi
import com.example.makanyuk.modeldata.RingkasanModel
import com.example.makanyuk.modeldata.SayaModel
import com.example.makanyuk.modeldata.ScanQrRequest
import com.example.makanyuk.modeldata.ScanQrResponse
import com.example.makanyuk.modeldata.SesiModel
import com.example.makanyuk.modeldata.SimpanPeriodeRequest
import com.example.makanyuk.modeldata.StatusBroadcastModel
import com.example.makanyuk.modeldata.TambahAdminRequest
import com.example.makanyuk.modeldata.TambahAnggotaRequest
import com.example.makanyuk.modeldata.TambahJadwalRequest
import com.example.makanyuk.modeldata.TambahMatakuliahRequest
import com.example.makanyuk.modeldata.TemplateCsvModel
import com.example.makanyuk.modeldata.TokenBaruResponse
import com.example.makanyuk.modeldata.UbahAdminRequest
import com.example.makanyuk.modeldata.UbahAnggotaRequest
import com.example.makanyuk.modeldata.UbahJadwalRequest
import com.example.makanyuk.modeldata.UbahMatakuliahRequest
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ResponsApi<SesiModel>>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshRequest): Response<ResponsApi<RefreshResponse>>

    @POST("auth/logout")
    suspend fun logout(
        @Header("Authorization") otorisasi: String,
        @Body request: LogoutRequest
    ): Response<ResponsApi<JsonElement>>

    @GET("ringkasan")
    suspend fun ambilRingkasan(): Response<ResponsApi<RingkasanModel>>

    @GET("saya")
    suspend fun ambilSaya(): Response<ResponsApi<SayaModel>>

    @PUT("saya/password")
    suspend fun gantiPassword(
        @Body request: GantiPasswordRequest
    ): Response<ResponsApi<TokenBaruResponse>>

    @GET("admin")
    suspend fun ambilDaftarAdmin(
        @Query("q") q: String? = null
    ): Response<ResponsApi<List<AdminModel>>>

    @GET("admin/{uname}")
    suspend fun ambilDetailAdmin(
        @Path("uname") uname: String
    ): Response<ResponsApi<AdminModel>>

    @POST("admin/hapus-banyak")
    suspend fun hapusBanyakAdmin(
        @Body request: HapusBanyakUnameRequest
    ): Response<ResponsApi<JsonElement>>

    @POST("admin")
    suspend fun tambahAdmin(
        @Body request: TambahAdminRequest
    ): Response<ResponsApi<AdminModel>>

    @PUT("admin/{uname}")
    suspend fun ubahAdmin(
        @Path("uname") uname: String,
        @Body request: UbahAdminRequest
    ): Response<ResponsApi<AdminModel>>

    @DELETE("admin/{uname}")
    suspend fun hapusAdmin(
        @Path("uname") uname: String
    ): Response<ResponsApi<JsonElement>>

    @POST("admin/{uname}/reset-password")
    suspend fun resetPasswordAdmin(
        @Path("uname") uname: String,
        @Body request: ResetPasswordRequest
    ): Response<ResponsApi<JsonElement>>

    @GET("anggota/template-csv")
    suspend fun ambilTemplateCsv(): Response<ResponsApi<TemplateCsvModel>>

    @POST("anggota/impor-csv")
    suspend fun imporCsvAnggota(
        @Body request: ImporCsvRequest
    ): Response<ResponsApi<HasilImporCsvModel>>

    @GET("asisten")
    suspend fun ambilDaftarAsisten(
        @Query("q") q: String? = null
    ): Response<ResponsApi<List<AsistenModel>>>

    @POST("asisten/hapus-banyak")
    suspend fun hapusBanyakAsisten(
        @Body request: HapusBanyakUnameRequest
    ): Response<ResponsApi<JsonElement>>

    @POST("asisten")
    suspend fun tambahAsisten(
        @Body request: TambahAnggotaRequest
    ): Response<ResponsApi<AsistenModel>>

    @PUT("asisten/{uname}")
    suspend fun ubahAsisten(
        @Path("uname") uname: String,
        @Body request: UbahAnggotaRequest
    ): Response<ResponsApi<AsistenModel>>

    @DELETE("asisten/{uname}")
    suspend fun hapusAsisten(
        @Path("uname") uname: String
    ): Response<ResponsApi<JsonElement>>

    @POST("asisten/{uname}/reset-password")
    suspend fun resetPasswordAsisten(
        @Path("uname") uname: String,
        @Body request: ResetPasswordRequest
    ): Response<ResponsApi<JsonElement>>

    @GET("instruktur")
    suspend fun ambilDaftarInstruktur(
        @Query("q") q: String? = null
    ): Response<ResponsApi<List<InstrukturModel>>>

    @POST("instruktur/hapus-banyak")
    suspend fun hapusBanyakInstruktur(
        @Body request: HapusBanyakUnameRequest
    ): Response<ResponsApi<JsonElement>>

    @POST("instruktur")
    suspend fun tambahInstruktur(
        @Body request: TambahAnggotaRequest
    ): Response<ResponsApi<InstrukturModel>>

    @PUT("instruktur/{uname}")
    suspend fun ubahInstruktur(
        @Path("uname") uname: String,
        @Body request: UbahAnggotaRequest
    ): Response<ResponsApi<InstrukturModel>>

    @DELETE("instruktur/{uname}")
    suspend fun hapusInstruktur(
        @Path("uname") uname: String
    ): Response<ResponsApi<JsonElement>>

    @POST("instruktur/{uname}/reset-password")
    suspend fun resetPasswordInstruktur(
        @Path("uname") uname: String,
        @Body request: ResetPasswordRequest
    ): Response<ResponsApi<JsonElement>>

    @GET("matakuliah")
    suspend fun ambilDaftarMatakuliah(
        @Query("q") q: String? = null
    ): Response<ResponsApi<List<MatakuliahModel>>>

    @POST("matakuliah")
    suspend fun tambahMatakuliah(
        @Body request: TambahMatakuliahRequest
    ): Response<ResponsApi<MatakuliahModel>>

    @PUT("matakuliah/{kode_mk}")
    suspend fun ubahMatakuliah(
        @Path("kode_mk") kodeMk: String,
        @Body request: UbahMatakuliahRequest
    ): Response<ResponsApi<MatakuliahModel>>

    @DELETE("matakuliah/{kode_mk}")
    suspend fun hapusMatakuliah(
        @Path("kode_mk") kodeMk: String
    ): Response<ResponsApi<JsonElement>>

    @POST("matakuliah/hapus-banyak")
    suspend fun hapusBanyakMatakuliah(
        @Body request: HapusBanyakMatakuliahRequest
    ): Response<ResponsApi<JsonElement>>

    @GET("periode")
    suspend fun ambilDaftarPeriode(
        @Query("q") q: String? = null
    ): Response<ResponsApi<List<PeriodeModel>>>

    @POST("periode")
    suspend fun tambahPeriode(
        @Body request: SimpanPeriodeRequest
    ): Response<ResponsApi<PeriodeModel>>

    @PUT("periode/{periode_id}")
    suspend fun ubahPeriode(
        @Path("periode_id") periodeId: String,
        @Body request: SimpanPeriodeRequest
    ): Response<ResponsApi<PeriodeModel>>

    @PUT("periode/{periode_id}/aktifkan")
    suspend fun aktifkanPeriode(
        @Path("periode_id") periodeId: String
    ): Response<ResponsApi<PeriodeModel>>

    @DELETE("periode/{periode_id}")
    suspend fun hapusPeriode(
        @Path("periode_id") periodeId: String
    ): Response<ResponsApi<JsonElement>>

    @POST("periode/hapus-banyak")
    suspend fun hapusBanyakPeriode(
        @Body request: HapusBanyakPeriodeRequest
    ): Response<ResponsApi<JsonElement>>

    @GET("jadwal")
    suspend fun ambilDaftarJadwal(
        @Query("q") q: String? = null,
        @Query("periode_id") periodeId: String? = null
    ): Response<ResponsApi<List<JadwalModel>>>

    @GET("jadwal/template-csv")
    suspend fun ambilTemplateCsvJadwal(): Response<ResponsApi<TemplateCsvModel>>

    @POST("jadwal/impor-csv")
    suspend fun imporCsvJadwal(
        @Body request: ImporCsvJadwalRequest
    ): Response<ResponsApi<HasilImporCsvJadwalModel>>

    @GET("jadwal/{uname}")
    suspend fun ambilDetailJadwal(
        @Path("uname") uname: String,
        @Query("periode_id") periodeId: String? = null
    ): Response<ResponsApi<DetailJadwalModel>>

    @POST("jadwal/hapus-banyak")
    suspend fun hapusBanyakJadwal(
        @Body request: HapusBanyakJadwalRequest
    ): Response<ResponsApi<JsonElement>>

    @POST("jadwal")
    suspend fun tambahJadwal(
        @Body request: TambahJadwalRequest
    ): Response<ResponsApi<JadwalModel>>

    @PUT("jadwal/{uname}/{hari}")
    suspend fun ubahJadwal(
        @Path("uname") uname: String,
        @Path("hari") hari: String,
        @Body request: UbahJadwalRequest
    ): Response<ResponsApi<JadwalModel>>

    @DELETE("jadwal/{uname}/{hari}")
    suspend fun hapusJadwal(
        @Path("uname") uname: String,
        @Path("hari") hari: String,
        @Query("kode_mk") kodeMk: String? = null,
        @Query("periode_id") periodeId: String? = null
    ): Response<ResponsApi<JsonElement>>

    @GET("log")
    suspend fun ambilDaftarLog(
        @Query("bulan") bulan: String? = null,
        @Query("q") q: String? = null
    ): Response<ResponsApi<List<LogBroadcastModel>>>

    @DELETE("log/{id}")
    suspend fun hapusLog(
        @Path("id") id: Int
    ): Response<ResponsApi<JsonElement>>

    @POST("log/hapus-banyak")
    suspend fun hapusBanyakLog(
        @Body request: HapusBanyakLogRequest
    ): Response<ResponsApi<JsonElement>>

    @GET("qr/harian")
    suspend fun ambilQrHarian(): Response<ResponsApi<QrHarianModel>>

    @POST("qr/scan")
    suspend fun scanQr(
        @Body request: ScanQrRequest
    ): Response<ResponsApi<ScanQrResponse>>

    @GET("broadcast/status")
    suspend fun ambilStatusBroadcast(): Response<ResponsApi<StatusBroadcastModel>>

    @POST("broadcast/kirim")
    suspend fun kirimBroadcast(): Response<ResponsApi<StatusBroadcastModel>>

    @POST("perangkat")
    suspend fun daftarkanPerangkat(
        @Body request: PerangkatRequest
    ): Response<ResponsApi<JsonElement>>

    @HTTP(method = "DELETE", path = "perangkat", hasBody = true)
    suspend fun hapusPerangkat(
        @Body request: PerangkatRequest,
        @Header("Authorization") otorisasi: String? = null
    ): Response<ResponsApi<JsonElement>>
}
