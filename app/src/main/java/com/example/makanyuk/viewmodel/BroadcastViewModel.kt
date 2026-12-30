package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.StatusBroadcastModel
import com.example.makanyuk.repositori.BroadcastRepository
import com.example.makanyuk.repositori.HasilApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BroadcastUiState(
    val status: StatusBroadcastModel? = null,
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val sedangMengirim: Boolean = false
)

class BroadcastViewModel(
    private val broadcastRepository: BroadcastRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(BroadcastUiState())
    val uiState: StateFlow<BroadcastUiState> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private var jobMuat: Job? = null

    fun hapusPesan() {
        _pesan.value = null
    }

    fun muatStatus() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanGagalMuat = null) }
            when (val hasil = broadcastRepository.ambilStatus()) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            status = hasil.data,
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

    fun kirimBroadcast(onSelesai: () -> Unit = {}) {
        if (_uiState.value.sedangMengirim) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true) }
            when (val hasil = broadcastRepository.kirimBroadcast()) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(status = hasil.data, sedangMengirim = false)
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                }

                is HasilApi.Gagal -> {
                    _uiState.update { it.copy(sedangMengirim = false) }
                    if (hasil.kode != 401) {
                        _pesan.value = hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_kesalahan_umum)
                        }
                    }
                    if (hasil.kode == 409 || hasil.kode == 422) {
                        muatStatus()
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(sedangMengirim = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
            onSelesai()
        }
    }
}
