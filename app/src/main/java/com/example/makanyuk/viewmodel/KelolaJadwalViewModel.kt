package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.JadwalModel
import com.example.makanyuk.modeldata.PenerimaHariIniModel
import com.example.makanyuk.modeldata.PeriodeModel
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.JadwalRepository
import com.example.makanyuk.repositori.MasterRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class JadwalPenggunaItem(
    val kunci: String,
    val uname: String,
    val nama: String,
    val jenis: String,
    val status: String = "Aktif",
    val periodeId: String,
    val labelPeriode: String,
    val jumlahMatakuliah: Int,
    val daftarHari: List<String>,
    val daftarPenugasanId: List<String>,
    val bolehHapus: Boolean
)

data class KelolaJadwalUiState(
    val daftarJadwal: List<JadwalPenggunaItem> = emptyList(),
    val daftarPeriode: List<PeriodeModel> = emptyList(),
    val periodeTerpilih: String? = null,
    val kueri: String = "",
    val idTerpilih: Set<String> = emptySet(),
    val konfirmasiHapusBanyak: Boolean = false,
    val sedangMemuat: Boolean = true,
    val pesanGagalMuat: String? = null,
    val targetHapus: JadwalPenggunaItem? = null,
    val sedangMenghapus: Boolean = false,
    val konfirmasiEksporCsv: Boolean = false,
    val sedangUnduhTemplate: Boolean = false
)

