package com.example.makanyuk.viewmodel

import android.content.Context
import com.example.makanyuk.R
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object Validasi {
    private val HARI_SAH = setOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
    private val POLA_WAKTU = Regex("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$")

    fun uname(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> konteks.getString(R.string.validasi_uname_wajib)
            bersih.length > 15 -> konteks.getString(R.string.validasi_uname_maks)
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
            bersih.length > 50 -> konteks.getString(R.string.validasi_nama_maks)
            else -> null
        }
    }

    fun noTlpn(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> konteks.getString(R.string.validasi_no_tlpn_wajib)
            bersih.length > 15 -> konteks.getString(R.string.validasi_no_tlpn_maks)
            else -> null
        }
    }

    fun alamat(nilai: String, konteks: Context): String? {
        val bersih = nilai.trim()
        return when {
            bersih.isEmpty() -> konteks.getString(R.string.validasi_alamat_wajib)
            bersih.length > 255 -> konteks.getString(R.string.validasi_alamat_maks)
            else -> null
        }
    }

    fun idTele(nilai: String, konteks: Context): String? {
        val normal = normalisasiIdTele(nilai)
        return when {
            normal.isEmpty() -> konteks.getString(R.string.validasi_id_tele_wajib)
            normal.length > 20 -> konteks.getString(R.string.validasi_id_tele_maks)
            else -> null
        }
    }

    fun normalisasiIdTele(nilai: String): String {
        val bersih = nilai.trim()
        if (bersih.isEmpty()) return ""
        val tanpaAtAwal = bersih.trimStart('@')
        return if (tanpaAtAwal.isEmpty()) "" else "@$tanpaAtAwal"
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
        if (uname.trim().isEmpty()) konteks.getString(R.string.validasi_uname_wajib) else null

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
            null
        } catch (_: ParseException) {
            konteks.getString(R.string.validasi_waktu_kirim_format)
        }
    }

    fun keterangan(nilai: String, konteks: Context): String? =
        if (nilai.trim().length > 255) konteks.getString(R.string.validasi_keterangan_maks) else null
}
