package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.HasilImporCsvModel
import com.example.makanyuk.repositori.AnggotaRepository
import com.example.makanyuk.repositori.HasilApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ImporCsvUiState(
    val namaBerkas: String? = null,
    val kontenCsv: String? = null,
    val perkiraanBaris: Int = 0,
    val sedangUnduhTemplate: Boolean = false,
    val sedangImpor: Boolean = false,
    val hasilSukses: HasilImporCsvModel? = null,
    val pesanErrorUmum: String? = null,
    val daftarErrorBaris: List<String> = emptyList()
)

class ImporCsvViewModel(
    private val anggotaRepository: AnggotaRepository,
    private val konteks: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(ImporCsvUiState())
    val uiState: StateFlow<ImporCsvUiState> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    fun hapusPesan() {
        _pesan.value = null
    }

    fun laporkanErrorLokal(pesan: String) {
        _pesan.value = pesan
    }

    fun siapkanTemplateCsv(onSiapSimpan: (namaBerkas: String, konten: String) -> Unit) {
        if (_uiState.value.sedangUnduhTemplate || _uiState.value.sedangImpor) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangUnduhTemplate = true) }
            when (val hasil = anggotaRepository.ambilTemplateCsv()) {
                is HasilApi.Sukses -> {
                    _uiState.update { it.copy(sedangUnduhTemplate = false) }
                    onSiapSimpan(hasil.data.nama_berkas, hasil.data.konten_csv)
                }

                is HasilApi.Gagal -> {
                    _uiState.update { it.copy(sedangUnduhTemplate = false) }
                    if (hasil.kode != 401) {
                        _pesan.value = hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_kesalahan_umum)
                        }
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(sedangUnduhTemplate = false) }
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

    fun pilihBerkas(nama: String, konten: String) {
        if (konten.isBlank()) {
            _pesan.value = konteks.getString(R.string.pesan_berkas_csv_kosong)
            return
        }
        val jumlahBaris = (konten.lineSequence().count { it.isNotBlank() } - 1).coerceAtLeast(0)
        _uiState.update {
            it.copy(
                namaBerkas = nama,
                kontenCsv = konten,
                perkiraanBaris = jumlahBaris,
                hasilSukses = null,
                pesanErrorUmum = null,
                daftarErrorBaris = emptyList()
            )
        }
    }

    fun impor() {
        val state = _uiState.value
        val konten = state.kontenCsv
        if (konten.isNullOrBlank() || state.sedangImpor || state.sedangUnduhTemplate) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangImpor = true,
                    hasilSukses = null,
                    pesanErrorUmum = null,
                    daftarErrorBaris = emptyList()
                )
            }
            when (val hasil = anggotaRepository.imporCsv(konten)) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            namaBerkas = null,
                            kontenCsv = null,
                            perkiraanBaris = 0,
                            sedangImpor = false,
                            hasilSukses = hasil.data
                        )
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                }

                is HasilApi.Gagal -> {
                    _uiState.update {
                        if (hasil.kode == 401) {
                            it.copy(sedangImpor = false)
                        } else {
                            it.copy(
                                sedangImpor = false,
                                pesanErrorUmum = hasil.pesan.ifBlank {
                                    konteks.getString(R.string.pesan_kesalahan_umum)
                                },
                                daftarErrorBaris = hasil.kesalahan.values.toList()
                            )
                        }
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(sedangImpor = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                }
            }
        }
    }
}
