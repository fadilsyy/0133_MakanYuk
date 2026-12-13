package com.example.makanyuk.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.contohInstruktur

@Composable
fun FormInstrukturScreen(
    judul: String,
    isUbah: Boolean,
    onKembali: () -> Unit
) {
    var uname by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var nama by rememberSaveable { mutableStateOf(if (isUbah) contohInstruktur.nama else "") }
    var idTele by rememberSaveable { mutableStateOf(if (isUbah) contohInstruktur.id_tele else "") }

    KerangkaForm(judul = judul, onKembali = onKembali) {
        if (isUbah) {
            KolomBacaSaja(
                nilai = contohInstruktur.uname,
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
