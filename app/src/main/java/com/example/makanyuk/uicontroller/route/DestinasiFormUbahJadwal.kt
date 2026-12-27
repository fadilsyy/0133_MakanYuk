package com.example.makanyuk.uicontroller.route

import android.net.Uri
import com.example.makanyuk.R
import com.example.makanyuk.uicontroller.DestinasiNavigasi

object DestinasiFormUbahJadwal : DestinasiNavigasi {
    override val route = "form_ubah_jadwal"
    override val titleRes = R.string.judul_ubah_jadwal
    const val ARG_UNAME = "uname"
    const val ARG_KODE_MK = "kode_mk"
    const val ARG_PERIODE_ID = "periode_id"
    val routeDenganArgumen = "$route/{$ARG_UNAME}/{$ARG_KODE_MK}/{$ARG_PERIODE_ID}"

    fun buatRoute(uname: String, kodeMk: String, periodeId: String): String =
        "$route/${Uri.encode(uname)}/${Uri.encode(kodeMk)}/${Uri.encode(periodeId)}"
}
