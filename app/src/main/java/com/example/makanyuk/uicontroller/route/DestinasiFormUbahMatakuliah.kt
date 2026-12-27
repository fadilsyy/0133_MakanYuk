package com.example.makanyuk.uicontroller.route

import android.net.Uri
import com.example.makanyuk.R
import com.example.makanyuk.uicontroller.DestinasiNavigasi

object DestinasiFormUbahMatakuliah : DestinasiNavigasi {
    override val route = "form_ubah_matakuliah"
    override val titleRes = R.string.judul_ubah_matakuliah
    const val ARG_KODE_MK = "kode_mk"
    val routeDenganArgumen = "$route/{$ARG_KODE_MK}"

    fun buatRoute(kodeMk: String): String = "$route/${Uri.encode(kodeMk)}"
}
