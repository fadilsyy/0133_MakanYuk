package com.example.makanyuk.notifikasi

import com.example.makanyuk.R
import com.example.makanyuk.repositori.AplikasiMakanYuk
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class LayananNotifikasiMakanYuk : FirebaseMessagingService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val container = (applicationContext as? AplikasiMakanYuk)?.container ?: return
        scope.launch {
            val peran = container.sesiRepository.ambilSesi()?.peran
            if (peran == "Asisten" || peran == "Instruktur") {
                container.broadcastRepository.daftarkanPerangkat(token)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val judul = message.notification?.title?.takeIf { it.isNotBlank() }
            ?: getString(R.string.notifikasi_makan_siang_judul)
        val isi = message.notification?.body?.takeIf { it.isNotBlank() }
            ?: getString(R.string.notifikasi_makan_siang_isi)
        PengelolaNotifikasi.tampilkanNotifikasi(applicationContext, judul, isi)
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
