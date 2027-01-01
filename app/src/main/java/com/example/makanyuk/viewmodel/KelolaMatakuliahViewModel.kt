package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.MatakuliahModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.MasterRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KelolaMatakuliahUiState(
    val daftar: List<MatakuliahModel> = emptyList(),
    val kueri: String = "",
    val idTerpilih: Set<String> = emptySet(),
    val konfirmasiHapusBanyak: Boolean = false,
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val targetHapus: MatakuliahModel? = null,
    val sedangMenghapus: Boolean = false
)

class KelolaMatakuliahViewModel(
    private val masterRepository: MasterRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(KelolaMatakuliahUiState())
    val uiState: StateFlow<KelolaMatakuliahUiState> = _uiState.asStateFlow()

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
            when (val hasil = masterRepository.ambilDaftarMatakuliah(_uiState.value.kueri.trim())) {
                is HasilApi.Sukses -> {
                    val daftarUrut = hasil.data.urutkanMatakuliah(
                        kode = { it.kode_mk },
                        nama = { it.nama_matakuliah }
                    )
                    val idSah = daftarUrut.filter { it.boleh_hapus }.map { it.kode_mk }.toSet()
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

    fun mulaiPilih(item: MatakuliahModel) {
        if (_uiState.value.sedangMenghapus) return
        if (!item.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_tidak_dapat_dihapus_matakuliah)
            return
        }
        _uiState.update { it.copy(idTerpilih = setOf(item.kode_mk)) }
    }

    fun togglePilih(item: MatakuliahModel) {
        if (_uiState.value.sedangMenghapus) return
        if (!item.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_tidak_dapat_dihapus_matakuliah)
            return
        }
        _uiState.update { state ->
            val baru = if (item.kode_mk in state.idTerpilih) {
                state.idTerpilih - item.kode_mk
            } else {
                state.idTerpilih + item.kode_mk
            }
            state.copy(idTerpilih = baru)
        }
    }

    fun togglePilihSemua() {
        val state = _uiState.value
        if (state.sedangMenghapus) return
        val semuaBolehHapus = state.daftar.filter { it.boleh_hapus }.map { it.kode_mk }.toSet()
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

    fun mintaHapus(item: MatakuliahModel) {
        if (!item.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_tidak_dapat_dihapus_matakuliah)
            return
        }
        _uiState.update { it.copy(targetHapus = item) }
    }

    fun mintaHapusBanyak() {
        val state = _uiState.value
        val idSah = state.daftar.filter { it.boleh_hapus }.map { it.kode_mk }.toSet()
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
            when (val hasil = masterRepository.hapusMatakuliah(target.kode_mk)) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            targetHapus = null,
                            idTerpilih = it.idTerpilih - target.kode_mk,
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
        val daftarKode = state.idTerpilih.toList()
        if (daftarKode.isEmpty() || state.sedangMenghapus) {
            _uiState.update { it.copy(konfirmasiHapusBanyak = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            when (val hasil = masterRepository.hapusBanyakMatakuliah(daftarKode)) {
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

private val POLA_KODE_MK = Regex("^([A-Za-z]+)[^A-Za-z0-9]*(\\d)")

internal fun <T> List<T>.urutkanMatakuliah(
    kode: (T) -> String,
    nama: (T) -> String
): List<T> = sortedWith(
    compareBy<T>(
        { if (kode(it).trim().startsWith("MKWU", ignoreCase = true)) 1 else 0 },
        {
            val bersih = kode(it).trim().uppercase()
            if (bersih.startsWith("MKWU")) "MKWU"
            else POLA_KODE_MK.find(bersih)?.groupValues?.get(1) ?: bersih
        },
        {
            val bersih = kode(it).trim().uppercase()
            if (bersih.startsWith("MKWU")) 0
            else POLA_KODE_MK.find(bersih)?.groupValues?.get(2)?.toIntOrNull() ?: Int.MAX_VALUE
        },
        { nama(it).trim().lowercase() },
        { kode(it).trim().lowercase() }
    )
)
