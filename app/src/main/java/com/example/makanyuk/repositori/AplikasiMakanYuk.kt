package com.example.makanyuk.repositori

import android.app.Application
import com.example.makanyuk.notifikasi.PengelolaNotifikasi

class AplikasiMakanYuk : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        PengelolaNotifikasi.buatKanalNotifikasi(applicationContext)
        container = DefaultAppContainer(applicationContext)
    }
}
