package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.AdminModel
import com.example.makanyuk.repositori.AdminRepository
import com.example.makanyuk.repositori.HasilApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KelolaAdminUiState(
    val daftarAdmin: List<AdminModel> = emptyList(),
    val kueri: String = "",
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val targetHapus: AdminModel? = null,
    val sedangMenghapus: Boolean = false
)

class KelolaAdminViewModel(
    private val adminRepository: AdminRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(KelolaAdminUiState())
    val uiState: StateFlow<KelolaAdminUiState> = _uiState.asStateFlow()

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
            when (val hasil = adminRepository.ambilDaftar(_uiState.value.kueri.trim())) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            daftarAdmin = hasil.data,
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

    fun mintaHapus(admin: AdminModel) {
        _uiState.update { it.copy(targetHapus = admin) }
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
            when (val hasil = adminRepository.hapus(target.uname)) {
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
}
