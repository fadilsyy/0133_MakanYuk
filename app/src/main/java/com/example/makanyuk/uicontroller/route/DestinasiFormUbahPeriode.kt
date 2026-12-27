package com.example.makanyuk.uicontroller.route

import android.net.Uri
import com.example.makanyuk.R
import com.example.makanyuk.uicontroller.DestinasiNavigasi

object DestinasiFormUbahPeriode : DestinasiNavigasi {
    override val route = "form_ubah_periode"
    override val titleRes = R.string.judul_ubah_periode
    const val ARG_PERIODE_ID = "periode_id"
    val routeDenganArgumen = "$route/{$ARG_PERIODE_ID}"

    fun buatRoute(periodeId: String): String = "$route/${Uri.encode(periodeId)}"
}
