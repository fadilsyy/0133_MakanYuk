package com.example.makanyuk.repositori

import android.app.Application

class AplikasiMakanYuk : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(applicationContext)
    }
}
