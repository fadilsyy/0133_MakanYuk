package com.example.makanyuk.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InformasiScreen(
    nama: String,
    isInstruktur: Boolean,
    onLogout: () -> Unit,
    onPilihTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var passwordLama by rememberSaveable { mutableStateOf("") }
    var passwordBaru by rememberSaveable { mutableStateOf("") }
    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_informasi),
                    isScrolled = scrollState.canScrollBackward,
                    actions = {
                        IconButton(
                            onClick = { tampilDialogLogout = true },
                            modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                contentDescription = stringResource(R.string.cd_logout)
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigasiBawah(
                    tabAktif = 1,
                    onPilihTab = onPilihTab
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = dimensionResource(R.dimen.width_content_max))
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(
                            horizontal = dimensionResource(R.dimen.padding_screen),
                            vertical = paddingMedium
                        ),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
                ) {
                    KartuKaca {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(paddingSmall)
                        ) {
                            BarisInformasi(label = stringResource(R.string.label_nama)) {
                                Text(
                                    text = nama,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            HorizontalDivider(
                                thickness = dimensionResource(R.dimen.border_width),
                                color = WarnaMakanYuk.divider
                            )
                            BarisInformasi(label = stringResource(R.string.label_jenis)) {
                                ChipStatus(
                                    teks = stringResource(
                                        if (isInstruktur) R.string.peran_instruktur else R.string.peran_asisten
                                    ),
                                    varian = if (isInstruktur) {
                                        VarianStatusChip.INSTRUKTUR
                                    } else {
                                        VarianStatusChip.ASISTEN
                                    }
                                )
                            }
                            HorizontalDivider(
                                thickness = dimensionResource(R.dimen.border_width),
                                color = WarnaMakanYuk.divider
                            )
                            BarisInformasi(label = stringResource(R.string.label_hari_mengajar)) {
                                Text(
                                    text = "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            HorizontalDivider(
                                thickness = dimensionResource(R.dimen.border_width),
                                color = WarnaMakanYuk.divider
                            )
                            BarisInformasi(label = stringResource(R.string.label_status_hari_ini)) {
                                ChipStatus(
                                    teks = stringResource(R.string.status_belum_mengambil),
                                    varian = VarianStatusChip.MENUNGGU
                                )
                            }
                        }
                    }

                    KartuKaca {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(paddingMedium)
                        ) {
                            Text(
                                text = stringResource(R.string.informasi_ganti_password),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            KolomPassword(
                                nilai = passwordLama,
                                onNilaiBerubah = { passwordLama = it },
                                label = stringResource(R.string.label_password_lama)
                            )
                            KolomPassword(
                                nilai = passwordBaru,
                                onNilaiBerubah = { passwordBaru = it },
                                label = stringResource(R.string.label_password_baru)
                            )
                            TombolUtama(
                                teks = stringResource(R.string.aksi_simpan_password),
                                onClick = {},
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    if (tampilDialogLogout) {
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_logout_judul),
            pesan = stringResource(R.string.dialog_logout_pesan),
            teksKonfirmasi = stringResource(R.string.aksi_keluar),
            onKonfirmasi = {
                tampilDialogLogout = false
                onLogout()
            },
            onBatal = { tampilDialogLogout = false }
        )
    }
}

@Composable
private fun BarisInformasi(
    label: String,
    konten: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.padding_extra_small)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(end = dimensionResource(R.dimen.padding_small))
        )
        konten()
    }
}
