package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.repositori.AnggotaRepository
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.JadwalRepository
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahJadwal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OpsiAnggota(
    val uname: String,
    val label: String
)

data class OpsiMatakuliah(
    val kodeMk: String,
    val label: String
)

data class FormJadwalUiState(
    val daftarOpsi: List<OpsiAnggota> = emptyList(),
    val daftarMatakuliah: List<OpsiMatakuliah> = emptyList(),
    val unameTerpilih: String = "",
    val labelTerpilih: String = "",
    val kodeMkTerpilih: String = "",
    val labelMkTerpilih: String = "",
    val kodeMkLama: String = "",
    val matakuliahBacaSaja: String = "",
    val namaBacaSaja: String = "",
    val jenisBacaSaja: String = "",
    val hariLama: Set<String> = emptySet(),
    val hariTerpilih: Set<String> = emptySet(),
    val kesalahanField: Map<String, String> = emptyMap(),
    val sedangMemuatAwal: Boolean = true,
    val pesanGagalMuat: String? = null,
    val sedangMenyimpan: Boolean = false,
    val pesanBerhasil: String? = null
)

class FormJadwalViewModel(
    savedStateHandle: SavedStateHandle,
    private val jadwalRepository: JadwalRepository,
    private val anggotaRepository: AnggotaRepository,
    private val konteks: Context
) : ViewModel() {
    private val urutanHari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")

    private val unameArg: String? = savedStateHandle[DestinasiFormUbahJadwal.ARG_UNAME]
    private val kodeMkArg: String? = savedStateHandle[DestinasiFormUbahJadwal.ARG_KODE_MK]
    val isUbah: Boolean = !unameArg.isNullOrBlank() && !kodeMkArg.isNullOrBlank()

    private val hariSudahTersimpanTambah = mutableSetOf<Triple<String, String, String>>()

    private val _uiState = MutableStateFlow(FormJadwalUiState())
    val uiState: StateFlow<FormJadwalUiState> = _uiState.asStateFlow()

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
                muatPilihanAwal()
            }
        }
    }

    private suspend fun muatPilihanAwal() {
        val hasilAsisten = anggotaRepository.ambilDaftarAsisten()
        val hasilInstruktur = anggotaRepository.ambilDaftarInstruktur()
        val hasilMk = jadwalRepository.ambilDaftarMatakuliah()

        when {
            hasilAsisten is HasilApi.Sukses &&
                hasilInstruktur is HasilApi.Sukses &&
                hasilMk is HasilApi.Sukses -> {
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
                val opsiMk = hasilMk.data.map { mk ->
                    OpsiMatakuliah(
                        kodeMk = mk.kode_mk,
                        label = konteks.getString(
                            R.string.label_format_opsi_anggota,
                            mk.nama_matakuliah,
                            mk.kode_mk
                        )
                    )
                }
                _uiState.update {
                    it.copy(
                        daftarOpsi = opsi,
                        daftarMatakuliah = opsiMk,
                        sedangMemuatAwal = false,
                        pesanGagalMuat = null
                    )
                }
            }

            hasilAsisten is HasilApi.TidakTerhubung ||
                hasilInstruktur is HasilApi.TidakTerhubung ||
                hasilMk is HasilApi.TidakTerhubung -> {
                _uiState.update {
                    it.copy(
                        sedangMemuatAwal = false,
                        pesanGagalMuat = konteks.getString(R.string.pesan_tidak_terhubung)
                    )
                }
            }

            else -> {
                val gagal = (hasilAsisten as? HasilApi.Gagal)
                    ?: (hasilInstruktur as? HasilApi.Gagal)
                    ?: (hasilMk as? HasilApi.Gagal)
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
        val targetUname = unameArg ?: return
        val targetKodeMk = kodeMkArg ?: return
        when (val hasil = jadwalRepository.ambilDaftar()) {
            is HasilApi.Sukses -> {
                val baris = hasil.data.filter {
                    it.uname.equals(targetUname, ignoreCase = true) &&
                        it.kode_mk.equals(targetKodeMk, ignoreCase = true)
                }
                if (baris.isNotEmpty()) {
                    val contoh = baris.first()
                    val hariAwal = baris.map { it.hari }.toSet()
                    val labelMk = if (contoh.nama_matakuliah.isNotBlank()) {
                        konteks.getString(
                            R.string.label_format_opsi_anggota,
                            contoh.nama_matakuliah,
                            contoh.kode_mk
                        )
                    } else {
                        contoh.kode_mk
                    }
                    _uiState.update {
                        it.copy(
                            unameTerpilih = contoh.uname,
                            kodeMkLama = contoh.kode_mk,
                            matakuliahBacaSaja = labelMk,
                            namaBacaSaja = contoh.nama,
                            jenisBacaSaja = contoh.jenis,
                            hariLama = hariAwal,
                            hariTerpilih = hariAwal,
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

    fun pilihMatakuliah(label: String) {
        val opsi = _uiState.value.daftarMatakuliah.find { it.label == label } ?: return
        _uiState.update {
            it.copy(
                kodeMkTerpilih = opsi.kodeMk,
                labelMkTerpilih = opsi.label,
                kesalahanField = it.kesalahanField - "kode_mk"
            )
        }
    }

    fun toggleHari(hari: String) {
        _uiState.update { state ->
            val baru = if (hari in state.hariTerpilih) {
                state.hariTerpilih - hari
            } else {
                state.hariTerpilih + hari
            }
            state.copy(
                hariTerpilih = baru,
                kesalahanField = state.kesalahanField - "hari"
            )
        }
    }

    fun simpan() {
        val state = _uiState.value
        if (state.sedangMenyimpan || state.sedangMemuatAwal) return
        if (!isUbah && (state.daftarOpsi.isEmpty() || state.daftarMatakuliah.isEmpty())) return

        val errorLokal = buildMap {
            if (!isUbah) {
                Validasi.pilihanAnggota(state.unameTerpilih, konteks)?.let { put("uname", it) }
                Validasi.pilihanMatakuliah(state.kodeMkTerpilih, konteks)?.let { put("kode_mk", it) }
            }
            Validasi.daftarHari(state.hariTerpilih, konteks)?.let { put("hari", it) }
        }
        if (errorLokal.isNotEmpty()) {
            _uiState.update { it.copy(kesalahanField = errorLokal) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, kesalahanField = emptyMap()) }
            if (isUbah) {
                simpanUbah(state)
            } else {
                simpanTambah(state)
            }
        }
    }

    private suspend fun simpanTambah(state: FormJadwalUiState) {
        val uname = state.unameTerpilih.trim()
        val kodeMk = state.kodeMkTerpilih.trim()
        val daftarHari = urutanHari.filter { it in state.hariTerpilih }
        var pesanTerakhir = ""

        for (hari in daftarHari) {
            val kunci = Triple(uname, kodeMk, hari)
            if (kunci in hariSudahTersimpanTambah) continue
            when (val hasil = jadwalRepository.tambah(uname = uname, hari = hari, kodeMk = kodeMk)) {
                is HasilApi.Sukses -> {
                    hariSudahTersimpanTambah.add(kunci)
                    if (hasil.pesan.isNotBlank()) pesanTerakhir = hasil.pesan
                }

                is HasilApi.Gagal -> {
                    tanganiGagal(hasil)
                    return
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(sedangMenyimpan = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                    return
                }
            }
        }

        _uiState.update { it.copy(sedangMenyimpan = false, pesanBerhasil = pesanTerakhir) }
    }

    private suspend fun simpanUbah(state: FormJadwalUiState) {
        val kodeMk = state.kodeMkLama
        val hariDitambah = urutanHari.filter { it in (state.hariTerpilih - state.hariLama) }
        val hariDihapus = urutanHari.filter { it in (state.hariLama - state.hariTerpilih) }

        if (hariDitambah.isEmpty() && hariDihapus.isEmpty()) {
            _uiState.update { it.copy(sedangMenyimpan = false, pesanBerhasil = "") }
            return
        }

        if (hariDitambah.size == 1 && hariDihapus.size == 1) {
            val hariLama = hariDihapus.first()
            val hariBaru = hariDitambah.first()
            when (
                val hasil = jadwalRepository.ubah(
                    uname = state.unameTerpilih,
                    hariLama = hariLama,
                    hariBaru = hariBaru,
                    kodeMk = kodeMk
                )
            ) {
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
            return
        }

        var pesanTerakhir = ""
        for (hari in hariDitambah) {
            when (val hasil = jadwalRepository.tambah(state.unameTerpilih, hari, kodeMk)) {
                is HasilApi.Sukses -> {
                    if (hasil.pesan.isNotBlank()) pesanTerakhir = hasil.pesan
                    _uiState.update { it.copy(hariLama = it.hariLama + hari) }
                }

                is HasilApi.Gagal -> {
                    tanganiGagal(hasil)
                    return
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(sedangMenyimpan = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                    return
                }
            }
        }

        for (hari in hariDihapus) {
            when (val hasil = jadwalRepository.hapus(state.unameTerpilih, hari, kodeMk)) {
                is HasilApi.Sukses -> {
                    if (hasil.pesan.isNotBlank()) pesanTerakhir = hasil.pesan
                    _uiState.update { it.copy(hariLama = it.hariLama - hari) }
                }

                is HasilApi.Gagal -> {
                    if (hasil.kode == 404) {
                        _uiState.update { it.copy(hariLama = it.hariLama - hari) }
                    } else {
                        tanganiGagal(hasil)
                        return
                    }
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(sedangMenyimpan = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                    return
                }
            }
        }

        _uiState.update { it.copy(sedangMenyimpan = false, pesanBerhasil = pesanTerakhir) }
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
            val fieldSah = if (isUbah) setOf("hari", "kode_mk") else setOf("uname", "kode_mk", "hari")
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