class KelolaJadwalViewModel(
    private val jadwalRepository: JadwalRepository,
    private val masterRepository: MasterRepository,
    private val konteks: Context
) : ViewModel() {
    private val urutanHari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")

    private val _uiState = MutableStateFlow(KelolaJadwalUiState())
    val uiState: StateFlow<KelolaJadwalUiState> = _uiState.asStateFlow()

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
            when (val hasil = jadwalRepository.ambilTemplateCsv()) {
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
            if (_uiState.value.daftarPeriode.isEmpty()) {
                when (val hasilPeriode = masterRepository.ambilDaftarPeriode()) {
                    is HasilApi.Sukses -> {
                        val daftarPeriodeUrut = hasilPeriode.data.sortedByDescending { it.aktif }
                        val aktif = daftarPeriodeUrut.firstOrNull { it.aktif }
                            ?: daftarPeriodeUrut.firstOrNull()
                        _uiState.update { state ->
                            state.copy(
                                daftarPeriode = daftarPeriodeUrut,
                                periodeTerpilih = state.periodeTerpilih ?: aktif?.periode_id
                            )
                        }
                    }

                    else -> Unit
                }
            }
            val state = _uiState.value
            when (
                val hasil = jadwalRepository.ambilDaftar(
                    q = state.kueri.trim(),
                    periodeId = state.periodeTerpilih
                )
            ) {
                is HasilApi.Sukses -> {
                    val daftarKelompok = kelompokkanJadwal(hasil.data)
                    val kunciBolehHapus = daftarKelompok
                        .filter { it.bolehHapus }
                        .map { it.kunci }
                        .toSet()
                    _uiState.update {
                        it.copy(
                            daftarJadwal = daftarKelompok,
                            idTerpilih = it.idTerpilih.intersect(kunciBolehHapus),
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

    fun pilihPeriode(periodeId: String) {
        if (_uiState.value.periodeTerpilih == periodeId) return
        _uiState.update { it.copy(periodeTerpilih = periodeId, idTerpilih = emptySet()) }
        muatDaftar()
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

    fun mulaiPilih(jadwal: JadwalPenggunaItem) {
        if (_uiState.value.sedangMenghapus) return
        if (!jadwal.bolehHapus) {
            _pesan.value = konteks.getString(R.string.pesan_retensi_jadwal_12_bulan)
            return
        }
        _uiState.update { it.copy(idTerpilih = setOf(jadwal.kunci)) }
    }

    fun togglePilih(jadwal: JadwalPenggunaItem) {
        if (_uiState.value.sedangMenghapus) return
        if (!jadwal.bolehHapus) {
            _pesan.value = konteks.getString(R.string.pesan_retensi_jadwal_12_bulan)
            return
        }
        _uiState.update { state ->
            val baru = if (jadwal.kunci in state.idTerpilih) {
                state.idTerpilih - jadwal.kunci
            } else {
                state.idTerpilih + jadwal.kunci
            }
            state.copy(idTerpilih = baru)
        }
    }

    fun togglePilihSemua() {
        val state = _uiState.value
        if (state.sedangMenghapus) return
        val semuaBolehHapus = state.daftarJadwal.filter { it.bolehHapus }.map { it.kunci }.toSet()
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

    fun mintaHapus(jadwal: JadwalPenggunaItem) {
        if (!jadwal.bolehHapus) {
            _pesan.value = konteks.getString(R.string.pesan_retensi_jadwal_12_bulan)
            return
        }
        _uiState.update { it.copy(targetHapus = jadwal) }
    }

    fun mintaHapusBanyak() {
        val state = _uiState.value
        val idSah = state.daftarJadwal.filter { it.bolehHapus }.map { it.kunci }.toSet()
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
            when (val hasil = jadwalRepository.hapusBanyak(target.daftarPenugasanId)) {
                is HasilApi.Sukses -> {
                    _uiState.update {
                        it.copy(
                            targetHapus = null,
                            idTerpilih = it.idTerpilih - target.kunci,
                            sedangMenghapus = false
                        )
                    }
                    if (hasil.pesan.isNotBlank()) _pesan.value = hasil.pesan
                    muatDaftar()
                }

                is HasilApi.Gagal -> {
                    _uiState.update { it.copy(targetHapus = null, sedangMenghapus = false) }
                    if (hasil.kode != 401) {
                        _pesan.value = hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_kesalahan_umum)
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
        val semuaPenugasanId = state.daftarJadwal
            .filter { it.kunci in state.idTerpilih && it.bolehHapus }
            .flatMap { it.daftarPenugasanId }
            .distinct()
        if (semuaPenugasanId.isEmpty() || state.sedangMenghapus) {
            _uiState.update { it.copy(konfirmasiHapusBanyak = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            when (val hasil = jadwalRepository.hapusBanyak(semuaPenugasanId)) {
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
                        _pesan.value = hasil.pesan.ifBlank {
                            konteks.getString(R.string.pesan_kesalahan_umum)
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

    private fun kelompokkanJadwal(daftar: List<JadwalModel>): List<JadwalPenggunaItem> =
        daftar.filter { it.status.equals("Aktif", ignoreCase = true) }
            .groupBy { Pair(it.uname, it.periode_id) }
            .values
            .map { baris ->
                val contoh = baris.first()
                val daftarHariUrut = baris.map { it.hari }
                    .distinct()
                    .sortedBy { hari ->
                        val indeks = urutanHari.indexOf(hari)
                        if (indeks >= 0) indeks else Int.MAX_VALUE
                    }
                val jumlahMatakuliah = baris.map { it.kode_mk }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .size
                val labelPeriode = if (contoh.tahun_ajaran.isNotBlank() && contoh.semester.isNotBlank()) {
                    konteks.getString(R.string.format_periode, contoh.semester, contoh.tahun_ajaran)
                } else {
                    contoh.periode_id
                }
                JadwalPenggunaItem(
                    kunci = "${contoh.uname}|${contoh.periode_id}",
                    uname = contoh.uname,
                    nama = contoh.nama,
                    jenis = contoh.jenis,
                    status = contoh.status,
                    periodeId = contoh.periode_id,
                    labelPeriode = labelPeriode,
                    jumlahMatakuliah = jumlahMatakuliah,
                    daftarHari = daftarHariUrut,
                    daftarPenugasanId = baris.map { it.penugasan_id }
                        .filter { it.isNotBlank() }
                        .distinct(),
                    bolehHapus = baris.isNotEmpty() && baris.all { it.boleh_hapus }
                )
            }
            .sortedWith(compareBy({ prioritasPeran(it.jenis) }, { it.nama.lowercase() }))
}

internal fun prioritasPeran(jenis: String): Int = when {
    jenis.equals("Instruktur", ignoreCase = true) -> 0
    jenis.equals("Asisten", ignoreCase = true) -> 1
    else -> 2
}

internal fun urutkanPenerimaHariIni(daftar: List<PenerimaHariIniModel>): List<PenerimaHariIniModel> =
    daftar.sortedWith(
        compareBy(
            { if (it.sudah_mengambil) 1 else 0 },
            { prioritasPeran(it.jenis) },
            { it.nama.lowercase() }
        )
    )
