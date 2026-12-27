package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.LogBroadcastModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.LogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FilterLogBroadcast(val nilaiQuery: String?) {
    SEMUA(null),
    SATU_BULAN("1"),
    TIGA_BULAN("3"),
    ENAM_BULAN("6"),
    DUA_BELAS_BULAN("12"),
    LEBIH_DUA_BELAS_BULAN("lebih_12")
}

data class LogBroadcastUiState(
    val daftarLog: List<LogBroadcastModel> = emptyList(),
    val kueri: String = "",
    val filterTerpilih: FilterLogBroadcast = FilterLogBroadcast.SEMUA,
    val idTerpilih: Set<Int> = emptySet(),
    val konfirmasiHapusBanyak: Boolean = false,
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val targetHapus: LogBroadcastModel? = null,
    val sedangMenghapus: Boolean = false
)

class LogBroadcastViewModel(
    private val logRepository: LogRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(LogBroadcastUiState())
    val uiState: StateFlow<LogBroadcastUiState> = _uiState.asStateFlow()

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
            val state = _uiState.value
            _uiState.update { it.copy(sedangMemuat = true, pesanGagalMuat = null) }
            when (
                val hasil = logRepository.ambilDaftar(
                    bulan = state.filterTerpilih.nilaiQuery,
                    q = state.kueri.trim()
                )
            ) {
                is HasilApi.Sukses -> {
                    val idSah = hasil.data.filter { it.boleh_hapus }.map { it.id_log }.toSet()
                    _uiState.update {
                        it.copy(
                            daftarLog = hasil.data,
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
        jobCari = viewModelScope.launch {
            delay(500L)
            muatDaftar()
        }
    }

    fun pilihFilter(filter: FilterLogBroadcast) {
        if (_uiState.value.filterTerpilih == filter) return
        _uiState.update { it.copy(filterTerpilih = filter, idTerpilih = emptySet()) }
        muatDaftar()
    }

    fun togglePilihLog(log: LogBroadcastModel) {
        if (_uiState.value.sedangMenghapus) return
        if (!log.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_retensi_log_12_bulan)
            return
        }
        _uiState.update { state ->
            val baru = if (log.id_log in state.idTerpilih) {
                state.idTerpilih - log.id_log
            } else {
                state.idTerpilih + log.id_log
            }
            state.copy(idTerpilih = baru)
        }
    }

    fun togglePilihSemua() {
        val state = _uiState.value
        if (state.sedangMenghapus) return
        val semuaBolehHapus = state.daftarLog.filter { it.boleh_hapus }.map { it.id_log }.toSet()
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

    fun mintaHapus(log: LogBroadcastModel) {
        if (!log.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_retensi_log_12_bulan)
            return
        }
        _uiState.update { it.copy(targetHapus = log) }
    }

    fun mintaHapusBanyak() {
        val state = _uiState.value
        val idSah = state.daftarLog.filter { it.boleh_hapus }.map { it.id_log }.toSet()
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
            when (val hasil = logRepository.hapus(target.id_log)) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            targetHapus = null,
                            idTerpilih = it.idTerpilih - target.id_log,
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
                        if (hasil.kode == 404) muatDaftar()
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
            when (val hasil = logRepository.hapusBanyak(daftarId)) {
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
