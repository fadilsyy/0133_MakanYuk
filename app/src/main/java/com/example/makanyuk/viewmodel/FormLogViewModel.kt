package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.TambahLogRequest
import com.example.makanyuk.repositori.AnggotaRepository
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.LogRepository
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class FormLogUiState(
    val daftarOpsi: List<OpsiAnggota> = emptyList(),
    val unameTerpilih: String = "",
    val labelTerpilih: String = "",
    val penerimaBacaSaja: String = "",
    val waktuKirim: String = "",
    val keterangan: String = "",
    val kesalahanField: Map<String, String> = emptyMap(),
    val sedangMemuatAwal: Boolean = true,
    val pesanGagalMuat: String? = null,
    val sedangMenyimpan: Boolean = false,
    val pesanBerhasil: String? = null
)

class FormLogViewModel(
    savedStateHandle: SavedStateHandle,
    private val logRepository: LogRepository,
    private val anggotaRepository: AnggotaRepository,
    private val konteks: Context
) : ViewModel() {
    private val idLogArg: Int? = savedStateHandle[DestinasiFormUbahLog.ARG_ID_LOG]
    val isUbah: Boolean = idLogArg != null && idLogArg > 0

    private val _uiState = MutableStateFlow(
        FormLogUiState(waktuKirim = if (isUbah) "" else waktuWibSekarang())
    )
    val uiState: StateFlow<FormLogUiState> = _uiState.asStateFlow()

    private val _pesan = MutableStateFlow<String?>(null)
    val pesan: StateFlow<String?> = _pesan.asStateFlow()

    init {
        muatDataAwal()
    }

    fun hapusPesan() {
        _pesan.value = null
    }

    fun resetBerhasil() {
        _uiState.update { it.copy(pesanBerhasil = null) }
    }

    fun muatDataAwal() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuatAwal = true, pesanGagalMuat = null) }
            if (isUbah) {
                muatDataUbah()
            } else {
                muatPilihanAnggota()
            }
        }
    }

    private suspend fun muatPilihanAnggota() {
        val hasilAsisten = anggotaRepository.ambilDaftarAsisten()
        val hasilInstruktur = anggotaRepository.ambilDaftarInstruktur()

        when {
            hasilAsisten is HasilApi.Sukses && hasilInstruktur is HasilApi.Sukses -> {
                val opsi = buildList {
                    hasilAsisten.data
                        .filter { it.status.equals("Aktif", ignoreCase = true) }
                        .forEach { item ->
                            add(
                                OpsiAnggota(
                                    uname = item.uname,
                                    label = konteks.getString(
                                        R.string.label_format_opsi_anggota,
                                        item.nama,
                                        item.uname
                                    )
                                )
                            )
                        }
                    hasilInstruktur.data
                        .filter { it.status.equals("Aktif", ignoreCase = true) }
                        .forEach { item ->
                            add(
                                OpsiAnggota(
                                    uname = item.uname,
                                    label = konteks.getString(
                                        R.string.label_format_opsi_anggota,
                                        item.nama,
                                        item.uname
                                    )
                                )
                            )
                        }
                }
                _uiState.update {
                    it.copy(
                        daftarOpsi = opsi,
                        sedangMemuatAwal = false,
                        pesanGagalMuat = null
                    )
                }
            }

            hasilAsisten is HasilApi.TidakTerhubung || hasilInstruktur is HasilApi.TidakTerhubung -> {
                _uiState.update {
                    it.copy(
                        sedangMemuatAwal = false,
                        pesanGagalMuat = konteks.getString(R.string.pesan_tidak_terhubung)
                    )
                }
            }

            else -> {
                val gagal = (hasilAsisten as? HasilApi.Gagal) ?: (hasilInstruktur as? HasilApi.Gagal)
                val pesanError = if (gagal?.kode == 401) {
                    null
                } else {
                    gagal?.pesan?.ifBlank { konteks.getString(R.string.pesan_kesalahan_umum) }
                        ?: konteks.getString(R.string.pesan_kesalahan_umum)
                }
                _uiState.update {
                    it.copy(sedangMemuatAwal = false, pesanGagalMuat = pesanError)
                }
            }
        }
    }

    private suspend fun muatDataUbah() {
        val targetId = idLogArg ?: return
        when (val hasil = logRepository.ambilDaftar()) {
            is HasilApi.Sukses -> {
                val log = hasil.data.find { it.id_log == targetId }
                if (log != null) {
                    val penerima = log.nama?.takeIf { it.isNotBlank() }?.let { nama ->
                        konteks.getString(R.string.label_format_opsi_anggota, nama, log.uname)
                    } ?: log.uname
                    _uiState.update {
                        it.copy(
                            penerimaBacaSaja = penerima,
                            waktuKirim = log.waktu_kirim,
                            keterangan = log.keterangan.orEmpty(),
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

    fun pilihAnggota(label: String) {
        val opsi = _uiState.value.daftarOpsi.find { it.label == label } ?: return
        _uiState.update {
            it.copy(
                unameTerpilih = opsi.uname,
                labelTerpilih = opsi.label,
                kesalahanField = it.kesalahanField - "uname"
            )
        }
    }

    fun ubahWaktuKirim(nilai: String) {
        _uiState.update {
            it.copy(waktuKirim = nilai, kesalahanField = it.kesalahanField - "waktu_kirim")
        }
    }

    fun ubahKeterangan(nilai: String) {
        _uiState.update {
            it.copy(keterangan = nilai, kesalahanField = it.kesalahanField - "keterangan")
        }
    }

    fun simpan() {
        val state = _uiState.value
        if (state.sedangMenyimpan || state.sedangMemuatAwal) return
        if (!isUbah && state.daftarOpsi.isEmpty()) return

        val errorLokal = buildMap {
            if (!isUbah) {
                Validasi.pilihanAnggota(state.unameTerpilih, konteks)?.let { put("uname", it) }
                Validasi.waktuKirim(state.waktuKirim, konteks)?.let { put("waktu_kirim", it) }
            }
            Validasi.keterangan(state.keterangan, konteks)?.let { put("keterangan", it) }
        }
        if (errorLokal.isNotEmpty()) {
            _uiState.update { it.copy(kesalahanField = errorLokal) }
            return
        }

        val keteranganBersih = state.keterangan.trim().ifEmpty { null }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, kesalahanField = emptyMap()) }
            val hasil = if (isUbah) {
                logRepository.ubah(
                    idLog = idLogArg ?: return@launch,
                    keterangan = keteranganBersih
                )
            } else {
                logRepository.tambah(
                    TambahLogRequest(
                        uname = state.unameTerpilih.trim(),
                        waktu_kirim = state.waktuKirim.trim(),
                        keterangan = keteranganBersih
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
            val fieldSah = if (isUbah) {
                setOf("keterangan")
            } else {
                setOf("uname", "waktu_kirim", "keterangan")
            }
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

    private fun waktuWibSekarang(): String {
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("GMT+07:00")
        }
        return format.format(Date())
    }
}
