package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.RingkasanModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.JadwalRepository
import com.example.makanyuk.repositori.SayaRepository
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
    val sedangSegarkan: Boolean = false,
    val pesanGagalMuat: String? = null,
    val tampilDialogGantiPassword: Boolean = false,
    val passwordLama: String = "",
    val passwordBaru: String = "",
    val kesalahanPassword: Map<String, String> = emptyMap(),
    val errorDialogPassword: String? = null,
    val sedangGantiPassword: Boolean = false
)

class BerandaAdminViewModel(
    private val jadwalRepository: JadwalRepository,
    private val sayaRepository: SayaRepository,
    private val sesiRepository: SesiRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(BerandaAdminUiState())
    val uiState: StateFlow<BerandaAdminUiState> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private var jobMuat: Job? = null

    init {
        viewModelScope.launch {
            sesiRepository.sesi.collect { sesi ->
                _uiState.update { it.copy(nama = sesi?.nama.orEmpty()) }
            }
        }
    }

    fun hapusPesan() {
        _pesan.value = null
    }

    fun muatRingkasan(tarikSegar: Boolean = false) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangMemuat = it.ringkasan == null,
                    sedangSegarkan = tarikSegar,
                    pesanGagalMuat = null
                )
            }
            when (val hasil = jadwalRepository.ambilRingkasan()) {
                is HasilApi.Sukses -> {
                    val ringkasanUrut = hasil.data.copy(
                        daftar_penerima = urutkanPenerimaHariIni(hasil.data.daftar_penerima)
                    )
                    _uiState.update {
                        it.copy(
                            ringkasan = ringkasanUrut,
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

    fun bukaDialogGantiPassword() {
        _uiState.update {
            it.copy(
                tampilDialogGantiPassword = true,
                passwordLama = "",
                passwordBaru = "",
                kesalahanPassword = emptyMap(),
                errorDialogPassword = null,
                sedangGantiPassword = false
            )
        }
    }

    fun tutupDialogGantiPassword() {
        if (!_uiState.value.sedangGantiPassword) {
            _uiState.update {
                it.copy(
                    tampilDialogGantiPassword = false,
                    passwordLama = "",
                    passwordBaru = "",
                    kesalahanPassword = emptyMap(),
                    errorDialogPassword = null
                )
            }
        }
    }

    fun ubahPasswordLama(nilai: String) {
        _uiState.update {
            it.copy(
                passwordLama = nilai,
                kesalahanPassword = it.kesalahanPassword - "password_lama",
                errorDialogPassword = null
            )
        }
    }

    fun ubahPasswordBaru(nilai: String) {
        _uiState.update {
            it.copy(
                passwordBaru = nilai,
                kesalahanPassword = it.kesalahanPassword - "password_baru",
                errorDialogPassword = null
            )
        }
    }

    fun simpanGantiPassword() {
        val state = _uiState.value
        if (state.sedangGantiPassword) return

        val errorLokal = buildMap {
            Validasi.passwordLama(state.passwordLama, konteks)?.let { put("password_lama", it) }
            Validasi.passwordBaru(state.passwordBaru, konteks)?.let { put("password_baru", it) }
        }
        if (errorLokal.isNotEmpty()) {
            _uiState.update {
                it.copy(kesalahanPassword = errorLokal, errorDialogPassword = null)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangGantiPassword = true,
                    kesalahanPassword = emptyMap(),
                    errorDialogPassword = null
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
                            tampilDialogGantiPassword = false,
                            passwordLama = "",
                            passwordBaru = "",
                            kesalahanPassword = emptyMap(),
                            errorDialogPassword = null,
                            sedangGantiPassword = false
                        )
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                }

                is HasilApi.Gagal -> {
                    if (hasil.kode == 401) {
                        _uiState.update {
                            it.copy(
                                tampilDialogGantiPassword = false,
                                passwordLama = "",
                                passwordBaru = "",
                                sedangGantiPassword = false
                            )
                        }
                    } else if ((hasil.kode == 400 || hasil.kode == 409) && hasil.kesalahan.isNotEmpty()) {
                        val fieldSah = setOf("password_lama", "password_baru")
                        val errorKolom = hasil.kesalahan.filterKeys { it in fieldSah }
                        val errorLain = hasil.kesalahan.filterKeys { it !in fieldSah }.values
                        _uiState.update {
                            it.copy(
                                sedangGantiPassword = false,
                                kesalahanPassword = errorKolom,
                                errorDialogPassword = when {
                                    errorLain.isNotEmpty() -> errorLain.joinToString("\n")
                                    errorKolom.isEmpty() -> hasil.pesan.ifBlank {
                                        konteks.getString(R.string.pesan_kesalahan_umum)
                                    }
                                    else -> null
                                }
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                sedangGantiPassword = false,
                                errorDialogPassword = hasil.pesan.ifBlank {
                                    konteks.getString(R.string.pesan_kesalahan_umum)
                                }
                            )
                        }
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update {
                        it.copy(
                            sedangGantiPassword = false,
                            errorDialogPassword = konteks.getString(R.string.pesan_tidak_terhubung)
                        )
                    }
                }
            }
        }
    }
}
