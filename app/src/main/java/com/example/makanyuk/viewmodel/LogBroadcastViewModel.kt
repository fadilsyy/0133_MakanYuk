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
                    _uiState.update {
                        it.copy(
                            daftarLog = hasil.data,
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

    fun pilihFilter(filter: FilterLogBroadcast) {
        if (_uiState.value.filterTerpilih == filter) return
        _uiState.update { it.copy(filterTerpilih = filter) }
        muatDaftar()
    }

    fun mintaHapus(log: LogBroadcastModel) {
        if (!log.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_retensi_log_12_bulan)
            return
        }
        _uiState.update { it.copy(targetHapus = log) }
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
            when (val hasil = logRepository.hapus(target.id_log)) {
                is HasilApi.Sukses -> {
                    _uiState.update { it.copy(targetHapus = null, sedangMenghapus = false) }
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
}
