package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.SayaModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.SayaRepository
import com.example.makanyuk.repositori.SesiRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BerandaPenggunaUiState(
    val namaSesi: String = "",
    val saya: SayaModel? = null,
    val sedangMemuat: Boolean = true,
    val sedangSegarkan: Boolean = false,
    val pesanGagalMuat: String? = null
)

class BerandaPenggunaViewModel(
    private val sayaRepository: SayaRepository,
    private val sesiRepository: SesiRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(BerandaPenggunaUiState())
    val uiState: StateFlow<BerandaPenggunaUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    init {
        viewModelScope.launch {
            sesiRepository.sesi.collect { sesi ->
                _uiState.update { it.copy(namaSesi = sesi?.nama.orEmpty()) }
            }
        }
    }

    fun muatData(tarikSegar: Boolean = false) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangMemuat = it.saya == null,
                    sedangSegarkan = tarikSegar,
                    pesanGagalMuat = null
                )
            }
            when (val hasil = sayaRepository.ambilSaya()) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            saya = hasil.data,
                            sedangMemuat = false,
                            sedangSegarkan = false,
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
                        it.copy(
                            sedangMemuat = false,
                            sedangSegarkan = false,
                            pesanGagalMuat = pesanError
                        )
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update {
                        it.copy(
                            sedangMemuat = false,
                            sedangSegarkan = false,
                            pesanGagalMuat = konteks.getString(R.string.pesan_tidak_terhubung)
                        )
                    }
                }
            }
        }
    }
}
