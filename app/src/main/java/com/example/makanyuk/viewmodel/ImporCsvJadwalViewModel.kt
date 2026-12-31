package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.HasilImporCsvJadwalModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.JadwalRepository
import com.example.makanyuk.repositori.MasterRepository
import com.example.makanyuk.uicontroller.route.DestinasiImporCsvJadwal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ImporCsvJadwalUiState(
    val daftarPeriode: List<OpsiPeriode> = emptyList(),
    val periodeIdTerpilih: String = "",
    val labelPeriodeTerpilih: String = "",
    val sedangMemuatPeriode: Boolean = true,
    val pesanGagalMuatPeriode: String? = null,
    val namaBerkas: String? = null,
    val kontenCsv: String? = null,
    val perkiraanBaris: Int = 0,
    val sedangImpor: Boolean = false,
    val hasilSukses: HasilImporCsvJadwalModel? = null,
    val pesanErrorUmum: String? = null,
    val daftarErrorBaris: List<String> = emptyList()
)

class ImporCsvJadwalViewModel(
    savedStateHandle: SavedStateHandle,
    private val jadwalRepository: JadwalRepository,
    private val masterRepository: MasterRepository,
    private val konteks: Context
) : ViewModel() {
    private val periodeIdArg: String? = savedStateHandle[DestinasiImporCsvJadwal.ARG_PERIODE_ID]

    private val _uiState = MutableStateFlow(ImporCsvJadwalUiState())
    val uiState: StateFlow<ImporCsvJadwalUiState> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    init {
        muatPeriode()
    }

    fun hapusPesan() {
        _pesan.value = null
    }

    fun laporkanErrorLokal(pesan: String) {
        _pesan.value = pesan
    }

    fun muatPeriode() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuatPeriode = true, pesanGagalMuatPeriode = null) }
            when (val hasil = masterRepository.ambilDaftarPeriode()) {
                is HasilApi.Sukses -> {
                    val opsi = hasil.data.map {
                        OpsiPeriode(
                            periodeId = it.periode_id,
                            label = konteks.getString(R.string.format_periode, it.semester, it.tahun_ajaran)
                        )
                    }
                    val periodeAwal = hasil.data.firstOrNull {
                        !periodeIdArg.isNullOrBlank() && it.periode_id == periodeIdArg
                    } ?: hasil.data.firstOrNull { it.aktif }
                        ?: hasil.data.firstOrNull()
                    val opsiAwal = opsi.firstOrNull { it.periodeId == periodeAwal?.periode_id }
                    _uiState.update { state ->
                        val tetapTerpilih = opsi.firstOrNull { it.periodeId == state.periodeIdTerpilih }
                        val finalTerpilih = tetapTerpilih ?: opsiAwal
                        state.copy(
                            daftarPeriode = opsi,
                            periodeIdTerpilih = finalTerpilih?.periodeId.orEmpty(),
                            labelPeriodeTerpilih = finalTerpilih?.label.orEmpty(),
                            sedangMemuatPeriode = false,
                            pesanGagalMuatPeriode = null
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
                        it.copy(sedangMemuatPeriode = false, pesanGagalMuatPeriode = pesanError)
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update {
                        it.copy(
                            sedangMemuatPeriode = false,
                            pesanGagalMuatPeriode = konteks.getString(R.string.pesan_tidak_terhubung)
                        )
                    }
                }
            }
        }
    }

    fun pilihPeriode(label: String) {
        val opsi = _uiState.value.daftarPeriode.firstOrNull { it.label == label } ?: return
        _uiState.update {
            it.copy(
                periodeIdTerpilih = opsi.periodeId,
                labelPeriodeTerpilih = opsi.label,
                hasilSukses = null,
                pesanErrorUmum = null,
                daftarErrorBaris = emptyList()
            )
        }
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
        if (konten.isNullOrBlank() || state.periodeIdTerpilih.isBlank() || state.sedangImpor) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangImpor = true,
                    hasilSukses = null,
                    pesanErrorUmum = null,
                    daftarErrorBaris = emptyList()
                )
            }
            when (val hasil = jadwalRepository.imporCsv(konten, state.periodeIdTerpilih)) {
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
