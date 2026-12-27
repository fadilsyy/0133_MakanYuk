package com.example.makanyuk.uicontroller.route

import android.net.Uri
import com.example.makanyuk.R
import com.example.makanyuk.uicontroller.DestinasiNavigasi

object DestinasiDetailJadwal : DestinasiNavigasi {
    override val route = "detail_jadwal"
    override val titleRes = R.string.judul_detail_jadwal
    const val ARG_UNAME = "uname"
    const val ARG_PERIODE_ID = "periode_id"
    val routeDenganArgumen = "$route/{$ARG_UNAME}/{$ARG_PERIODE_ID}"

    fun buatRoute(uname: String, periodeId: String): String =
        "$route/${Uri.encode(uname)}/${Uri.encode(periodeId)}"
}
