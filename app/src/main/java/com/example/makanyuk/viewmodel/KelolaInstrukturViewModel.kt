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
    val idTerpilih: Set<String> = emptySet(),
    val konfirmasiHapusBanyak: Boolean = false,
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val targetHapus: InstrukturModel? = null,
    val sedangMenghapus: Boolean = false,
    val targetReset: InstrukturModel? = null,
    val passwordBaru: String = "",
    val errorPasswordBaru: String? = null,
    val errorDialogReset: String? = null,
    val sedangReset: Boolean = false,
    val konfirmasiEksporCsv: Boolean = false,
    val sedangUnduhTemplate: Boolean = false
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

    fun mintaEksporCsv() {
        if (!_uiState.value.sedangUnduhTemplate) {
            _uiState.update { it.copy(konfirmasiEksporCsv = true) }
        }
    }

    fun batalEksporCsv() {
        if (!_uiState.value.sedangUnduhTemplate) {
            _uiState.update { it.copy(konfirmasiEksporCsv = false) }
        }
    }

    fun siapkanTemplateCsv(onSiapSimpan: (namaBerkas: String, konten: String) -> Unit) {
        if (_uiState.value.sedangUnduhTemplate) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangUnduhTemplate = true) }
            when (val hasil = anggotaRepository.ambilTemplateCsv()) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(konfirmasiEksporCsv = false, sedangUnduhTemplate = false)
                    }
                    onSiapSimpan(hasil.data.nama_berkas, hasil.data.konten_csv)
                }

                is HasilApi.Gagal -> {
                    _uiState.update {
                        it.copy(konfirmasiEksporCsv = false, sedangUnduhTemplate = false)
                    }
                    if (hasil.kode != 401) {
                        _pesan.value = hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_kesalahan_umum)
                        }
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update {
                        it.copy(konfirmasiEksporCsv = false, sedangUnduhTemplate = false)
                    }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
        }
    }

    fun catatHasilSimpanTemplate(berhasil: Boolean) {
        _pesan.value = konteks.getString(
            if (berhasil) R.string.pesan_template_csv_tersimpan
            else R.string.pesan_template_csv_gagal_simpan
        )
    }

    fun muatDaftar() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanGagalMuat = null) }
            when (val hasil = anggotaRepository.ambilDaftarInstruktur(_uiState.value.kueri.trim())) {
                is HasilApi.Sukses -> {
                    val daftarUrut = hasil.data.sortedWith(
                        compareBy(
                            { prioritasStatusAkun(it.status) },
                            { it.nama.lowercase() }
                        )
                    )
                    val idSah = daftarUrut.filter { it.boleh_hapus }.map { it.uname }.toSet()
                    _uiState.update {
                        it.copy(
                            daftarInstruktur = daftarUrut,
                            idTerpilih = it.idTerpilih intersect idSah,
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

    fun mulaiPilih(instruktur: InstrukturModel) {
        if (_uiState.value.sedangMenghapus) return
        if (!instruktur.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_tidak_dapat_dihapus_akun)
            return
        }
        _uiState.update { it.copy(idTerpilih = setOf(instruktur.uname)) }
    }

    fun togglePilih(instruktur: InstrukturModel) {
        if (_uiState.value.sedangMenghapus) return
        if (!instruktur.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_tidak_dapat_dihapus_akun)
            return
        }
        _uiState.update { state ->
            val baru = if (instruktur.uname in state.idTerpilih) {
                state.idTerpilih - instruktur.uname
            } else {
                state.idTerpilih + instruktur.uname
            }
            state.copy(idTerpilih = baru)
        }
    }

    fun togglePilihSemua() {
        val state = _uiState.value
        if (state.sedangMenghapus) return
        val semuaBolehHapus = state.daftarInstruktur.filter { it.boleh_hapus }.map { it.uname }.toSet()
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
            _uiState.update { it.copy(idTerpilih = emptySet()) }
        }
    }

    fun mintaHapus(instruktur: InstrukturModel) {
        if (!instruktur.boleh_hapus) {
            _pesan.value = konteks.getString(R.string.pesan_tidak_dapat_dihapus_akun)
            return
        }
        _uiState.update { it.copy(targetHapus = instruktur) }
    }

    fun mintaHapusBanyak() {
        val state = _uiState.value
        val idSah = state.daftarInstruktur.filter { it.boleh_hapus }.map { it.uname }.toSet()
        val terpilihSah = state.idTerpilih intersect idSah
        if (terpilihSah.isEmpty()) return
        _uiState.update {
            it.copy(idTerpilih = terpilihSah, konfirmasiHapusBanyak = true)
        }
    }

    fun batalHapus() {
        if (!_uiState.value.sedangMenghapus) {
            _uiState.update { it.copy(targetHapus = null, konfirmasiHapusBanyak = false) }
        }
    }

    fun konfirmasiHapus() {
        val target = _uiState.value.targetHapus ?: return
        if (_uiState.value.sedangMenghapus) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            when (val hasil = anggotaRepository.hapusInstruktur(target.uname)) {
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
        val daftarUname = state.idTerpilih.toList()
        if (daftarUname.isEmpty() || state.sedangMenghapus) {
            _uiState.update { it.copy(konfirmasiHapusBanyak = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            when (val hasil = anggotaRepository.hapusBanyakInstruktur(daftarUname)) {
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
