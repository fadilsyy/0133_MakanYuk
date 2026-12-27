package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.TambahMatakuliahRequest
import com.example.makanyuk.modeldata.UbahMatakuliahRequest
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.MasterRepository
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahMatakuliah
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormMatakuliahUiState(
    val kodeMk: String = "",
    val namaMatakuliah: String = "",
    val kesalahanField: Map<String, String> = emptyMap(),
    val sedangMemuatAwal: Boolean = false,
    val pesanGagalMuat: String? = null,
    val sedangMenyimpan: Boolean = false,
    val pesanBerhasil: String? = null
)

class FormMatakuliahViewModel(
    savedStateHandle: SavedStateHandle,
    private val masterRepository: MasterRepository,
    private val konteks: Context
) : ViewModel() {
    private val kodeMkArg: String? = savedStateHandle[DestinasiFormUbahMatakuliah.ARG_KODE_MK]
    val isUbah: Boolean = !kodeMkArg.isNullOrBlank()

    private val _uiState = MutableStateFlow(FormMatakuliahUiState(sedangMemuatAwal = isUbah))
    val uiState: StateFlow<FormMatakuliahUiState> = _uiState.asStateFlow()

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
        val targetKode = kodeMkArg ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuatAwal = true, pesanGagalMuat = null) }
            when (val hasil = masterRepository.ambilDaftarMatakuliah()) {
                is HasilApi.Sukses -> {
                    val item = hasil.data.find { it.kode_mk.equals(targetKode, ignoreCase = true) }
                    if (item != null) {
                        _uiState.update {
                            it.copy(
                                kodeMk = item.kode_mk,
                                namaMatakuliah = item.nama_matakuliah,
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

    fun ubahKodeMk(nilai: String) {
        _uiState.update { it.copy(kodeMk = nilai, kesalahanField = it.kesalahanField - "kode_mk") }
    }

    fun ubahNamaMatakuliah(nilai: String) {
        _uiState.update {
            it.copy(namaMatakuliah = nilai, kesalahanField = it.kesalahanField - "nama_matakuliah")
        }
    }

    fun simpan() {
        val state = _uiState.value
        if (state.sedangMenyimpan || state.sedangMemuatAwal) return

        val errorLokal = buildMap {
            if (!isUbah) {
                Validasi.kodeMk(state.kodeMk, konteks)?.let { put("kode_mk", it) }
            }
            Validasi.namaMatakuliah(state.namaMatakuliah, konteks)?.let { put("nama_matakuliah", it) }
        }
        if (errorLokal.isNotEmpty()) {
            _uiState.update { it.copy(kesalahanField = errorLokal) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, kesalahanField = emptyMap()) }
            val hasil = if (isUbah) {
                masterRepository.ubahMatakuliah(
                    kodeMk = state.kodeMk,
                    request = UbahMatakuliahRequest(nama_matakuliah = state.namaMatakuliah.trim())
                )
            } else {
                masterRepository.tambahMatakuliah(
                    TambahMatakuliahRequest(
                        kode_mk = state.kodeMk.trim(),
                        nama_matakuliah = state.namaMatakuliah.trim()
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
            val fieldSah = setOf("kode_mk", "nama_matakuliah")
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
