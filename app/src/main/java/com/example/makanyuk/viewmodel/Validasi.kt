package com.example.makanyuk.viewmodel

import android.content.Context
import com.example.makanyuk.R
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object Validasi {
    private val HARI_SAH = setOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
    private val POLA_WAKTU = Regex("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$")
    private val POLA_UNAME = Regex("^[A-Za-z0-9._-]+$")
    private val POLA_UNAME_TERLARANG = Regex("--|\\.\\.")
    private val POLA_NAMA = Regex("^[\\p{L}][\\p{L}\\p{N} .,-]{1,49}$")
    private val POLA_NO_TLPN = Regex("^(\\+62|62|0)[0-9]{8,14}$")
    private val POLA_ALAMAT = Regex("^[\\p{L}\\p{N}][\\p{L}\\p{N} .,/()#-]{4,254}$")
    private val POLA_KOMENTAR_SQL = Regex("--|/\\*|\\*/")
    private val POLA_ID_TELE = Regex("^([0-9]{5,20}|@?[A-Za-z][A-Za-z0-9_]{4,19})$")
    private val POLA_KETERANGAN_TERLARANG = Regex("[<>\"'`\\\\]|[\\u0000-\\u001F\\u007F]|--|/\\*|\\*/")
    private val POLA_KETERANGAN_SKEMA = Regex("(javascript:|data:|vbscript:)", RegexOption.IGNORE_CASE)
    private val POLA_KETERANGAN_AWALAN = Regex("^[=+@]")
    private val POLA_KODE_MK = Regex("^[A-Za-z0-9._-]+$")
    private val POLA_NAMA_MK = Regex("^[\\p{L}\\p{N}][\\p{L}\\p{N} .,&()/+-]{1,99}$")
    private val POLA_TAHUN_AJARAN = Regex("^(\\d{4})/(\\d{4})$")
    private val SEMESTER_SAH = setOf("Ganjil", "Genap")

    private const val BATAS_WAKTU_LOG_MIN = "2024-01-01 00:00:00"
    private const val BATAS_WAKTU_LOG_MAKS = "2100-12-31 23:59:59"

    fun uname(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> konteks.getString(R.string.validasi_uname_wajib)
            bersih.length < 3 -> konteks.getString(R.string.validasi_uname_min)
            bersih.length > 15 -> konteks.getString(R.string.validasi_uname_maks)
            !POLA_UNAME.matches(bersih) || POLA_UNAME_TERLARANG.containsMatchIn(bersih) ->
                konteks.getString(R.string.validasi_uname_format)
            else -> null
        }
    }

    fun password(nilai: String, konteks: Context): String? = when {
        nilai.isEmpty() -> konteks.getString(R.string.validasi_password_wajib)
        nilai.length < 8 -> konteks.getString(R.string.validasi_password_min)
        nilai.length > 72 -> konteks.getString(R.string.validasi_password_maks)
        else -> null
    }

    fun passwordBaru(nilai: String, konteks: Context): String? = when {
        nilai.isEmpty() -> konteks.getString(R.string.validasi_password_baru_wajib)
        nilai.length < 8 -> konteks.getString(R.string.validasi_password_baru_min)
        nilai.length > 72 -> konteks.getString(R.string.validasi_password_baru_maks)
        else -> null
    }

    fun passwordLogin(nilai: String, konteks: Context): String? =
        if (nilai.isEmpty()) konteks.getString(R.string.validasi_password_wajib) else null

    fun passwordLama(nilai: String, konteks: Context): String? =
        if (nilai.isEmpty()) konteks.getString(R.string.validasi_password_lama_wajib) else null

    fun nama(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> konteks.getString(R.string.validasi_nama_wajib)
            bersih.length < 2 -> konteks.getString(R.string.validasi_nama_min)
            bersih.length > 50 -> konteks.getString(R.string.validasi_nama_maks)
            !POLA_NAMA.matches(bersih) || bersih.contains("--") ->
                konteks.getString(R.string.validasi_nama_format)
            else -> null
        }
    }

    fun noTlpn(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> konteks.getString(R.string.validasi_no_tlpn_wajib)
            bersih.length < 10 -> konteks.getString(R.string.validasi_no_tlpn_min)
            bersih.length > 15 -> konteks.getString(R.string.validasi_no_tlpn_maks)
            !POLA_NO_TLPN.matches(bersih) -> konteks.getString(R.string.validasi_no_tlpn_format)
            else -> null
        }
    }

    fun alamat(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> konteks.getString(R.string.validasi_alamat_wajib)
            bersih.length < 5 -> konteks.getString(R.string.validasi_alamat_min)
            bersih.length > 255 -> konteks.getString(R.string.validasi_alamat_maks)
            !POLA_ALAMAT.matches(bersih) || POLA_KOMENTAR_SQL.containsMatchIn(bersih) ->
                konteks.getString(R.string.validasi_alamat_format)
            else -> null
        }
    }

    fun idTele(nilai: String, konteks: Context): String? {
        val normal = normalisasiIdTele(nilai)
        return when {
            normal.isEmpty() -> konteks.getString(R.string.validasi_id_tele_wajib)
            normal.length < 5 -> konteks.getString(R.string.validasi_id_tele_min)
            normal.length > 20 -> konteks.getString(R.string.validasi_id_tele_maks)
            !POLA_ID_TELE.matches(normal) -> konteks.getString(R.string.validasi_id_tele_format)
            else -> null
        }
    }

    fun normalisasiIdTele(nilai: String): String = nilai.trim()

    fun pilihanMatakuliah(kodeMk: String, konteks: Context): String? =
        if (kodeMk.trim().isEmpty()) konteks.getString(R.string.validasi_kode_mk_wajib) else null

    fun daftarMatakuliah(daftarKodeMk: Collection<String>, konteks: Context): String? =
        if (daftarKodeMk.isEmpty()) konteks.getString(R.string.validasi_kode_mk_wajib) else null

    fun kodeMk(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> konteks.getString(R.string.validasi_kode_mk_isi)
            bersih.length < 2 -> konteks.getString(R.string.validasi_kode_mk_min)
            bersih.length > 15 -> konteks.getString(R.string.validasi_kode_mk_maks)
            !POLA_KODE_MK.matches(bersih) || POLA_UNAME_TERLARANG.containsMatchIn(bersih) ->
                konteks.getString(R.string.validasi_kode_mk_format)
            else -> null
        }
    }

    fun namaMatakuliah(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> konteks.getString(R.string.validasi_nama_mk_wajib)
            bersih.length < 2 -> konteks.getString(R.string.validasi_nama_mk_min)
            bersih.length > 100 -> konteks.getString(R.string.validasi_nama_mk_maks)
            !POLA_NAMA_MK.matches(bersih) || POLA_KOMENTAR_SQL.containsMatchIn(bersih) ->
                konteks.getString(R.string.validasi_nama_mk_format)
            else -> null
        }
    }

    fun tahunAjaran(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        if (bersih.isEmpty()) return konteks.getString(R.string.validasi_tahun_ajaran_wajib)
        val cocok = POLA_TAHUN_AJARAN.matchEntire(bersih)
            ?: return konteks.getString(R.string.validasi_tahun_ajaran_format)
        val tahunAwal = cocok.groupValues[1].toIntOrNull()
        val tahunAkhir = cocok.groupValues[2].toIntOrNull()
        return if (tahunAwal == null || tahunAkhir == null || tahunAwal + 1 != tahunAkhir) {
            konteks.getString(R.string.validasi_tahun_ajaran_format)
        } else {
            null
        }
    }

    fun semester(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> konteks.getString(R.string.validasi_semester_wajib)
            bersih !in SEMESTER_SAH -> konteks.getString(R.string.validasi_semester_format)
            else -> null
        }
    }

    fun sudahBerusiaDuaBelasBulan(teksWaktuWib: String): Boolean {
        val bersih = teksWaktuWib.trim()
        if (bersih.isEmpty()) return true
        val normal = if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(bersih)) {
            "$bersih 00:00:00"
        } else {
            bersih
        }
        val zonaWib = TimeZone.getTimeZone("GMT+07:00")
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
            isLenient = false
            timeZone = zonaWib
        }
        return try {
            val waktu = format.parse(normal) ?: return true
            val batas = Calendar.getInstance(zonaWib).apply {
                add(Calendar.MONTH, -12)
            }.time
            !waktu.after(batas)
        } catch (_: ParseException) {
            true
        }
    }

    fun hari(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        return if (bersih.isEmpty() || bersih !in HARI_SAH) {
            konteks.getString(R.string.validasi_hari_wajib)
        } else {
            null
        }
    }

    fun daftarHari(nilai: Set<String>, konteks: Context): String? =
        if (nilai.isEmpty() || nilai.any { it !in HARI_SAH }) {
            konteks.getString(R.string.validasi_hari_wajib)
        } else {
            null
        }

    fun pilihanAnggota(uname: String, konteks: Context): String? =
        if (uname.trim().isEmpty()) konteks.getString(R.string.validasi_anggota_wajib) else null

    fun waktuKirim(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        if (bersih.isEmpty()) {
            return konteks.getString(R.string.validasi_waktu_kirim_wajib)
        }
        if (!POLA_WAKTU.matches(bersih)) {
            return konteks.getString(R.string.validasi_waktu_kirim_format)
        }
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("GMT+07:00")
        }
        return try {
            format.parse(bersih)
            if (bersih < BATAS_WAKTU_LOG_MIN || bersih > BATAS_WAKTU_LOG_MAKS) {
                konteks.getString(R.string.validasi_waktu_kirim_rentang)
            } else {
                null
            }
        } catch (_: ParseException) {
            konteks.getString(R.string.validasi_waktu_kirim_format)
        }
    }

    fun keterangan(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        if (bersih.isEmpty()) return null
        return when {
            bersih.length > 255 -> konteks.getString(R.string.validasi_keterangan_maks)
            POLA_KETERANGAN_TERLARANG.containsMatchIn(bersih) ||
                POLA_KETERANGAN_SKEMA.containsMatchIn(bersih) ||
                POLA_KETERANGAN_AWALAN.containsMatchIn(bersih) ->
                konteks.getString(R.string.validasi_keterangan_format)
            else -> null
        }
    }
}
