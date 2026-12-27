package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.AdminModel
import com.example.makanyuk.repositori.AdminRepository
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.uicontroller.route.DestinasiDetailAdmin
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailAdminUiState(
    val admin: AdminModel? = null,
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val konfirmasiHapus: Boolean = false,
    val sedangMenghapus: Boolean = false,
    val tampilDialogReset: Boolean = false,
    val passwordBaru: String = "",
    val errorPasswordBaru: String? = null,
    val errorDialogReset: String? = null,
    val sedangReset: Boolean = false
)

class DetailAdminViewModel(
    savedStateHandle: SavedStateHandle,
    private val adminRepository: AdminRepository,
    private val konteks: Context
) : ViewModel() {
    private val uname: String = savedStateHandle.get<String>(DestinasiDetailAdmin.ARG_UNAME).orEmpty()

    private val _uiState = MutableStateFlow(DetailAdminUiState())
    val uiState: StateFlow<DetailAdminUiState> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    private val _pesanKembali = MutableStateFlow<String?>(null)
    val pesanKembali: StateFlow<String?> = _pesanKembali.asStateFlow()

    private var jobMuat: Job? = null

    fun hapusPesan() {
        _pesan.value = null
    }

    fun hapusPesanKembali() {
        _pesanKembali.value = null
    }

    fun muatDetail() {
        if (uname.isBlank()) {
            _pesanKembali.value = konteks.getString(R.string.pesan_data_tidak_ditemukan)
            return
        }
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanGagalMuat = null) }
            when (val hasil = adminRepository.ambilDetail(uname)) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            admin = hasil.data,
                            sedangMemuat = false,
                            pesanGagalMuat = null
                        )
                    }
                }

                is HasilApi.Gagal -> {
                    when (hasil.kode) {
                        401 -> {
                            _uiState.update { it.copy(sedangMemuat = false) }
                        }

                        404 -> {
                            _uiState.update { it.copy(sedangMemuat = false) }
                            _pesanKembali.value = hasil.pesan.ifBlank {
                                konteks.getString(R.string.pesan_data_tidak_ditemukan)
                            }
                        }

                        else -> {
                            _uiState.update {
                                it.copy(
                                    sedangMemuat = false,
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
                            pesanGagalMuat = konteks.getString(R.string.pesan_tidak_terhubung)
                        )
                    }
                }
            }
        }
    }

    fun mintaHapus() {
        val admin = _uiState.value.admin ?: return
        if (!admin.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_tidak_dapat_dihapus_akun)
            return
        }
        _uiState.update { it.copy(konfirmasiHapus = true) }
    }

    fun batalHapus() {
        if (!_uiState.value.sedangMenghapus) {
            _uiState.update { it.copy(konfirmasiHapus = false) }
        }
    }

    fun konfirmasiHapus() {
        val admin = _uiState.value.admin ?: return
        if (_uiState.value.sedangMenghapus) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            when (val hasil = adminRepository.hapus(admin.uname)) {
                is HasilApi.Sukses -> {
                    _uiState.update { it.copy(konfirmasiHapus = false, sedangMenghapus = false) }
                    _pesanKembali.value = hasil.pesan.ifBlank {
                        konteks.getString(R.string.aksi_hapus)
                    }
                }

                is HasilApi.Gagal -> {
                    _uiState.update { it.copy(konfirmasiHapus = false, sedangMenghapus = false) }
                    when (hasil.kode) {
                        401 -> Unit
                        404 -> {
                            _pesanKembali.value = hasil.pesan.ifBlank {
                                konteks.getString(R.string.pesan_data_tidak_ditemukan)
                            }
                        }

                        422 -> {
                            val pesanDasar = hasil.pesan.ifBlank {
                                konteks.getString(R.string.pesan_kesalahan_umum)
                            }
                            _pesan.value = konteks.getString(
                                R.string.pesan_saran_nonaktifkan_akun,
                                pesanDasar
                            )
                            muatDetail()
                        }

                        else -> {
                            _pesan.value = hasil.pesan.ifBlank {
                                konteks.getString(R.string.pesan_kesalahan_umum)
                            }
                        }
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(konfirmasiHapus = false, sedangMenghapus = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
        }
    }

    fun mintaResetPassword() {
        if (_uiState.value.admin == null) return
        _uiState.update {
            it.copy(
                tampilDialogReset = true,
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
                    tampilDialogReset = false,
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
        val admin = state.admin ?: return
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
            when (val hasil = adminRepository.resetPassword(admin.uname, state.passwordBaru)) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            tampilDialogReset = false,
                            passwordBaru = "",
                            sedangReset = false
                        )
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                }

                is HasilApi.Gagal -> {
                    when (hasil.kode) {
                        404 -> {
                            _uiState.update {
                                it.copy(
                                    tampilDialogReset = false,
                                    passwordBaru = "",
                                    sedangReset = false
                                )
                            }
                            _pesanKembali.value = hasil.pesan.ifBlank {
                                konteks.getString(R.string.pesan_data_tidak_ditemukan)
                            }
                        }

                        401 -> {
                            _uiState.update {
                                it.copy(
                                    tampilDialogReset = false,
                                    passwordBaru = "",
                                    sedangReset = false
                                )
                            }
                        }

                        else -> {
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
