package com.example.makanyuk.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CoPresent
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LunchDining
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.BerandaAdminViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private data class ItemMenuBeranda(
    val judul: String,
    val ikon: ImageVector,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaAdminScreen(
    judul: String,
    namaAdmin: String,
    isSuperAdmin: Boolean,
    onLogout: () -> Unit,
    onKelolaAdmin: () -> Unit,
    onKelolaAsisten: () -> Unit,
    onKelolaInstruktur: () -> Unit,
    onKelolaJadwal: () -> Unit,
    onBroadcast: () -> Unit,
    onLogBroadcast: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }
    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)

    LaunchedEffect(Unit) {
        viewModel.muatRingkasan()
    }

    val daftarMenu = buildList {
        if (isSuperAdmin) {
            add(
                ItemMenuBeranda(
                    judul = stringResource(R.string.judul_kelola_admin),
                    ikon = Icons.Outlined.AdminPanelSettings,
                    onClick = onKelolaAdmin
                )
            )
        }
        add(
            ItemMenuBeranda(
                judul = stringResource(R.string.judul_kelola_asisten),
                ikon = Icons.Outlined.Groups,
                onClick = onKelolaAsisten
            )
        )
        add(
            ItemMenuBeranda(
                judul = stringResource(R.string.judul_kelola_instruktur),
                ikon = Icons.Outlined.CoPresent,
                onClick = onKelolaInstruktur
            )
        )
        add(
            ItemMenuBeranda(
                judul = stringResource(R.string.judul_kelola_jadwal),
                ikon = Icons.Outlined.CalendarMonth,
                onClick = onKelolaJadwal
            )
        )
        add(
            ItemMenuBeranda(
                judul = stringResource(R.string.judul_broadcast),
                ikon = Icons.Outlined.Campaign,
                onClick = onBroadcast
            )
        )
        add(
            ItemMenuBeranda(
                judul = stringResource(R.string.judul_log_broadcast),
                ikon = Icons.Outlined.History,
                onClick = onLogBroadcast
            )
        )
    }

    val namaTampil = uiState.nama.ifBlank { namaAdmin }

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = judul,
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
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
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
                    Text(
                        text = stringResource(R.string.format_sapaan, namaTampil),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    KartuRingkasan {
                        when {
                            uiState.sedangMemuat -> {
                                IndikatorMuat(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = paddingMedium)
                                )
                            }

                            uiState.pesanGagalMuat != null -> {
                                StatusKosong(
                                    ikon = Icons.Outlined.ErrorOutline,
                                    judul = stringResource(R.string.pesan_gagal_memuat_judul),
                                    keterangan = uiState.pesanGagalMuat.orEmpty(),
                                    teksTombol = stringResource(R.string.aksi_coba_lagi),
                                    onTombolClick = viewModel::muatRingkasan
                                )
                            }

                            else -> {
                                val ringkasan = uiState.ringkasan
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.padding_small)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(paddingMedium)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(dimensionResource(R.dimen.size_icon_container))
                                                .background(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_icon_box))
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.LunchDining,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(dimensionResource(R.dimen.size_icon))
                                            )
                                        }
                                        Text(
                                            text = stringResource(R.string.beranda_makan_siang_judul),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        ChipStatus(
                                            teks = ringkasan?.hari.orEmpty(),
                                            varian = VarianStatusChip.INSTRUKTUR
                                        )
                                    }

                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.padding_small)
                                        )
                                    ) {
                                        Text(
                                            text = (ringkasan?.jumlah_makan_siang ?: 0).toString(),
                                            style = MaterialTheme.typography.displaySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = stringResource(R.string.beranda_porsi),
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(
                                                bottom = dimensionResource(R.dimen.padding_extra_small)
                                            )
                                        )
                                    }

                                    Text(
                                        text = stringResource(R.string.beranda_ringkasan_keterangan),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(paddingMedium)
                    ) {
                        daftarMenu.chunked(2).forEach { baris ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(paddingMedium)
                            ) {
                                if (baris.size == 1) {
                                    KartuMenu(
                                        judul = baris[0].judul,
                                        ikon = baris[0].ikon,
                                        onClick = baris[0].onClick,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    baris.forEach { item ->
                                        KartuMenu(
                                            judul = item.judul,
                                            ikon = item.ikon,
                                            onClick = item.onClick,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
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
