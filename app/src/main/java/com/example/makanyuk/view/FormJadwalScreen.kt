package com.example.makanyuk.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.contohJadwal

@Composable
fun FormJadwalScreen(
    judul: String,
    isUbah: Boolean,
    onKembali: () -> Unit
) {
    var nama by rememberSaveable { mutableStateOf("") }
    var hari by rememberSaveable { mutableStateOf(if (isUbah) contohJadwal.hari else "") }

    KerangkaForm(judul = judul, onKembali = onKembali) {
        if (isUbah) {
            KolomBacaSaja(
                nilai = contohJadwal.nama,
                label = stringResource(R.string.label_nama)
            )
            KolomBacaSaja(
                nilai = contohJadwal.jenis,
                label = stringResource(R.string.label_jenis)
            )
        } else {
            DropdownPilihan(
                label = stringResource(R.string.label_asisten_atau_instruktur),
                pilihan = listOf(contohJadwal.nama),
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
