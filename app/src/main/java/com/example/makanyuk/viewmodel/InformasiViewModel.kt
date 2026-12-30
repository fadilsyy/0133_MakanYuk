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
    val tampilSheetGantiPassword: Boolean = false,
    val errorSheetPassword: String? = null,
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
            _uiState.update {
                it.copy(
                    sedangMemuat = it.saya == null,
                    pesanGagalMuat = null
                )
            }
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
            it.copy(
                passwordLama = nilai,
                kesalahanField = it.kesalahanField - "password_lama",
                errorSheetPassword = null
            )
        }
    }

    fun ubahPasswordBaru(nilai: String) {
        _uiState.update {
            it.copy(
                passwordBaru = nilai,
                kesalahanField = it.kesalahanField - "password_baru",
                errorSheetPassword = null
            )
        }
    }

    fun bukaSheetGantiPassword() {
        _uiState.update {
            it.copy(
                tampilSheetGantiPassword = true,
                passwordLama = "",
                passwordBaru = "",
                kesalahanField = emptyMap(),
                errorSheetPassword = null,
                sedangMenyimpan = false
            )
        }
    }

    fun tutupSheetGantiPassword() {
        if (!_uiState.value.sedangMenyimpan) {
            _uiState.update {
                it.copy(
                    tampilSheetGantiPassword = false,
                    passwordLama = "",
                    passwordBaru = "",
                    kesalahanField = emptyMap(),
                    errorSheetPassword = null
                )
            }
        }
    }

    fun simpanGantiPassword() {
        val state = _uiState.value
        if (state.sedangMenyimpan) return

        val errorLokal = buildMap {
            Validasi.passwordLama(state.passwordLama, konteks)?.let { put("password_lama", it) }
            Validasi.passwordBaru(state.passwordBaru, konteks)?.let { put("password_baru", it) }
        }
        if (errorLokal.isNotEmpty()) {
            _uiState.update {
                it.copy(kesalahanField = errorLokal, errorSheetPassword = null)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangMenyimpan = true,
                    kesalahanField = emptyMap(),
                    errorSheetPassword = null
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
                            tampilSheetGantiPassword = false,
                            passwordLama = "",
                            passwordBaru = "",
                            kesalahanField = emptyMap(),
                            errorSheetPassword = null,
                            sedangMenyimpan = false
                        )
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                }

                is HasilApi.Gagal -> tanganiGagal(hasil)

                HasilApi.TidakTerhubung -> {
                    _uiState.update {
                        it.copy(
                            sedangMenyimpan = false,
                            errorSheetPassword = konteks.getString(R.string.pesan_tidak_terhubung)
                        )
                    }
                }
            }
        }
    }

    private fun tanganiGagal(hasil: HasilApi.Gagal) {
        if (hasil.kode == 401) {
            _uiState.update {
                it.copy(
                    tampilSheetGantiPassword = false,
                    passwordLama = "",
                    passwordBaru = "",
                    sedangMenyimpan = false
                )
            }
            return
        }
        if ((hasil.kode == 400 || hasil.kode == 409) && hasil.kesalahan.isNotEmpty()) {
            val fieldSah = setOf("password_lama", "password_baru")
            val errorKolom = hasil.kesalahan.filterKeys { it in fieldSah }
            val errorLain = hasil.kesalahan.filterKeys { it !in fieldSah }.values
            _uiState.update {
                it.copy(
                    sedangMenyimpan = false,
                    kesalahanField = errorKolom,
                    errorSheetPassword = when {
                        errorLain.isNotEmpty() -> errorLain.joinToString("\n")
                        errorKolom.isEmpty() -> hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_kesalahan_umum)
                        }
                        else -> null
                    }
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                sedangMenyimpan = false,
                errorSheetPassword = hasil.pesan.ifBlank {
                    konteks.getString(R.string.pesan_kesalahan_umum)
                }
            )
        }
    }
}
