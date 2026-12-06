package com.example.makanyuk

import android.app.Application
import com.example.makanyuk.repositori.ContainerApp
import com.example.makanyuk.repositori.DefaultContainerApp

class AplikasiMakanYuk : Application() {

    val container: ContainerApp by lazy {
        DefaultContainerApp(this)
    }
}