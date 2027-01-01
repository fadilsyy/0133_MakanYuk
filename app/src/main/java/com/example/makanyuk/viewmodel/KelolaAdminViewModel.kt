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
    val idTerpilih: Set<String> = emptySet(),
    val konfirmasiHapusBanyak: Boolean = false,
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val targetHapus: AdminModel? = null,
    val sedangMenghapus: Boolean = false,
    val targetReset: AdminModel? = null,
    val passwordBaru: String = "",
    val errorPasswordBaru: String? = null,
    val errorDialogReset: String? = null,
    val sedangReset: Boolean = false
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
                    val daftarUrut = hasil.data.sortedWith(
                        compareBy(
                            { prioritasStatusAkun(it.status) },
                            { it.nama_admin.lowercase() }
                        )
                    )
                    val bolehHapusSet = daftarUrut.filter { it.boleh_hapus }.map { it.uname }.toSet()
                    _uiState.update {
                        it.copy(
                            daftarAdmin = daftarUrut,
                            idTerpilih = it.idTerpilih.intersect(bolehHapusSet),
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
        _uiState.update { it.copy(kueri = nilai, idTerpilih = emptySet()) }
        jobCari?.cancel()
        if (nilai.isBlank()) {
            muatDaftar()
            return
        }
        jobCari = viewModelScope.launch {
            delay(500L)
            muatDaftar()
        }
    }

    fun mulaiPilih(admin: AdminModel) {
        if (_uiState.value.sedangMenghapus) return
        if (!admin.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_tidak_dapat_dihapus_akun)
            return
        }
        _uiState.update { it.copy(idTerpilih = setOf(admin.uname)) }
    }

    fun togglePilih(admin: AdminModel) {
        if (_uiState.value.sedangMenghapus) return
        if (!admin.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_tidak_dapat_dihapus_akun)
            return
        }
        _uiState.update { state ->
            val baru = if (admin.uname in state.idTerpilih) {
                state.idTerpilih - admin.uname
            } else {
                state.idTerpilih + admin.uname
            }
            state.copy(idTerpilih = baru)
        }
    }

    fun togglePilihSemua() {
        val state = _uiState.value
        if (state.sedangMenghapus) return
        val semuaBolehHapus = state.daftarAdmin.filter { it.boleh_hapus }.map { it.uname }.toSet()
        if (semuaBolehHapus.isEmpty()) return
        _uiState.update {
            it.copy(
                idTerpilih = if (it.idTerpilih.containsAll(semuaBolehHapus)) {
                    emptySet()
                } else {
                    semuaBolehHapus
                }
            )
        }
    }

    fun keluarModePilih() {
        if (!_uiState.value.sedangMenghapus) {
            _uiState.update { it.copy(idTerpilih = emptySet(), konfirmasiHapusBanyak = false) }
        }
    }

    fun mintaHapus(admin: AdminModel) {
        if (!admin.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_tidak_dapat_dihapus_akun)
            return
        }
        _uiState.update { it.copy(targetHapus = admin) }
    }

    fun mintaHapusBanyak() {
        val state = _uiState.value
        val idSah = state.daftarAdmin.filter { it.boleh_hapus }.map { it.uname }.toSet()
        val terpilihSah = state.idTerpilih.intersect(idSah)
        if (terpilihSah.isEmpty()) return
        _uiState.update {
            it.copy(idTerpilih = terpilihSah, konfirmasiHapusBanyak = true)
        }
    }

    fun batalHapus() {
        if (!_uiState.value.sedangMenghapus) {
            _uiState.update { it.copy(targetHapus = null) }
        }
    }

    fun batalHapusBanyak() {
        if (!_uiState.value.sedangMenghapus) {
            _uiState.update { it.copy(konfirmasiHapusBanyak = false) }
        }
    }

    fun konfirmasiHapus() {
        val target = _uiState.value.targetHapus ?: return
        if (_uiState.value.sedangMenghapus) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            when (val hasil = adminRepository.hapus(target.uname)) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            targetHapus = null,
                            idTerpilih = it.idTerpilih - target.uname,
                            sedangMenghapus = false
                        )
                    }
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
                        if (hasil.kode == 404 || hasil.kode == 422) muatDaftar()
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(targetHapus = null, sedangMenghapus = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
        }
    }

    fun konfirmasiHapusBanyak() {
        val state = _uiState.value
        val terpilih = state.idTerpilih.toList()
        if (terpilih.isEmpty() || state.sedangMenghapus) {
            _uiState.update { it.copy(konfirmasiHapusBanyak = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            when (val hasil = adminRepository.hapusBanyak(terpilih)) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            idTerpilih = emptySet(),
                            konfirmasiHapusBanyak = false,
                            sedangMenghapus = false
                        )
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                    muatDaftar()
                }

                is HasilApi.Gagal -> {
                    _uiState.update {
                        it.copy(konfirmasiHapusBanyak = false, sedangMenghapus = false)
                    }
                    if (hasil.kode != 401) {
                        val pesanDasar = hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_kesalahan_umum)
                        }
                        _pesan.value = if (hasil.kode == 422) {
                            konteks.getString(R.string.pesan_saran_nonaktifkan_akun, pesanDasar)
                        } else {
                            pesanDasar
                        }
                        if (hasil.kode == 404 || hasil.kode == 422) muatDaftar()
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update {
                        it.copy(konfirmasiHapusBanyak = false, sedangMenghapus = false)
                    }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
        }
    }

    fun mintaResetPassword(admin: AdminModel) {
        _uiState.update {
            it.copy(
                targetReset = admin,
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
            when (val hasil = adminRepository.resetPassword(target.uname, state.passwordBaru)) {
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

internal fun prioritasStatusAkun(status: String): Int =
    if (status.equals("Aktif", ignoreCase = true)) 0 else 1
