package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.InstrukturModel
import com.example.makanyuk.repositori.AnggotaRepository
import com.example.makanyuk.repositori.HasilApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KelolaInstrukturUiState(
    val daftarInstruktur: List<InstrukturModel> = emptyList(),
    val kueri: String = "",
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val targetHapus: InstrukturModel? = null,
    val sedangMenghapus: Boolean = false,
    val targetReset: InstrukturModel? = null,
    val passwordBaru: String = "",
    val errorPasswordBaru: String? = null,
    val errorDialogReset: String? = null,
    val sedangReset: Boolean = false
)

class KelolaInstrukturViewModel(
    private val anggotaRepository: AnggotaRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(KelolaInstrukturUiState())
    val uiState: StateFlow<KelolaInstrukturUiState> = _uiState.asStateFlow()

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
            _uiState.update { it.copy(sedangMemuat = true, pesanGagalMuat = null) }
            when (val hasil = anggotaRepository.ambilDaftarInstruktur(_uiState.value.kueri.trim())) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            daftarInstruktur = hasil.data,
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

    fun mintaHapus(instruktur: InstrukturModel) {
        _uiState.update { it.copy(targetHapus = instruktur) }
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
            when (val hasil = anggotaRepository.hapusInstruktur(target.uname)) {
                is HasilApi.Sukses -> {
                    _uiState.update { it.copy(targetHapus = null, sedangMenghapus = false) }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                    muatDaftar()
                }

                is HasilApi.Gagal -> {
                    _uiState.update { it.copy(targetHapus = null, sedangMenghapus = false) }
                    if (hasil.kode != 401) {
                        val pesanDasar = hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_kesalahan_umum)
                        }
                        _pesan.value = if (hasil.kode == 422) {
                            konteks.getString(R.string.pesan_saran_nonaktifkan_akun, pesanDasar)
                        } else {
                            pesanDasar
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

    fun mintaResetPassword(instruktur: InstrukturModel) {
        _uiState.update {
            it.copy(
                targetReset = instruktur,
                passwordBaru = "",
                errorPasswordBaru = null,
                errorDialogReset = null,
                sedangReset = false
            )
        }
    }

    fun batalResetPassword() {
        if (!_uiState.value.sedangReset) {
            _uiState.update {
                it.copy(
                    targetReset = null,
                    passwordBaru = "",
                    errorPasswordBaru = null,
                    errorDialogReset = null
                )
            }
        }
    }

    fun ubahPasswordBaru(nilai: String) {
        _uiState.update {
            it.copy(passwordBaru = nilai, errorPasswordBaru = null, errorDialogReset = null)
        }
    }

    fun konfirmasiResetPassword() {
        val state = _uiState.value
        val target = state.targetReset ?: return
        if (state.sedangReset) return

        val errorLokal = Validasi.passwordBaru(state.passwordBaru, konteks)
        if (errorLokal != null) {
            _uiState.update { it.copy(errorPasswordBaru = errorLokal) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(sedangReset = true, errorPasswordBaru = null, errorDialogReset = null)
            }
            when (
                val hasil = anggotaRepository.resetPasswordInstruktur(
                    target.uname,
                    state.passwordBaru
                )
            ) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            targetReset = null,
                            passwordBaru = "",
                            sedangReset = false
                        )
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                }

                is HasilApi.Gagal -> {
                    if (hasil.kode == 404) {
                        _uiState.update {
                            it.copy(targetReset = null, passwordBaru = "", sedangReset = false)
                        }
                        _pesan.value = hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_data_tidak_ditemukan)
                        }
                        muatDaftar()
                    } else if (hasil.kode == 401) {
                        _uiState.update {
                            it.copy(targetReset = null, passwordBaru = "", sedangReset = false)
                        }
                    } else {
                        val errorKolom = hasil.kesalahan["password_baru"]
                        _uiState.update {
                            it.copy(
                                sedangReset = false,
                                errorPasswordBaru = errorKolom,
                                errorDialogReset = if (errorKolom == null) {
                                    hasil.pesan.ifBlank {
                                        konteks.getString(R.string.pesan_kesalahan_umum)
                                    }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update {
                        it.copy(
                            sedangReset = false,
                            errorDialogReset = konteks.getString(R.string.pesan_tidak_terhubung)
                        )
                    }
                }
            }
        }
    }
}
