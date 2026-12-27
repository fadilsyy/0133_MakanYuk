package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.QrRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HasilScanQr(
    val berhasil: Boolean,
    val pesan: String,
    val pengambilanId: String? = null,
    val waktuAmbil: String? = null
)

data class ScanQrUiState(
    val sedangMemproses: Boolean = false,
    val hasilScan: HasilScanQr? = null,
    val senterAktif: Boolean = false,
    val adaSenter: Boolean = false
)

class ScanQrViewModel(
    private val qrRepository: QrRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(ScanQrUiState())
    val uiState: StateFlow<ScanQrUiState> = _uiState.asStateFlow()

    fun prosesHasilQr(kodeQr: String) {
        val state = _uiState.value
        if (kodeQr.isBlank() || state.sedangMemproses || state.hasilScan != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemproses = true) }
            when (val hasil = qrRepository.scanQr(kodeQr.trim())) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            sedangMemproses = false,
                            hasilScan = HasilScanQr(
                                berhasil = true,
                                pesan = hasil.pesan.ifBlank {
                                    konteks.getString(R.string.pesan_scan_berhasil_default)
                                },
                                pengambilanId = hasil.data.pengambilan_id.ifBlank { null },
                                waktuAmbil = hasil.data.waktu_ambil.ifBlank { null }
                            )
                        )
                    }
                }

                is HasilApi.Gagal -> {
                    if (hasil.kode == 401) {
                        _uiState.update { it.copy(sedangMemproses = false) }
                    } else {
                        _uiState.update {
                            it.copy(
                                sedangMemproses = false,
                                hasilScan = HasilScanQr(
                                    berhasil = false,
                                    pesan = hasil.pesan.ifBlank {
                                        konteks.getString(R.string.pesan_kesalahan_umum)
                                    }
                                )
                            )
                        }
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update {
                        it.copy(
                            sedangMemproses = false,
                            hasilScan = HasilScanQr(
                                berhasil = false,
                                pesan = konteks.getString(R.string.pesan_tidak_terhubung)
                            )
                        )
                    }
                }
            }
        }
    }

    fun resetScan() {
        _uiState.update { it.copy(hasilScan = null, sedangMemproses = false) }
    }

    fun ubahStatusSenter(aktif: Boolean) {
        _uiState.update { it.copy(senterAktif = aktif && it.adaSenter) }
    }

    fun aturKetersediaanSenter(tersedia: Boolean) {
        _uiState.update {
            it.copy(
                adaSenter = tersedia,
                senterAktif = if (tersedia) it.senterAktif else false
            )
        }
    }
}
