package com.example.makanyuk.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.makanyuk.R

@Composable
fun FormInstrukturScreen(
    judul: String,
    isUbah: Boolean,
    onKembali: () -> Unit,
    onBerhasil: (String) -> Unit = { onKembali() }
) {
    var uname by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var nama by rememberSaveable { mutableStateOf("") }
    var idTele by rememberSaveable { mutableStateOf("") }

    KerangkaForm(judul = judul, onKembali = onKembali) {
        if (isUbah) {
            KolomBacaSaja(
                nilai = "",
                label = stringResource(R.string.label_uname)
            )
        } else {
            KolomTeks(
                nilai = uname,
                onNilaiBerubah = { uname = it },
                label = stringResource(R.string.label_uname)
            )
            KolomPassword(
                nilai = password,
                onNilaiBerubah = { password = it },
                label = stringResource(R.string.label_password)
            )
        }
        KolomTeks(
            nilai = nama,
            onNilaiBerubah = { nama = it },
            label = stringResource(R.string.label_nama)
        )
        KolomTeks(
            nilai = idTele,
            onNilaiBerubah = { idTele = it },
            label = stringResource(R.string.label_id_tele)
        )
    }
}
