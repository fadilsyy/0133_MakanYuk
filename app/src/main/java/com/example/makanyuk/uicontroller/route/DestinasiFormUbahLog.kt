package com.example.makanyuk.uicontroller.route

import com.example.makanyuk.R
import com.example.makanyuk.uicontroller.DestinasiNavigasi

object DestinasiFormUbahLog : DestinasiNavigasi {
    override val route = "form_ubah_log"
    override val titleRes = R.string.judul_ubah_log
    const val ARG_ID_LOG = "id_log"
    val routeDenganArgumen = "$route/{$ARG_ID_LOG}"

    fun buatRoute(idLog: Int): String = "$route/$idLog"
}
