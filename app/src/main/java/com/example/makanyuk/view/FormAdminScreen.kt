package com.example.makanyuk.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.contohAdmin

@Composable
fun FormAdminScreen(
    judul: String,
    isUbah: Boolean,
    onKembali: () -> Unit
) {
    var uname by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var nama by rememberSaveable { mutableStateOf(if (isUbah) contohAdmin.nama_admin else "") }
    var noTlpn by rememberSaveable { mutableStateOf(if (isUbah) contohAdmin.no_tlpn else "") }
    var alamat by rememberSaveable { mutableStateOf(if (isUbah) contohAdmin.alamat else "") }

    KerangkaForm(judul = judul, onKembali = onKembali) {
        if (isUbah) {
            KolomBacaSaja(
                nilai = contohAdmin.uname,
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
            nilai = noTlpn,
            onNilaiBerubah = { noTlpn = it },
            label = stringResource(R.string.label_no_tlpn),
            keyboardType = KeyboardType.Phone
        )
        KolomTeks(
            nilai = alamat,
            onNilaiBerubah = { alamat = it },
            label = stringResource(R.string.label_alamat)
        )
        if (!isUbah) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon_chip))
                )
                Text(
                    text = stringResource(R.string.info_peran_otomatis_admin),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
