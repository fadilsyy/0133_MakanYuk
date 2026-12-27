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

data class InformasiUiState(
    val saya: SayaModel? = null,
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val passwordLama: String = "",
    val passwordBaru: String = "",
    val kesalahanField: Map<String, String> = emptyMap(),
    val tampilDialogKonfirmasi: Boolean = false,
    val sedangMenyimpan: Boolean = false
)

class InformasiViewModel(
    private val sayaRepository: SayaRepository,
    private val sesiRepository: SesiRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(InformasiUiState())
    val uiState: StateFlow<InformasiUiState> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private var jobMuat: Job? = null

    fun hapusPesan() {
        _pesan.value = null
    }

    fun muatData() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanGagalMuat = null) }
            when (val hasil = sayaRepository.ambilSaya()) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            saya = hasil.data,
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

    fun ubahPasswordLama(nilai: String) {
        _uiState.update {
            it.copy(passwordLama = nilai, kesalahanField = it.kesalahanField - "password_lama")
        }
    }

    fun ubahPasswordBaru(nilai: String) {
        _uiState.update {
            it.copy(passwordBaru = nilai, kesalahanField = it.kesalahanField - "password_baru")
        }
    }

    fun mintaGantiPassword() {
        val state = _uiState.value
        if (state.sedangMenyimpan) return

        val errorLokal = buildMap {
            Validasi.passwordLama(state.passwordLama, konteks)?.let { put("password_lama", it) }
            Validasi.passwordBaru(state.passwordBaru, konteks)?.let { put("password_baru", it) }
        }
        if (errorLokal.isNotEmpty()) {
            _uiState.update { it.copy(kesalahanField = errorLokal) }
            return
        }

        _uiState.update { it.copy(kesalahanField = emptyMap(), tampilDialogKonfirmasi = true) }
    }

    fun batalGantiPassword() {
        if (!_uiState.value.sedangMenyimpan) {
            _uiState.update { it.copy(tampilDialogKonfirmasi = false) }
        }
    }

    fun konfirmasiGantiPassword() {
        val state = _uiState.value
        if (state.sedangMenyimpan) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangMenyimpan = true,
                    tampilDialogKonfirmasi = false,
                    kesalahanField = emptyMap()
                )
            }
            when (
                val hasil = sayaRepository.gantiPassword(
                    passwordLama = state.passwordLama,
                    passwordBaru = state.passwordBaru
                )
            ) {
                is HasilApi.Sukses -> {
                    sesiRepository.perbaruiToken(
                        accessToken = hasil.data.access_token,
                        refreshToken = hasil.data.refresh_token
                    )
                    _uiState.update {
                        it.copy(
                            passwordLama = "",
                            passwordBaru = "",
                            sedangMenyimpan = false
                        )
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                }

                is HasilApi.Gagal -> tanganiGagal(hasil)

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(sedangMenyimpan = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
        }
    }

    private fun tanganiGagal(hasil: HasilApi.Gagal) {
        if ((hasil.kode == 400 || hasil.kode == 409) && hasil.kesalahan.isNotEmpty()) {
            val fieldSah = setOf("password_lama", "password_baru")
            val errorKolom = hasil.kesalahan.filterKeys { it in fieldSah }
            val errorLain = hasil.kesalahan.filterKeys { it !in fieldSah }.values
            _uiState.update {
                it.copy(sedangMenyimpan = false, kesalahanField = errorKolom)
            }
            if (errorLain.isNotEmpty()) {
                _pesan.value = errorLain.joinToString("\n")
            } else if (errorKolom.isEmpty() && hasil.pesan.isNotBlank()) {
                _pesan.value = hasil.pesan
            }
            return
        }

        _uiState.update { it.copy(sedangMenyimpan = false) }
        if (hasil.kode != 401) {
            _pesan.value = hasil.pesan.ifBlank { konteks.getString(R.string.pesan_kesalahan_umum) }
        }
    }
}
