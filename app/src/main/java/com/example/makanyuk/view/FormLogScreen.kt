package com.example.makanyuk.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.makanyuk.R

@Composable
fun FormLogScreen(
    judul: String,
    isUbah: Boolean,
    onKembali: () -> Unit,
    onBerhasil: (String) -> Unit = { onKembali() }
) {
    var penerima by rememberSaveable { mutableStateOf("") }
    var waktuKirim by rememberSaveable { mutableStateOf("") }
    var keterangan by rememberSaveable { mutableStateOf("") }

    KerangkaForm(judul = judul, onKembali = onKembali) {
        if (isUbah) {
            KolomBacaSaja(
                nilai = "",
                label = stringResource(R.string.label_penerima)
            )
            KolomBacaSaja(
                nilai = "",
                label = stringResource(R.string.label_waktu_kirim)
            )
        } else {
            DropdownPilihan(
                label = stringResource(R.string.label_penerima),
                pilihan = emptyList(),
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
