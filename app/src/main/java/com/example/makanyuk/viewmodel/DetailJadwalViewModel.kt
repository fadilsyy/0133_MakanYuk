package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.DetailJadwalModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.JadwalRepository
import com.example.makanyuk.uicontroller.route.DestinasiDetailJadwal
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailJadwalMkItem(
    val kodeMk: String,
    val namaMatakuliah: String
)

data class DetailJadwalUiState(
    val detail: DetailJadwalModel? = null,
    val daftarMk: List<DetailJadwalMkItem> = emptyList(),
    val daftarHariGabungan: List<String> = emptyList(),
    val daftarPenugasanId: List<String> = emptyList(),
    val labelPeriode: String = "",
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val konfirmasiHapus: Boolean = false,
    val sedangMenghapus: Boolean = false
)

class DetailJadwalViewModel(
    savedStateHandle: SavedStateHandle,
    private val jadwalRepository: JadwalRepository,
    private val konteks: Context
) : ViewModel() {
    private val urutanHari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
    private val uname: String = savedStateHandle.get<String>(DestinasiDetailJadwal.ARG_UNAME).orEmpty()
    private val periodeId: String =
        savedStateHandle.get<String>(DestinasiDetailJadwal.ARG_PERIODE_ID).orEmpty()

    private val _uiState = MutableStateFlow(DetailJadwalUiState())
    val uiState: StateFlow<DetailJadwalUiState> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private val _pesanKembali = MutableStateFlow<String?>(null)
    val pesanKembali: StateFlow<String?> = _pesanKembali.asStateFlow()

    private var jobMuat: Job? = null

    fun hapusPesan() {
        _pesan.value = null
    }

    fun hapusPesanKembali() {
        _pesanKembali.value = null
    }

    fun muatDetail() {
        if (uname.isBlank() || periodeId.isBlank()) {
            _pesanKembali.value = konteks.getString(R.string.pesan_data_tidak_ditemukan)
            return
        }
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanGagalMuat = null) }
            when (val hasil = jadwalRepository.ambilDetail(uname, periodeId)) {
                is HasilApi.Sukses -> {
                    val detail = hasil.data
                    if (detail.daftar_jadwal.isEmpty()) {
                        _uiState.update { it.copy(sedangMemuat = false) }
                        _pesanKembali.value = konteks.getString(R.string.pesan_data_tidak_ditemukan)
                        return@launch
                    }

                    val daftarMk = detail.daftar_jadwal
                        .distinctBy { it.kode_mk }
                        .map { item ->
                            DetailJadwalMkItem(
                                kodeMk = item.kode_mk,
                                namaMatakuliah = item.nama_matakuliah
                            )
                        }
                        .urutkanMatakuliah(
                            kode = { it.kodeMk },
                            nama = { it.namaMatakuliah.ifBlank { it.kodeMk } }
                        )

                    val hariGabungan = urutkanHari(detail.daftar_jadwal.map { it.hari })
                    val daftarPenugasanId = detail.daftar_jadwal
                        .map { it.penugasan_id }
                        .filter { it.isNotBlank() }
                        .distinct()
                    val labelPeriode =
                        if (detail.semester.isNotBlank() && detail.tahun_ajaran.isNotBlank()) {
                            konteks.getString(
                                R.string.format_periode,
                                detail.semester,
                                detail.tahun_ajaran
                            )
                        } else {
                            detail.periode_id
                        }

                    _uiState.update {
                        it.copy(
                            detail = detail,
                            daftarMk = daftarMk,
                            daftarHariGabungan = hariGabungan,
                            daftarPenugasanId = daftarPenugasanId,
                            labelPeriode = labelPeriode,
                            sedangMemuat = false,
                            pesanGagalMuat = null
                        )
                    }
                }

                is HasilApi.Gagal -> {
                    when (hasil.kode) {
                        401 -> _uiState.update { it.copy(sedangMemuat = false) }
                        404 -> {
                            _uiState.update { it.copy(sedangMemuat = false) }
                            _pesanKembali.value = hasil.pesan.ifBlank {
                                konteks.getString(R.string.pesan_data_tidak_ditemukan)
                            }
                        }

                        else -> {
                            _uiState.update {
                                it.copy(
                                    sedangMemuat = false,
                                    pesanGagalMuat = hasil.pesan.ifBlank {
                                        konteks.getString(R.string.pesan_kesalahan_umum)
                                    }
                                )
                            }
                        }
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

    fun mintaHapus() {
        val detail = _uiState.value.detail ?: return
        if (!detail.boleh_hapus_semua) {
            _pesan.value = konteks.getString(R.string.pesan_retensi_jadwal_12_bulan)
            return
        }
        _uiState.update { it.copy(konfirmasiHapus = true) }
    }

    fun batalHapus() {
        if (!_uiState.value.sedangMenghapus) {
            _uiState.update { it.copy(konfirmasiHapus = false) }
        }
    }

    fun konfirmasiHapus() {
        val state = _uiState.value
        val daftarId = state.daftarPenugasanId
        if (daftarId.isEmpty() || state.sedangMenghapus) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            when (val hasil = jadwalRepository.hapusBanyak(daftarId)) {
                is HasilApi.Sukses -> {
                    _uiState.update { it.copy(konfirmasiHapus = false, sedangMenghapus = false) }
                    _pesanKembali.value = hasil.pesan.ifBlank {
                        konteks.getString(R.string.aksi_hapus)
                    }
                }

                is HasilApi.Gagal -> {
                    _uiState.update { it.copy(konfirmasiHapus = false, sedangMenghapus = false) }
                    when (hasil.kode) {
                        401 -> Unit
                        404 -> {
                            _pesanKembali.value = hasil.pesan.ifBlank {
                                konteks.getString(R.string.pesan_data_tidak_ditemukan)
                            }
                        }

                        else -> {
                            _pesan.value = hasil.pesan.ifBlank {
                                konteks.getString(R.string.pesan_kesalahan_umum)
                            }
                            if (hasil.kode == 422) muatDetail()
                        }
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(konfirmasiHapus = false, sedangMenghapus = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
        }
    }

    private fun urutkanHari(daftarHari: List<String>): List<String> =
        daftarHari.distinct().sortedBy { hari ->
            val indeks = urutanHari.indexOf(hari)
            if (indeks >= 0) indeks else Int.MAX_VALUE
        }
}
