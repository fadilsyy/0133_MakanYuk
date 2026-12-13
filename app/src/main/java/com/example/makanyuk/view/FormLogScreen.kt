package com.example.makanyuk.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.contohLogBroadcast

@Composable
fun FormLogScreen(
    judul: String,
    isUbah: Boolean,
    onKembali: () -> Unit
) {
    var penerima by rememberSaveable { mutableStateOf("") }
    var waktuKirim by rememberSaveable { mutableStateOf("") }
    var keterangan by rememberSaveable { mutableStateOf(if (isUbah) contohLogBroadcast.keterangan else "") }

    KerangkaForm(judul = judul, onKembali = onKembali) {
        if (isUbah) {
            KolomBacaSaja(
                nilai = contohLogBroadcast.penerima,
                label = stringResource(R.string.label_penerima)
            )
            KolomBacaSaja(
                nilai = contohLogBroadcast.waktu_kirim,
                label = stringResource(R.string.label_waktu_kirim)
            )
        } else {
            DropdownPilihan(
                label = stringResource(R.string.label_penerima),
                pilihan = listOf(contohLogBroadcast.penerima),
                terpilih = penerima,
                onPilih = { penerima = it }
            )
            KolomTeks(
                nilai = waktuKirim,
                onNilaiBerubah = { waktuKirim = it },
                label = stringResource(R.string.label_waktu_kirim)
            )
        }
        KolomTeks(
            nilai = keterangan,
            onNilaiBerubah = { keterangan = it },
            label = stringResource(R.string.label_keterangan),
            singleLine = false,
            minLines = 3
        )
    }
}
