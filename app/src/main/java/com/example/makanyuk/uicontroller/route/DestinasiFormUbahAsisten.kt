package com.example.makanyuk.uicontroller.route

import android.net.Uri
import com.example.makanyuk.R
import com.example.makanyuk.uicontroller.DestinasiNavigasi

object DestinasiFormUbahAsisten : DestinasiNavigasi {
    override val route = "form_ubah_asisten"
    override val titleRes = R.string.judul_ubah_asisten
    const val ARG_UNAME = "uname"
    val routeDenganArgumen = "$route/{$ARG_UNAME}"

    fun buatRoute(uname: String): String = "$route/${Uri.encode(uname)}"
}
