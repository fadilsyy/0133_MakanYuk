package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.RingkasanModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.JadwalRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FilterPengambilan {
    SEMUA,
    BELUM_AMBIL,
    SUDAH_AMBIL
}

data class PengambilanHariIniUiState(
    val ringkasan: RingkasanModel? = null,
    val filter: FilterPengambilan = FilterPengambilan.SEMUA,
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null
)

class PengambilanHariIniViewModel(
    private val jadwalRepository: JadwalRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(PengambilanHariIniUiState())
    val uiState: StateFlow<PengambilanHariIniUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    fun muatData() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanGagalMuat = null) }
            when (val hasil = jadwalRepository.ambilRingkasan()) {
                is HasilApi.Sukses -> {
                    val ringkasanUrut = hasil.data.copy(
                        daftar_penerima = urutkanPenerimaHariIni(hasil.data.daftar_penerima)
                    )
                    _uiState.update {
                        it.copy(
                            ringkasan = ringkasanUrut,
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

    fun pilihFilter(filter: FilterPengambilan) {
        _uiState.update { it.copy(filter = filter) }
    }
}
