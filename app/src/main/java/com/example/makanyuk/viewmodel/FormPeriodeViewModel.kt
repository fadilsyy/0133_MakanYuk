package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.SimpanPeriodeRequest
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.MasterRepository
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahPeriode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormPeriodeUiState(
    val periodeId: String = "",
    val tahunAjaran: String = "",
    val semester: String = "",
    val jadikanAktif: Boolean = false,
    val sudahAktifAwal: Boolean = false,
    val kesalahanField: Map<String, String> = emptyMap(),
    val sedangMemuatAwal: Boolean = false,
    val pesanGagalMuat: String? = null,
    val sedangMenyimpan: Boolean = false,
    val pesanBerhasil: String? = null
)

class FormPeriodeViewModel(
    savedStateHandle: SavedStateHandle,
    private val masterRepository: MasterRepository,
    private val konteks: Context
) : ViewModel() {
    private val periodeIdArg: String? = savedStateHandle[DestinasiFormUbahPeriode.ARG_PERIODE_ID]
    val isUbah: Boolean = !periodeIdArg.isNullOrBlank()

    private val _uiState = MutableStateFlow(FormPeriodeUiState(sedangMemuatAwal = isUbah))
    val uiState: StateFlow<FormPeriodeUiState> = _uiState.asStateFlow()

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
        val targetId = periodeIdArg ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuatAwal = true, pesanGagalMuat = null) }
            when (val hasil = masterRepository.ambilDaftarPeriode()) {
                is HasilApi.Sukses -> {
                    val item = hasil.data.find { it.periode_id.equals(targetId, ignoreCase = true) }
                    if (item != null) {
                        _uiState.update {
                            it.copy(
                                periodeId = item.periode_id,
                                tahunAjaran = item.tahun_ajaran,
                                semester = item.semester,
                                jadikanAktif = item.aktif,
                                sudahAktifAwal = item.aktif,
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

    fun ubahTahunAjaran(nilai: String) {
        _uiState.update {
            it.copy(tahunAjaran = nilai, kesalahanField = it.kesalahanField - "tahun_ajaran")
        }
    }

    fun pilihSemester(nilai: String) {
        _uiState.update {
            it.copy(semester = nilai, kesalahanField = it.kesalahanField - "semester")
        }
    }

    fun ubahJadikanAktif(nilai: Boolean) {
        if (_uiState.value.sudahAktifAwal) return
        _uiState.update { it.copy(jadikanAktif = nilai) }
    }

    fun simpan() {
        val state = _uiState.value
        if (state.sedangMenyimpan || state.sedangMemuatAwal) return

        val errorLokal = buildMap {
            Validasi.tahunAjaran(state.tahunAjaran, konteks)?.let { put("tahun_ajaran", it) }
            Validasi.semester(state.semester, konteks)?.let { put("semester", it) }
        }
        if (errorLokal.isNotEmpty()) {
            _uiState.update { it.copy(kesalahanField = errorLokal) }
            return
        }

        val request = SimpanPeriodeRequest(
            tahun_ajaran = state.tahunAjaran.trim(),
            semester = state.semester.trim(),
            jadikan_aktif = state.jadikanAktif
        )

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, kesalahanField = emptyMap()) }
            val hasil = if (isUbah) {
                masterRepository.ubahPeriode(state.periodeId, request)
            } else {
                masterRepository.tambahPeriode(request)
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
            val fieldSah = setOf("tahun_ajaran", "semester")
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
