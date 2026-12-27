package com.example.makanyuk.uicontroller.route

import android.net.Uri
import com.example.makanyuk.R
import com.example.makanyuk.uicontroller.DestinasiNavigasi

object DestinasiDetailAdmin : DestinasiNavigasi {
    override val route = "detail_admin"
    override val titleRes = R.string.judul_detail_admin
    const val ARG_UNAME = "uname"
    val routeDenganArgumen = "$route/{$ARG_UNAME}"

    fun buatRoute(uname: String): String = "$route/${Uri.encode(uname)}"
}
