package com.example.makanyuk.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.ItemDetailJadwal
import com.example.makanyuk.repositori.AnggotaRepository
import com.example.makanyuk.repositori.HasilApi
import com.example.makanyuk.repositori.JadwalRepository
import com.example.makanyuk.repositori.MasterRepository
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahJadwal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OpsiAnggota(
    val uname: String,
    val nama: String
)

data class OpsiMatakuliah(
    val kodeMk: String,
    val namaMatakuliah: String,
    val label: String
)

data class OpsiPeriode(
    val periodeId: String,
    val label: String
)

data class FormJadwalUiState(
    val daftarOpsi: List<OpsiAnggota> = emptyList(),
    val daftarMatakuliah: List<OpsiMatakuliah> = emptyList(),
    val daftarPeriode: List<OpsiPeriode> = emptyList(),
    val daftarBarisLama: List<ItemDetailJadwal> = emptyList(),
    val unameTerpilih: String = "",
    val namaAnggotaTerpilih: String = "",
    val kueriAnggota: String = "",
    val kueriMatakuliah: String = "",
    val daftarKodeMkTerpilih: List<String> = emptyList(),
    val periodeIdTerpilih: String = "",
    val labelPeriodeTerpilih: String = "",
    val periodeIdLama: String = "",
    val periodeBacaSaja: String = "",
    val namaBacaSaja: String = "",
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
    private val masterRepository: MasterRepository,
    private val konteks: Context
) : ViewModel() {
    private val urutanHari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")

    private val unameArg: String? = savedStateHandle[DestinasiFormUbahJadwal.ARG_UNAME]
    private val periodeIdArg: String? = savedStateHandle[DestinasiFormUbahJadwal.ARG_PERIODE_ID]
    val isUbah: Boolean = !unameArg.isNullOrBlank() && !periodeIdArg.isNullOrBlank()

    private val hariSudahTersimpanTambah = mutableSetOf<String>()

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
        val hasilMk = masterRepository.ambilDaftarMatakuliah()
        val hasilPeriode = masterRepository.ambilDaftarPeriode()

        when {
            hasilAsisten is HasilApi.Sukses &&
                hasilInstruktur is HasilApi.Sukses &&
                hasilMk is HasilApi.Sukses &&
                hasilPeriode is HasilApi.Sukses -> {
                val opsi = buildList {
                    hasilInstruktur.data
                        .filter { it.status.equals("Aktif", ignoreCase = true) }
                        .map { item -> OpsiAnggota(uname = item.uname, nama = item.nama) }
                        .sortedBy { it.nama.lowercase() }
                        .forEach(::add)
                    hasilAsisten.data
                        .filter { it.status.equals("Aktif", ignoreCase = true) }
                        .map { item -> OpsiAnggota(uname = item.uname, nama = item.nama) }
                        .sortedBy { it.nama.lowercase() }
                        .forEach(::add)
                }
                val opsiMk = hasilMk.data.map { mk ->
                    OpsiMatakuliah(
                        kodeMk = mk.kode_mk,
                        namaMatakuliah = mk.nama_matakuliah,
                        label = konteks.getString(
                            R.string.format_opsi_matakuliah,
                            mk.kode_mk,
                            mk.nama_matakuliah
                        )
                    )
                }.urutkanMatakuliah(
                    kode = { it.kodeMk },
                    nama = { it.namaMatakuliah }
                )
                val opsiPeriode = hasilPeriode.data.map { periode ->
                    OpsiPeriode(
                        periodeId = periode.periode_id,
                        label = konteks.getString(
                            R.string.format_periode,
                            periode.semester,
                            periode.tahun_ajaran
                        )
                    )
                }
                val aktif = hasilPeriode.data.firstOrNull { it.aktif }
                    ?: hasilPeriode.data.firstOrNull()
                val opsiAktif = aktif?.let { p -> opsiPeriode.find { it.periodeId == p.periode_id } }
                _uiState.update {
                    it.copy(
                        daftarOpsi = opsi,
                        daftarMatakuliah = opsiMk,
                        daftarPeriode = opsiPeriode,
                        periodeIdTerpilih = opsiAktif?.periodeId.orEmpty(),
                        labelPeriodeTerpilih = opsiAktif?.label.orEmpty(),
                        sedangMemuatAwal = false,
                        pesanGagalMuat = null
                    )
                }
            }

            hasilAsisten is HasilApi.TidakTerhubung ||
                hasilInstruktur is HasilApi.TidakTerhubung ||
                hasilMk is HasilApi.TidakTerhubung ||
                hasilPeriode is HasilApi.TidakTerhubung -> {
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
                    ?: (hasilPeriode as? HasilApi.Gagal)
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
        val targetPeriodeId = periodeIdArg ?: return
        val hasilDetail = jadwalRepository.ambilDetail(targetUname, targetPeriodeId)
        val hasilMk = masterRepository.ambilDaftarMatakuliah()

        when {
            hasilDetail is HasilApi.Sukses && hasilMk is HasilApi.Sukses -> {
                val detail = hasilDetail.data
                if (detail.daftar_jadwal.isEmpty()) {
                    _uiState.update {
                        it.copy(
                            sedangMemuatAwal = false,
                            pesanBerhasil = konteks.getString(R.string.pesan_data_tidak_ditemukan)
                        )
                    }
                    return
                }

                val petaMk = hasilMk.data.associateBy { it.kode_mk }.toMutableMap()
                val daftarOpsiMk = hasilMk.data.map { mk ->
                    OpsiMatakuliah(
                        kodeMk = mk.kode_mk,
                        namaMatakuliah = mk.nama_matakuliah,
                        label = konteks.getString(
                            R.string.format_opsi_matakuliah,
                            mk.kode_mk,
                            mk.nama_matakuliah
                        )
                    )
                }.toMutableList()

                detail.daftar_jadwal.forEach { baris ->
                    if (baris.kode_mk.isNotBlank() && baris.kode_mk !in petaMk) {
                        val namaFallback = baris.nama_matakuliah.ifBlank { baris.kode_mk }
                        daftarOpsiMk.add(
                            OpsiMatakuliah(
                                kodeMk = baris.kode_mk,
                                namaMatakuliah = namaFallback,
                                label = konteks.getString(
                                    R.string.format_opsi_matakuliah,
                                    baris.kode_mk,
                                    namaFallback
                                )
                            )
                        )
                    }
                }
                val opsiMkUrut = daftarOpsiMk.urutkanMatakuliah(
                    kode = { it.kodeMk },
                    nama = { it.namaMatakuliah }
                )
                val labelPeriode =
                    if (detail.tahun_ajaran.isNotBlank() && detail.semester.isNotBlank()) {
                        konteks.getString(
                            R.string.format_periode,
                            detail.semester,
                            detail.tahun_ajaran
                        )
                    } else {
                        detail.periode_id
                    }
                val kodeMkAwal = detail.daftar_jadwal
                    .map { it.kode_mk }
                    .filter { it.isNotBlank() }
                    .distinct()
                val hariAwal = detail.daftar_jadwal.map { it.hari }.toSet()

                _uiState.update {
                    it.copy(
                        daftarMatakuliah = opsiMkUrut,
                        daftarBarisLama = detail.daftar_jadwal,
                        unameTerpilih = detail.uname,
                        namaBacaSaja = detail.nama,
                        periodeIdLama = detail.periode_id.ifBlank { targetPeriodeId },
                        periodeBacaSaja = labelPeriode,
                        daftarKodeMkTerpilih = kodeMkAwal,
                        kueriMatakuliah = "",
                        hariLama = hariAwal,
                        hariTerpilih = hariAwal,
                        sedangMemuatAwal = false,
                        pesanGagalMuat = null
                    )
                }
            }

            hasilDetail is HasilApi.TidakTerhubung || hasilMk is HasilApi.TidakTerhubung -> {
                _uiState.update {
                    it.copy(
                        sedangMemuatAwal = false,
                        pesanGagalMuat = konteks.getString(R.string.pesan_tidak_terhubung)
                    )
                }
            }

            else -> {
                val gagal = (hasilDetail as? HasilApi.Gagal) ?: (hasilMk as? HasilApi.Gagal)
                when {
                    gagal?.kode == 404 -> {
                        _uiState.update {
                            it.copy(
                                sedangMemuatAwal = false,
                                pesanBerhasil = gagal.pesan.ifBlank {
                                    konteks.getString(R.string.pesan_data_tidak_ditemukan)
                                }
                            )
                        }
                    }

                    gagal?.kode == 401 -> {
                        _uiState.update { it.copy(sedangMemuatAwal = false, pesanGagalMuat = null) }
                    }

                    else -> {
                        _uiState.update {
                            it.copy(
                                sedangMemuatAwal = false,
                                pesanGagalMuat = gagal?.pesan?.ifBlank {
                                    konteks.getString(R.string.pesan_kesalahan_umum)
                                } ?: konteks.getString(R.string.pesan_kesalahan_umum)
                            )
                        }
                    }
                }
            }
        }
    }

    fun ubahKueriAnggota(nilai: String) {
        _uiState.update { state ->
            val masihCocok = nilai == state.namaAnggotaTerpilih
            state.copy(
                kueriAnggota = nilai,
                unameTerpilih = if (masihCocok) state.unameTerpilih else "",
                namaAnggotaTerpilih = if (masihCocok) state.namaAnggotaTerpilih else "",
                kesalahanField = state.kesalahanField - "uname"
            )
        }
    }

    fun pilihAnggota(opsi: OpsiAnggota) {
        _uiState.update {
            it.copy(
                unameTerpilih = opsi.uname,
                namaAnggotaTerpilih = opsi.nama,
                kueriAnggota = opsi.nama,
                kesalahanField = it.kesalahanField - "uname"
            )
        }
    }

    fun ubahKueriMatakuliah(nilai: String) {
        _uiState.update { state ->
            state.copy(
                kueriMatakuliah = nilai,
                kesalahanField = state.kesalahanField - "kode_mk"
            )
        }
    }

    fun toggleMatakuliah(opsi: OpsiMatakuliah) {
        _uiState.update { state ->
            val baru = if (opsi.kodeMk in state.daftarKodeMkTerpilih) {
                state.daftarKodeMkTerpilih - opsi.kodeMk
            } else {
                state.daftarKodeMkTerpilih + opsi.kodeMk
            }
            state.copy(
                daftarKodeMkTerpilih = baru,
                kueriMatakuliah = "",
                kesalahanField = state.kesalahanField - "kode_mk"
            )
        }
    }

    fun hapusMatakuliahTerpilih(kodeMk: String) {
        _uiState.update { state ->
            state.copy(
                daftarKodeMkTerpilih = state.daftarKodeMkTerpilih - kodeMk,
                kesalahanField = state.kesalahanField - "kode_mk"
            )
        }
    }

    fun pilihPeriode(label: String) {
        val opsi = _uiState.value.daftarPeriode.find { it.label == label } ?: return
        _uiState.update {
            it.copy(
                periodeIdTerpilih = opsi.periodeId,
                labelPeriodeTerpilih = opsi.label,
                kesalahanField = it.kesalahanField - "periode_id"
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
        if (
            !isUbah && (
                state.daftarOpsi.isEmpty() ||
                    state.daftarMatakuliah.isEmpty() ||
                    state.daftarPeriode.isEmpty()
                )
        ) return

        val errorLokal = buildMap {
            if (!isUbah) {
                Validasi.pilihanAnggota(state.unameTerpilih, konteks)?.let { put("uname", it) }
            }
            Validasi.daftarMatakuliah(state.daftarKodeMkTerpilih, konteks)?.let {
                put("kode_mk", it)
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
        val daftarMk = state.daftarKodeMkTerpilih
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        val periodeId = state.periodeIdTerpilih.trim().ifBlank { null }
        val daftarHari = urutanHari.filter { it in state.hariTerpilih }
        val jumlah = maxOf(daftarMk.size, daftarHari.size)
        val pasangan = List(jumlah) { indeks ->
            daftarMk[indeks % daftarMk.size] to daftarHari[indeks % daftarHari.size]
        }
        val petaNamaMk = state.daftarMatakuliah.associateBy({ it.kodeMk }, { it.namaMatakuliah })
        var pesanTerakhir = ""

        for ((kodeMk, hari) in pasangan) {
            val kunci = "$uname|$kodeMk|$periodeId|$hari"
            if (kunci in hariSudahTersimpanTambah) continue
            when (
                val hasil = jadwalRepository.tambah(
                    uname = uname,
                    hari = hari,
                    kodeMk = kodeMk,
                    periodeId = periodeId
                )
            ) {
                is HasilApi.Sukses -> {
                    hariSudahTersimpanTambah.add(kunci)
                    if (hasil.pesan.isNotBlank()) pesanTerakhir = hasil.pesan
                }

                is HasilApi.Gagal -> {
                    tanganiGagal(
                        hasil = hasil,
                        namaMkKonteks = if (daftarMk.size > 1) petaNamaMk[kodeMk] ?: kodeMk else null,
                        hariKonteks = if (daftarMk.size > 1) hari else null
                    )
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

    private data class BarisKerja(
        val penugasanId: String,
        val kodeMkAsal: String,
        val hariAsal: String,
        var kodeMk: String,
        var hari: String,
        val bolehHapus: Boolean
    )

    private suspend fun simpanUbah(state: FormJadwalUiState) {
        val uname = state.unameTerpilih.trim()
        val periodeId = state.periodeIdLama.ifBlank { null }
        val kerja = state.daftarBarisLama.map { baris ->
            BarisKerja(
                penugasanId = baris.penugasan_id,
                kodeMkAsal = baris.kode_mk,
                hariAsal = baris.hari,
                kodeMk = baris.kode_mk,
                hari = baris.hari,
                bolehHapus = baris.boleh_hapus
            )
        }
        val mkLama = state.daftarBarisLama.map { it.kode_mk }.filter { it.isNotBlank() }.distinct()
        val mkBaru = state.daftarKodeMkTerpilih
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
        val hariLama = state.daftarBarisLama.map { it.hari }.toSet()
        val hariBaru = urutanHari.filter { it in state.hariTerpilih }

        val mkDitambah = mkBaru.filter { it !in mkLama }
        val mkDihapus = mkLama.filter { it !in mkBaru }
        val hariDitambah = hariBaru.filter { it !in hariLama }
        val hariDihapus = urutanHari.filter { it in hariLama && it !in hariBaru }

        if (
            mkDitambah.isEmpty() &&
            mkDihapus.isEmpty() &&
            hariDitambah.isEmpty() &&
            hariDihapus.isEmpty()
        ) {
            _uiState.update { it.copy(sedangMenyimpan = false, pesanBerhasil = "") }
            return
        }

        // 1. Tukar 1-ke-1 MK yang diganti
        for (i in 0 until minOf(mkDihapus.size, mkDitambah.size)) {
            val lama = mkDihapus[i]
            val baru = mkDitambah[i]
            kerja.forEach { baris ->
                if (baris.kodeMk == lama) baris.kodeMk = baru
            }
        }

        // 2. Tukar 1-ke-1 Hari yang diganti
        for (i in 0 until minOf(hariDihapus.size, hariDitambah.size)) {
            val lama = hariDihapus[i]
            val baru = hariDitambah[i]
            kerja.forEach { baris ->
                if (baris.hari == lama) baris.hari = baru
            }
        }

        // 3. Pindahkan atau tandai hapus baris yang masih di luar mkBaru / hariBaru
        val terpakai = kerja.map { it.kodeMk to it.hari }.toMutableSet()
        val akanDihapus = mutableSetOf<BarisKerja>()

        for (baris in kerja) {
            val mkValid = baris.kodeMk in mkBaru
            val hariValid = baris.hari in hariBaru
            if (mkValid && hariValid) continue

            val aktif = kerja.filter { it !== baris && it !in akanDihapus }
            val mkBelumAda = mkBaru.filter { mk -> aktif.none { it.kodeMk == mk } }
            val hariBelumAda = hariBaru.filter { h -> aktif.none { it.hari == h } }
            val pairLama = baris.kodeMk to baris.hari
            terpakai.remove(pairLama)

            if (mkValid) {
                val adaPenjagaMk = aktif.any { it.kodeMk == baris.kodeMk && it.hari in hariBaru }
                if (!adaPenjagaMk) {
                    val kandidatHari = (hariBelumAda + hariBaru).distinct()
                        .firstOrNull { h -> (baris.kodeMk to h) !in terpakai }
                    if (kandidatHari != null) {
                        baris.hari = kandidatHari
                        terpakai.add(baris.kodeMk to kandidatHari)
                        continue
                    }
                }
                val pasanganBaru = if (mkBelumAda.isNotEmpty()) {
                    cariPasanganBebas(mkBelumAda, hariBelumAda + hariBaru, terpakai)
                } else {
                    null
                }
                if (pasanganBaru != null) {
                    baris.kodeMk = pasanganBaru.first
                    baris.hari = pasanganBaru.second
                    terpakai.add(pasanganBaru)
                } else {
                    akanDihapus.add(baris)
                }
            } else {
                val pasanganBaru = when {
                    mkBelumAda.isNotEmpty() -> cariPasanganBebas(
                        mkBelumAda,
                        (hariBelumAda + hariBaru).distinct(),
                        terpakai
                    )

                    hariBelumAda.isNotEmpty() -> cariPasanganBebas(
                        mkBaru,
                        hariBelumAda,
                        terpakai
                    )

                    else -> null
                }
                if (pasanganBaru != null) {
                    baris.kodeMk = pasanganBaru.first
                    baris.hari = pasanganBaru.second
                    terpakai.add(pasanganBaru)
                } else {
                    akanDihapus.add(baris)
                }
            }
        }

        // 4. Pra-cek retensi 12 bulan sebelum mengubah data di server
        if (akanDihapus.any { !it.bolehHapus }) {
            _uiState.update { it.copy(sedangMenyimpan = false) }
            _pesan.value = konteks.getString(R.string.pesan_retensi_jadwal_12_bulan)
            return
        }

        val petaNamaMk = state.daftarMatakuliah.associateBy({ it.kodeMk }, { it.namaMatakuliah })
        var pesanTerakhir = ""

        // 5. Hapus baris berlebih (> 12 bulan) terlebih dahulu agar slot bebas
        if (akanDihapus.isNotEmpty()) {
            val idHapus = akanDihapus.map { it.penugasanId }.filter { it.isNotBlank() }.distinct()
            when (val hasil = jadwalRepository.hapusBanyak(idHapus)) {
                is HasilApi.Sukses -> {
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

        // 6. Perbarui baris yang berubah MK atau harinya
        val akanDiubah = kerja.filter {
            it !in akanDihapus && (it.kodeMk != it.kodeMkAsal || it.hari != it.hariAsal)
        }
        for (baris in akanDiubah) {
            val kodeMkBaru = if (baris.kodeMk != baris.kodeMkAsal) baris.kodeMk else null
            when (
                val hasil = jadwalRepository.ubah(
                    uname = uname,
                    hariLama = baris.hariAsal,
                    hariBaru = baris.hari,
                    kodeMk = baris.kodeMkAsal,
                    kodeMkBaru = kodeMkBaru,
                    periodeId = periodeId
                )
            ) {
                is HasilApi.Sukses -> {
                    if (hasil.pesan.isNotBlank()) pesanTerakhir = hasil.pesan
                }

                is HasilApi.Gagal -> {
                    tanganiGagal(
                        hasil = hasil,
                        namaMkKonteks = petaNamaMk[baris.kodeMk] ?: baris.kodeMk,
                        hariKonteks = baris.hari
                    )
                    return
                }

                HasilApi.TidakTerhubung -> {
                    _uiState.update { it.copy(sedangMenyimpan = false) }
                    _pesan.value = konteks.getString(R.string.pesan_tidak_terhubung)
                    return
                }
            }
        }

        // 7. Tambah pasangan minimal untuk MK/hari baru yang belum tercakup
        val barisAktif = kerja.filter { it !in akanDihapus }
        val mkBelumAdaAkhir = mkBaru.filter { mk -> barisAktif.none { it.kodeMk == mk } }
        val hariBelumAdaAkhir = hariBaru.filter { h -> barisAktif.none { it.hari == h } }
        val jumlahTambah = maxOf(mkBelumAdaAkhir.size, hariBelumAdaAkhir.size)
        val slotTerpakaiAkhir = barisAktif.map { it.kodeMk to it.hari }.toMutableSet()

        for (i in 0 until jumlahTambah) {
            val kandidatMk = if (mkBelumAdaAkhir.isNotEmpty()) {
                listOf(mkBelumAdaAkhir[i % mkBelumAdaAkhir.size]) + mkBaru
            } else {
                mkBaru
            }
            val kandidatHari = if (hariBelumAdaAkhir.isNotEmpty()) {
                listOf(hariBelumAdaAkhir[i % hariBelumAdaAkhir.size]) + hariBaru
            } else {
                hariBaru
            }
            val pasangan = cariPasanganBebas(
                kandidatMk.distinct(),
                kandidatHari.distinct(),
                slotTerpakaiAkhir
            ) ?: continue
            slotTerpakaiAkhir.add(pasangan)

            when (
                val hasil = jadwalRepository.tambah(
                    uname = uname,
                    hari = pasangan.second,
                    kodeMk = pasangan.first,
                    periodeId = periodeId
                )
            ) {
                is HasilApi.Sukses -> {
                    if (hasil.pesan.isNotBlank()) pesanTerakhir = hasil.pesan
                }

                is HasilApi.Gagal -> {
                    tanganiGagal(
                        hasil = hasil,
                        namaMkKonteks = petaNamaMk[pasangan.first] ?: pasangan.first,
                        hariKonteks = pasangan.second
                    )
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

    private fun cariPasanganBebas(
        daftarMk: List<String>,
        daftarHari: List<String>,
        terpakai: Set<Pair<String, String>>
    ): Pair<String, String>? {
        for (mk in daftarMk) {
            for (hari in daftarHari) {
                val kandidat = mk to hari
                if (kandidat !in terpakai) return kandidat
            }
        }
        return null
    }

    private fun tanganiGagal(
        hasil: HasilApi.Gagal,
        namaMkKonteks: String? = null,
        hariKonteks: String? = null
    ) {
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
                setOf("hari", "kode_mk", "kode_mk_baru")
            } else {
                setOf("uname", "kode_mk", "periode_id", "hari")
            }
            val errorKolom = hasil.kesalahan.filterKeys { it in fieldSah }
            val errorLain = hasil.kesalahan.filterKeys { it !in fieldSah }.values
            val mappedError = errorKolom.mapKeys { (k, _) ->
                if (k == "kode_mk_baru") "kode_mk" else k
            }.mapValues { (_, pesanError) ->
                if (namaMkKonteks != null && hariKonteks != null) {
                    konteks.getString(
                        R.string.format_error_jadwal_item,
                        namaMkKonteks,
                        hariKonteks,
                        pesanError
                    )
                } else {
                    pesanError
                }
            }
            _uiState.update {
                it.copy(sedangMenyimpan = false, kesalahanField = mappedError)
            }
            if (errorLain.isNotEmpty()) {
                val teksLain = errorLain.joinToString("\n")
                _pesan.value = if (namaMkKonteks != null && hariKonteks != null) {
                    konteks.getString(
                        R.string.format_error_jadwal_item,
                        namaMkKonteks,
                        hariKonteks,
                        teksLain
                    )
                } else {
                    teksLain
                }
            } else if (mappedError.isEmpty() && hasil.pesan.isNotBlank()) {
                _pesan.value = if (namaMkKonteks != null && hariKonteks != null) {
                    konteks.getString(
                        R.string.format_error_jadwal_item,
                        namaMkKonteks,
                        hariKonteks,
                        hasil.pesan
                    )
                } else {
                    hasil.pesan
                }
            }
            return
        }

        _uiState.update { it.copy(sedangMenyimpan = false) }
        if (hasil.kode != 401) {
            val pesanDasar = hasil.pesan.ifBlank {
                konteks.getString(R.string.pesan_kesalahan_umum)
            }
            _pesan.value = if (namaMkKonteks != null && hariKonteks != null) {
                konteks.getString(
                    R.string.format_error_jadwal_item,
                    namaMkKonteks,
                    hariKonteks,
                    pesanDasar
                )
            } else {
                pesanDasar
            }
        }
    }
}
