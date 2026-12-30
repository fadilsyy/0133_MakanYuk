package com.example.makanyuk.notifikasi

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.makanyuk.MainActivity
import com.example.makanyuk.R
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object PengelolaNotifikasi {
    const val ID_KANAL_MAKAN_SIANG = "makan_siang"
    private const val ID_NOTIFIKASI_BROADCAST = 1001

    fun buatKanalNotifikasi(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val kanal = NotificationChannel(
            ID_KANAL_MAKAN_SIANG,
            context.getString(R.string.notifikasi_kanal_nama),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notifikasi_kanal_deskripsi)
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(kanal)
    }

    fun tampilkanNotifikasi(context: Context, judul: String, isi: String) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notifikasi = NotificationCompat.Builder(context, ID_KANAL_MAKAN_SIANG)
            .setSmallIcon(R.drawable.ic_logo_makanyuk)
            .setContentTitle(judul)
            .setContentText(isi)
            .setStyle(NotificationCompat.BigTextStyle().bigText(isi))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(ID_NOTIFIKASI_BROADCAST, notifikasi)
        }
    }

    suspend fun ambilTokenFcm(context: Context): String? {
        val firebaseAktif = runCatching {
            FirebaseApp.getApps(context).isNotEmpty()
        }.getOrDefault(false)
        if (!firebaseAktif) return null

        return runCatching {
            suspendCancellableCoroutine<String?> { cont ->
                FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
                    if (!cont.isActive) return@addOnCompleteListener
                    cont.resume(if (task.isSuccessful) task.result else null)
                }
            }
        }.getOrNull()
    }
}
