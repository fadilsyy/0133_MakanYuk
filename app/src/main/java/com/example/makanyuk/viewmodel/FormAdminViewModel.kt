package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.TambahAdminRequest
import com.example.makanyuk.modeldata.UbahAdminRequest
import com.example.makanyuk.repositori.AdminRepository
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahAdmin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormAdminUiState(
    val uname: String = "",
    val password: String = "",
    val namaAdmin: String = "",
    val noTlpn: String = "",
    val alamat: String = "",
    val status: String = "Aktif",
    val kesalahanField: Map<String, String> = emptyMap(),
    val sedangMemuatAwal: Boolean = false,
    val pesanGagalMuat: String? = null,
    val sedangMenyimpan: Boolean = false,
    val pesanBerhasil: String? = null
)

class FormAdminViewModel(
    savedStateHandle: SavedStateHandle,
    private val adminRepository: AdminRepository,
    private val konteks: Context
) : ViewModel() {
    private val unameArg: String? = savedStateHandle[DestinasiFormUbahAdmin.ARG_UNAME]
    val isUbah: Boolean = !unameArg.isNullOrBlank()

    private val _uiState = MutableStateFlow(FormAdminUiState(sedangMemuatAwal = isUbah))
    val uiState: StateFlow<FormAdminUiState> = _uiState.asStateFlow()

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
            when (val hasil = adminRepository.ambilDaftar()) {
                is HasilApi.Sukses -> {
                    val admin = hasil.data.find { it.uname.equals(targetUname, ignoreCase = true) }
                    if (admin != null) {
                        _uiState.update {
                            it.copy(
                                uname = admin.uname,
                                namaAdmin = admin.nama_admin,
                                noTlpn = admin.no_tlpn,
                                alamat = admin.alamat,
                                status = admin.status.ifBlank { "Aktif" },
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

    fun ubahNamaAdmin(nilai: String) {
        _uiState.update {
            it.copy(namaAdmin = nilai, kesalahanField = it.kesalahanField - "nama_admin")
        }
    }

    fun ubahNoTlpn(nilai: String) {
        _uiState.update { it.copy(noTlpn = nilai, kesalahanField = it.kesalahanField - "no_tlpn") }
    }

    fun ubahAlamat(nilai: String) {
        _uiState.update { it.copy(alamat = nilai, kesalahanField = it.kesalahanField - "alamat") }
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
            Validasi.nama(state.namaAdmin, konteks)?.let { put("nama_admin", it) }
            Validasi.noTlpn(state.noTlpn, konteks)?.let { put("no_tlpn", it) }
            Validasi.alamat(state.alamat, konteks)?.let { put("alamat", it) }
        }
        if (errorLokal.isNotEmpty()) {
            _uiState.update { it.copy(kesalahanField = errorLokal) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, kesalahanField = emptyMap()) }
            val hasil = if (isUbah) {
                adminRepository.ubah(
                    uname = state.uname,
                    request = UbahAdminRequest(
                        nama_admin = state.namaAdmin.trim(),
                        no_tlpn = state.noTlpn.trim(),
                        alamat = state.alamat.trim(),
                        status = state.status
                    )
                )
            } else {
                adminRepository.tambah(
                    TambahAdminRequest(
                        uname = state.uname.trim(),
                        password = state.password,
                        nama_admin = state.namaAdmin.trim(),
                        no_tlpn = state.noTlpn.trim(),
                        alamat = state.alamat.trim()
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
            val fieldSah = setOf("uname", "password", "nama_admin", "no_tlpn", "alamat", "status")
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
