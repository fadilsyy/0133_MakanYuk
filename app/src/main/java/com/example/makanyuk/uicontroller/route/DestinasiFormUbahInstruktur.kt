package com.example.makanyuk.uicontroller.route

import android.net.Uri
import com.example.makanyuk.R
import com.example.makanyuk.uicontroller.DestinasiNavigasi

object DestinasiFormUbahInstruktur : DestinasiNavigasi {
    override val route = "form_ubah_instruktur"
    override val titleRes = R.string.judul_ubah_instruktur
    const val ARG_UNAME = "uname"
    val routeDenganArgumen = "$route/{$ARG_UNAME}"

    fun buatRoute(uname: String): String = "$route/${Uri.encode(uname)}"
}
