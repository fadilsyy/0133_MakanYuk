package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.QrHarianModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.QrRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QrHarianUiState(
    val qrHarian: QrHarianModel? = null,
    val sedangMemuat: Boolean = true,
    val tidakTersedia: Boolean = false,
    val pesanTidakTersedia: String? = null,
    val pesanGagalMuat: String? = null
)

class QrHarianViewModel(
    private val qrRepository: QrRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(QrHarianUiState())
    val uiState: StateFlow<QrHarianUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    fun muatQrHarian() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangMemuat = true,
                    tidakTersedia = false,
                    pesanTidakTersedia = null,
                    pesanGagalMuat = null
                )
            }
            when (val hasil = qrRepository.ambilQrHarian()) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            qrHarian = hasil.data,
                            sedangMemuat = false,
                            tidakTersedia = false,
                            pesanTidakTersedia = null,
                            pesanGagalMuat = null
                        )
                    }
                }

                is HasilApi.Gagal -> {
                    when (hasil.kode) {
                        404 -> {
                            _uiState.update {
                                it.copy(
                                    qrHarian = null,
                                    sedangMemuat = false,
                                    tidakTersedia = true,
                                    pesanTidakTersedia = hasil.pesan.ifBlank {
                                        konteks.getString(R.string.pesan_qr_tidak_tersedia_keterangan)
                                    },
                                    pesanGagalMuat = null
                                )
                            }
                        }

                        401 -> {
                            _uiState.update {
                                it.copy(sedangMemuat = false, pesanGagalMuat = null)
                            }
                        }

                        else -> {
                            _uiState.update {
                                it.copy(
                                    sedangMemuat = false,
                                    tidakTersedia = false,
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
                            tidakTersedia = false,
                            pesanGagalMuat = konteks.getString(R.string.pesan_tidak_terhubung)
                        )
                    }
                }
            }
        }
    }
}
