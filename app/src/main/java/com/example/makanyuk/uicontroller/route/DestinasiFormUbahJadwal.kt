package com.example.makanyuk.uicontroller.route

import android.net.Uri
import com.example.makanyuk.R
import com.example.makanyuk.uicontroller.DestinasiNavigasi

object DestinasiFormUbahJadwal : DestinasiNavigasi {
    override val route = "form_ubah_jadwal"
    override val titleRes = R.string.judul_ubah_jadwal
    const val ARG_UNAME = "uname"
    const val ARG_HARI = "hari"
    val routeDenganArgumen = "$route/{$ARG_UNAME}/{$ARG_HARI}"

    fun buatRoute(uname: String, hari: String): String =
        "$route/${Uri.encode(uname)}/${Uri.encode(hari)}"
}
