package com.example.makanyuk.uicontroller.route

import android.net.Uri
import com.example.makanyuk.R
import com.example.makanyuk.uicontroller.DestinasiNavigasi

object DestinasiImporCsvJadwal : DestinasiNavigasi {
    override val route = "impor_csv_jadwal"
    override val titleRes = R.string.judul_impor_csv_jadwal
    const val ARG_PERIODE_ID = "periode_id"
    val routeDenganArgumen = "$route?$ARG_PERIODE_ID={$ARG_PERIODE_ID}"

    fun buatRoute(periodeId: String? = null): String =
        if (periodeId.isNullOrBlank()) {
            route
        } else {
            "$route?$ARG_PERIODE_ID=${Uri.encode(periodeId)}"
        }
}
