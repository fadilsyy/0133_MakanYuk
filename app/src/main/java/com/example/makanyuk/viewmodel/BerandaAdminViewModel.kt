package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.RingkasanModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.JadwalRepository
import com.example.makanyuk.repositori.SesiRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BerandaAdminUiState(
    val nama: String = "",
    val ringkasan: RingkasanModel? = null,
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null
)

class BerandaAdminViewModel(
    private val jadwalRepository: JadwalRepository,
    private val sesiRepository: SesiRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(BerandaAdminUiState())
    val uiState: StateFlow<BerandaAdminUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    init {
        viewModelScope.launch {
            sesiRepository.sesi.collect { sesi ->
                _uiState.update { it.copy(nama = sesi?.nama.orEmpty()) }
            }
        }
    }

    fun muatRingkasan() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanGagalMuat = null) }
            when (val hasil = jadwalRepository.ambilRingkasan()) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            ringkasan = hasil.data,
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
}
