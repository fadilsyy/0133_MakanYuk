package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.TambahAnggotaRequest
import com.example.makanyuk.modeldata.UbahAnggotaRequest
import com.example.makanyuk.repositori.AnggotaRepository
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahAsisten
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormAnggotaUiState(
    val uname: String = "",
    val password: String = "",
    val nama: String = "",
    val idTele: String = "",
    val status: String = "Aktif",
    val kesalahanField: Map<String, String> = emptyMap(),
    val sedangMemuatAwal: Boolean = false,
    val pesanGagalMuat: String? = null,
    val sedangMenyimpan: Boolean = false,
    val pesanBerhasil: String? = null
)

class FormAsistenViewModel(
    savedStateHandle: SavedStateHandle,
    private val anggotaRepository: AnggotaRepository,
    private val konteks: Context
) : ViewModel() {
    private val unameArg: String? = savedStateHandle[DestinasiFormUbahAsisten.ARG_UNAME]
    val isUbah: Boolean = !unameArg.isNullOrBlank()

    private val _uiState = MutableStateFlow(FormAnggotaUiState(sedangMemuatAwal = isUbah))
    val uiState: StateFlow<FormAnggotaUiState> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    init {
        if (isUbah) {
            muatDataAwal()
        }
    }

    fun hapusPesan() {
        _pesan.value = null
    }

    fun resetBerhasil() {
        _uiState.update { it.copy(pesanBerhasil = null) }
    }

    fun muatDataAwal() {
        val targetUname = unameArg ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuatAwal = true, pesanGagalMuat = null) }
            when (val hasil = anggotaRepository.ambilDaftarAsisten()) {
                is HasilApi.Sukses -> {
                    val asisten = hasil.data.find { it.uname.equals(targetUname, ignoreCase = true) }
                    if (asisten != null) {
                        _uiState.update {
                            it.copy(
                                uname = asisten.uname,
                                nama = asisten.nama,
                                idTele = asisten.id_tele,
                                status = asisten.status.ifBlank { "Aktif" },
                                sedangMemuatAwal = false,
                                pesanGagalMuat = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                sedangMemuatAwal = false,
                                pesanBerhasil = konteks.getString(R.string.pesan_data_tidak_ditemukan)
                            )
                        }
                    }
                }

                is HasilApi.Gagal -> {
                    val pesanError = if (hasil.kode == 401) {
                        null
                    } else {
                        hasil.pesan.ifBlank { konteks.getString(R.string.pesan_kesalahan_umum) }
                    }
                    _uiState.update {
                        it.copy(sedangMemuatAwal = false, pesanGagalMuat = pesanError)
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update {
                        it.copy(
                            sedangMemuatAwal = false,
                            pesanGagalMuat = konteks.getString(R.string.pesan_tidak_terhubung)
                        )
                    }
                }
            }
        }
    }

    fun ubahUname(nilai: String) {
        _uiState.update { it.copy(uname = nilai, kesalahanField = it.kesalahanField - "uname") }
    }

    fun ubahPassword(nilai: String) {
        _uiState.update { it.copy(password = nilai, kesalahanField = it.kesalahanField - "password") }
    }

    fun ubahNama(nilai: String) {
        _uiState.update { it.copy(nama = nilai, kesalahanField = it.kesalahanField - "nama") }
    }

    fun ubahIdTele(nilai: String) {
        _uiState.update { it.copy(idTele = nilai, kesalahanField = it.kesalahanField - "id_tele") }
    }

    fun ubahStatus(nilai: String) {
        _uiState.update { it.copy(status = nilai, kesalahanField = it.kesalahanField - "status") }
    }

    fun simpan() {
        val state = _uiState.value
        if (state.sedangMenyimpan || state.sedangMemuatAwal) return

        val errorLokal = buildMap {
            if (!isUbah) {
                Validasi.uname(state.uname, konteks)?.let { put("uname", it) }
                Validasi.password(state.password, konteks)?.let { put("password", it) }
            }
            Validasi.nama(state.nama, konteks)?.let { put("nama", it) }
            Validasi.idTele(state.idTele, konteks)?.let { put("id_tele", it) }
        }
        if (errorLokal.isNotEmpty()) {
            _uiState.update { it.copy(kesalahanField = errorLokal) }
            return
        }

        val idTeleNormal = Validasi.normalisasiIdTele(state.idTele)

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    idTele = idTeleNormal,
                    sedangMenyimpan = true,
                    kesalahanField = emptyMap()
                )
            }
            val hasil = if (isUbah) {
                anggotaRepository.ubahAsisten(
                    uname = state.uname,
                    request = UbahAnggotaRequest(
                        nama = state.nama.trim(),
                        id_tele = idTeleNormal,
                        status = state.status
                    )
                )
            } else {
                anggotaRepository.tambahAsisten(
                    TambahAnggotaRequest(
                        uname = state.uname.trim(),
                        password = state.password,
                        nama = state.nama.trim(),
                        id_tele = idTeleNormal
                    )
                )
            }

            when (hasil) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(sedangMenyimpan = false, pesanBerhasil = hasil.pesan)
                    }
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
        if (hasil.kode == 404) {
            _uiState.update {
                it.copy(
                    sedangMenyimpan = false,
                    pesanBerhasil = hasil.pesan.ifBlank {
                        konteks.getString(R.string.pesan_data_tidak_ditemukan)
                    }
                )
            }
            return
        }

        if ((hasil.kode == 400 || hasil.kode == 409) && hasil.kesalahan.isNotEmpty()) {
            val fieldSah = setOf("uname", "password", "nama", "id_tele", "status")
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
