package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.JadwalModel
import com.example.makanyuk.modeldata.PeriodeModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.JadwalRepository
import com.example.makanyuk.repositori.MasterRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JadwalPenggunaItem(
    val uname: String,
    val nama: String,
    val jenis: String,
    val status: String = "Aktif",
    val kodeMk: String,
    val namaMatakuliah: String,
    val periodeId: String,
    val labelPeriode: String,
    val daftarHari: List<String>,
    val daftarCreatedAt: List<String>
)

data class KelolaJadwalUiState(
    val daftarJadwal: List<JadwalPenggunaItem> = emptyList(),
    val daftarPeriode: List<PeriodeModel> = emptyList(),
    val periodeTerpilih: String? = null,
    val kueri: String = "",
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val targetHapus: JadwalPenggunaItem? = null,
    val sedangMenghapus: Boolean = false
)

class KelolaJadwalViewModel(
    private val jadwalRepository: JadwalRepository,
    private val masterRepository: MasterRepository,
    private val konteks: Context
) : ViewModel() {
    private val urutanHari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")

    private val _uiState = MutableStateFlow(KelolaJadwalUiState())
    val uiState: StateFlow<KelolaJadwalUiState> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private var jobMuat: Job? = null
    private var jobCari: Job? = null

    fun hapusPesan() {
        _pesan.value = null
    }

    fun muatDaftar() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanGagalMuat = null) }
            if (_uiState.value.daftarPeriode.isEmpty()) {
                when (val hasilPeriode = masterRepository.ambilDaftarPeriode()) {
                    is HasilApi.Sukses -> {
                        val aktif = hasilPeriode.data.firstOrNull { it.aktif }
                            ?: hasilPeriode.data.firstOrNull()
                        _uiState.update { state ->
                            state.copy(
                                daftarPeriode = hasilPeriode.data,
                                periodeTerpilih = state.periodeTerpilih ?: aktif?.periode_id
                            )
                        }
                    }

                    else -> Unit
                }
            }
            val state = _uiState.value
            when (
                val hasil = jadwalRepository.ambilDaftar(
                    q = state.kueri.trim(),
                    periodeId = state.periodeTerpilih
                )
            ) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            daftarJadwal = kelompokkanJadwal(hasil.data),
                            sedangMemuat = false,
                            pesanGagalMuat = null
                        )
                    }
                }

                is HasilApi.Gagal -> {
                    val pesanError = if (hasil.kode == 401) {
                        null
                    } else {
                        hasil.pesan.ifBlank { konteks.getString(R.string.pesan_kesalahan_umum) }
                    }
                    _uiState.update {
                        it.copy(sedangMemuat = false, pesanGagalMuat = pesanError)
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update {
                        it.copy(
                            sedangMemuat = false,
                            pesanGagalMuat = konteks.getString(R.string.pesan_tidak_terhubung)
                        )
                    }
                }
            }
        }
    }

    fun pilihPeriode(periodeId: String) {
        if (_uiState.value.periodeTerpilih == periodeId) return
        _uiState.update { it.copy(periodeTerpilih = periodeId) }
        muatDaftar()
    }

    fun ubahKueri(nilai: String) {
        _uiState.update { it.copy(kueri = nilai) }
        jobCari?.cancel()
        jobCari = viewModelScope.launch {
            delay(500L)
            muatDaftar()
        }
    }

    fun mintaHapus(jadwal: JadwalPenggunaItem) {
        val adaBelumSetahun = jadwal.daftarCreatedAt.any {
            it.isNotBlank() && !Validasi.sudahBerusiaDuaBelasBulan(it)
        }
        if (adaBelumSetahun) {
            _pesan.value = konteks.getString(R.string.pesan_retensi_jadwal_12_bulan)
            return
        }
        _uiState.update { it.copy(targetHapus = jadwal) }
    }

    fun batalHapus() {
        if (!_uiState.value.sedangMenghapus) {
            _uiState.update { it.copy(targetHapus = null) }
        }
    }

    fun konfirmasiHapus() {
        val target = _uiState.value.targetHapus ?: return
        if (_uiState.value.sedangMenghapus) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            var pesanTerakhir = ""
            var pesan404Terakhir = ""

            for (hari in target.daftarHari) {
                when (
                    val hasil = jadwalRepository.hapus(
                        uname = target.uname,
                        hari = hari,
                        kodeMk = target.kodeMk,
                        periodeId = target.periodeId
                    )
                ) {
                    is HasilApi.Sukses -> {
                        if (hasil.pesan.isNotBlank()) pesanTerakhir = hasil.pesan
                    }

                    is HasilApi.Gagal -> {
                        if (hasil.kode == 401) {
                            _uiState.update {
                                it.copy(targetHapus = null, sedangMenghapus = false)
                            }
                            return@launch
                        }
                        if (hasil.kode == 404) {
                            if (hasil.pesan.isNotBlank()) pesan404Terakhir = hasil.pesan
                        } else {
                            _uiState.update {
                                it.copy(targetHapus = null, sedangMenghapus = false)
                            }
                            _pesan.value = hasil.pesan.ifBlank {
                                konteks.getString(R.string.pesan_kesalahan_umum)
                            }
                            muatDaftar()
                            return@launch
                        }
                    }

                    HasilApi.TidakTerhubung -> {
                        _uiState.update {
                            it.copy(targetHapus = null, sedangMenghapus = false)
                        }
                        _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                        muatDaftar()
                        return@launch
                    }
                }
            }

            _uiState.update { it.copy(targetHapus = null, sedangMenghapus = false) }
            val pesanTampil = pesanTerakhir.ifBlank { pesan404Terakhir }
            if (pesanTampil.isNotBlank()) _pesan.value = pesanTampil
            muatDaftar()
        }
    }

    private fun kelompokkanJadwal(daftar: List<JadwalModel>): List<JadwalPenggunaItem> =
        daftar.groupBy { Triple(it.uname, it.kode_mk, it.periode_id) }
            .values
            .map { baris ->
                val contoh = baris.first()
                val daftarHariUrut = baris.map { it.hari }
                    .distinct()
                    .sortedBy { hari ->
                        val indeks = urutanHari.indexOf(hari)
                        if (indeks >= 0) indeks else Int.MAX_VALUE
                    }
                val labelPeriode = if (contoh.tahun_ajaran.isNotBlank() && contoh.semester.isNotBlank()) {
                    konteks.getString(R.string.format_periode, contoh.semester, contoh.tahun_ajaran)
                } else {
                    contoh.periode_id
                }
                JadwalPenggunaItem(
                    uname = contoh.uname,
                    nama = contoh.nama,
                    jenis = contoh.jenis,
                    status = contoh.status,
                    kodeMk = contoh.kode_mk,
                    namaMatakuliah = contoh.nama_matakuliah,
                    periodeId = contoh.periode_id,
                    labelPeriode = labelPeriode,
                    daftarHari = daftarHariUrut,
                    daftarCreatedAt = baris.map { it.created_at }
                )
            }
            .sortedWith(compareBy({ it.nama.lowercase() }, { it.namaMatakuliah.lowercase() }))
}
