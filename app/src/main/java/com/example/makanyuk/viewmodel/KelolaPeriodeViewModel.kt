package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.PeriodeModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.MasterRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KelolaPeriodeUiState(
    val daftar: List<PeriodeModel> = emptyList(),
    val kueri: String = "",
    val idTerpilih: Set<String> = emptySet(),
    val konfirmasiHapusBanyak: Boolean = false,
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val targetHapus: PeriodeModel? = null,
    val sedangMenghapus: Boolean = false,
    val targetAktifkan: PeriodeModel? = null,
    val sedangMengaktifkan: Boolean = false
)

class KelolaPeriodeViewModel(
    private val masterRepository: MasterRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(KelolaPeriodeUiState())
    val uiState: StateFlow<KelolaPeriodeUiState> = _uiState.asStateFlow()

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
            when (val hasil = masterRepository.ambilDaftarPeriode(_uiState.value.kueri.trim())) {
                is HasilApi.Sukses -> {
                    val daftarUrut = hasil.data.sortedByDescending { it.aktif }
                    val idSah = daftarUrut.filter { it.boleh_hapus }.map { it.periode_id }.toSet()
                    _uiState.update {
                        it.copy(
                            daftar = daftarUrut,
                            idTerpilih = it.idTerpilih intersect idSah,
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
        _uiState.update { it.copy(kueri = nilai, idTerpilih = emptySet()) }
        jobCari?.cancel()
        if (nilai.isBlank()) {
            muatDaftar()
            return
        }
        jobCari = viewModelScope.launch {
            delay(500L)
            muatDaftar()
        }
    }

    fun mulaiPilih(item: PeriodeModel) {
        if (_uiState.value.sedangMenghapus) return
        if (!item.boleh_hapus) {
            _pesan.value = konteks.getString(
                if (item.aktif) {
                    R.string.pesan_tidak_dapat_dihapus_periode_aktif
                } else {
                    R.string.pesan_tidak_dapat_dihapus_periode
                }
            )
            return
        }
        _uiState.update { it.copy(idTerpilih = setOf(item.periode_id)) }
    }

    fun togglePilih(item: PeriodeModel) {
        if (_uiState.value.sedangMenghapus) return
        if (!item.boleh_hapus) {
            _pesan.value = konteks.getString(
                if (item.aktif) {
                    R.string.pesan_tidak_dapat_dihapus_periode_aktif
                } else {
                    R.string.pesan_tidak_dapat_dihapus_periode
                }
            )
            return
        }
        _uiState.update { state ->
            val baru = if (item.periode_id in state.idTerpilih) {
                state.idTerpilih - item.periode_id
            } else {
                state.idTerpilih + item.periode_id
            }
            state.copy(idTerpilih = baru)
        }
    }

    fun togglePilihSemua() {
        val state = _uiState.value
        if (state.sedangMenghapus) return
        val semuaBolehHapus = state.daftar.filter { it.boleh_hapus }.map { it.periode_id }.toSet()
        if (semuaBolehHapus.isEmpty()) return
        _uiState.update {
            it.copy(
                idTerpilih = if (it.idTerpilih.containsAll(semuaBolehHapus)) {
                    emptySet()
                } else {
                    semuaBolehHapus
                }
            )
        }
    }

    fun keluarModePilih() {
        if (!_uiState.value.sedangMenghapus) {
            _uiState.update { it.copy(idTerpilih = emptySet()) }
        }
    }

    fun mintaHapus(item: PeriodeModel) {
        if (!item.boleh_hapus) {
            _pesan.value = konteks.getString(
                if (item.aktif) {
                    R.string.pesan_tidak_dapat_dihapus_periode_aktif
                } else {
                    R.string.pesan_tidak_dapat_dihapus_periode
                }
            )
            return
        }
        _uiState.update { it.copy(targetHapus = item) }
    }

    fun mintaAktifkan(item: PeriodeModel) {
        if (item.aktif || _uiState.value.sedangMengaktifkan) return
        _uiState.update { it.copy(targetAktifkan = item) }
    }

    fun batalAktifkan() {
        if (!_uiState.value.sedangMengaktifkan) {
            _uiState.update { it.copy(targetAktifkan = null) }
        }
    }

    fun konfirmasiAktifkan() {
        val target = _uiState.value.targetAktifkan ?: return
        if (_uiState.value.sedangMengaktifkan) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengaktifkan = true) }
            when (val hasil = masterRepository.aktifkanPeriode(target.periode_id)) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            targetAktifkan = null,
                            sedangMengaktifkan = false,
                            idTerpilih = emptySet()
                        )
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                    muatDaftar()
                }

                is HasilApi.Gagal -> {
                    _uiState.update { it.copy(targetAktifkan = null, sedangMengaktifkan = false) }
                    if (hasil.kode != 401) {
                        _pesan.value = hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_kesalahan_umum)
                        }
                        if (hasil.kode == 404) muatDaftar()
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(targetAktifkan = null, sedangMengaktifkan = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
        }
    }

    fun mintaHapusBanyak() {
        val state = _uiState.value
        val idSah = state.daftar.filter { it.boleh_hapus }.map { it.periode_id }.toSet()
        val terpilihSah = state.idTerpilih intersect idSah
        if (terpilihSah.isEmpty()) return
        _uiState.update {
            it.copy(idTerpilih = terpilihSah, konfirmasiHapusBanyak = true)
        }
    }

    fun batalHapus() {
        if (!_uiState.value.sedangMenghapus) {
            _uiState.update { it.copy(targetHapus = null, konfirmasiHapusBanyak = false) }
        }
    }

    fun konfirmasiHapus() {
        val target = _uiState.value.targetHapus ?: return
        if (_uiState.value.sedangMenghapus) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            when (val hasil = masterRepository.hapusPeriode(target.periode_id)) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            targetHapus = null,
                            idTerpilih = it.idTerpilih - target.periode_id,
                            sedangMenghapus = false
                        )
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                    muatDaftar()
                }

                is HasilApi.Gagal -> {
                    _uiState.update { it.copy(targetHapus = null, sedangMenghapus = false) }
                    if (hasil.kode != 401) {
                        _pesan.value = hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_kesalahan_umum)
                        }
                        if (hasil.kode == 404 || hasil.kode == 422) muatDaftar()
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(targetHapus = null, sedangMenghapus = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
        }
    }

    fun konfirmasiHapusBanyak() {
        val state = _uiState.value
        val daftarId = state.idTerpilih.toList()
        if (daftarId.isEmpty() || state.sedangMenghapus) {
            _uiState.update { it.copy(konfirmasiHapusBanyak = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            when (val hasil = masterRepository.hapusBanyakPeriode(daftarId)) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            idTerpilih = emptySet(),
                            konfirmasiHapusBanyak = false,
                            sedangMenghapus = false
                        )
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                    muatDaftar()
                }

                is HasilApi.Gagal -> {
                    _uiState.update {
                        it.copy(konfirmasiHapusBanyak = false, sedangMenghapus = false)
                    }
                    if (hasil.kode != 401) {
                        _pesan.value = hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_kesalahan_umum)
                        }
                        if (hasil.kode == 404 || hasil.kode == 422) muatDaftar()
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update {
                        it.copy(konfirmasiHapusBanyak = false, sedangMenghapus = false)
                    }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
        }
    }
}
