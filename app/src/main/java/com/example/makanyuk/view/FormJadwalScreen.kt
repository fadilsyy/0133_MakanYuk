package com.example.makanyuk.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.makanyuk.R

@Composable
fun FormJadwalScreen(
    judul: String,
    isUbah: Boolean,
    onKembali: () -> Unit,
    onBerhasil: (String) -> Unit = { onKembali() }
) {
    var nama by rememberSaveable { mutableStateOf("") }
    var hari by rememberSaveable { mutableStateOf("") }

    KerangkaForm(judul = judul, onKembali = onKembali) {
        if (isUbah) {
            KolomBacaSaja(
                nilai = "",
                label = stringResource(R.string.label_nama)
            )
            KolomBacaSaja(
                nilai = "",
                label = stringResource(R.string.label_jenis)
            )
        } else {
            DropdownPilihan(
                label = stringResource(R.string.label_asisten_atau_instruktur),
                pilihan = emptyList(),
                terpilih = nama,
                onPilih = { nama = it }
            )
        }
        PilihanHari(
            hariTerpilih = hari,
            onPilihHari = { hari = it }
        )
    }
}
