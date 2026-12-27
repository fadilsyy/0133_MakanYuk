package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.JadwalModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.JadwalRepository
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
    val kodeMk: String,
    val namaMatakuliah: String,
    val daftarHari: List<String>
)

data class KelolaJadwalUiState(
    val daftarJadwal: List<JadwalPenggunaItem> = emptyList(),
    val kueri: String = "",
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val targetHapus: JadwalPenggunaItem? = null,
    val sedangMenghapus: Boolean = false
)

class KelolaJadwalViewModel(
    private val jadwalRepository: JadwalRepository,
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
            when (val hasil = jadwalRepository.ambilDaftar(_uiState.value.kueri.trim())) {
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

    fun ubahKueri(nilai: String) {
        _uiState.update { it.copy(kueri = nilai) }
        jobCari?.cancel()
        jobCari = viewModelScope.launch {
            delay(500L)
            muatDaftar()
        }
    }

    fun mintaHapus(jadwal: JadwalPenggunaItem) {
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
                when (val hasil = jadwalRepository.hapus(target.uname, hari, target.kodeMk)) {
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
        daftar.groupBy { it.uname to it.kode_mk }
            .values
            .map { baris ->
                val contoh = baris.first()
                val daftarHariUrut = baris.map { it.hari }
                    .distinct()
                    .sortedBy { hari ->
                        val indeks = urutanHari.indexOf(hari)
                        if (indeks >= 0) indeks else Int.MAX_VALUE
                    }
                JadwalPenggunaItem(
                    uname = contoh.uname,
                    nama = contoh.nama,
                    jenis = contoh.jenis,
                    kodeMk = contoh.kode_mk,
                    namaMatakuliah = contoh.nama_matakuliah,
                    daftarHari = daftarHariUrut
                )
            }
            .sortedWith(compareBy({ it.nama.lowercase() }, { it.namaMatakuliah.lowercase() }))
}
