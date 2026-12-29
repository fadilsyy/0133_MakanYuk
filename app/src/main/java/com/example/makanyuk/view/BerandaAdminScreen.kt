package com.example.makanyuk.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CoPresent
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.LunchDining
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.BerandaAdminViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private data class ItemMenuGrupAdmin(
    val judul: String,
    val ikon: ImageVector,
    val containerIkon: Color,
    val tintIkon: Color,
    val onClick: () -> Unit
)

private enum class StatusTampilanBerandaAdmin {
    MEMUAT,
    GAGAL,
    SIAP
}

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
    onPengambilanHariIni: () -> Unit,
    onKelolaMatakuliah: () -> Unit,
    onKelolaPeriode: () -> Unit,
    onQrHarian: () -> Unit,
    onBroadcast: () -> Unit,
    onLogBroadcast: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }
    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    LaunchedEffect(Unit) {
        viewModel.muatRingkasan()
    }

    LaunchedEffect(pesan) {
        val teks = pesan
        if (!teks.isNullOrBlank()) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(teks)
            viewModel.hapusPesan()
        }
    }

    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer
    val secondaryContainer = MaterialTheme.colorScheme.secondaryContainer
    val onSecondaryContainer = MaterialTheme.colorScheme.onSecondaryContainer
    val neutralContainer = WarnaMakanYuk.statusNeutralContainer
    val neutralContent = WarnaMakanYuk.statusNeutralContent

    val menuMaster = buildList {
        if (isSuperAdmin) {
            add(
                ItemMenuGrupAdmin(
                    judul = stringResource(R.string.judul_kelola_admin),
                    ikon = Icons.Outlined.AdminPanelSettings,
                    containerIkon = primaryContainer,
                    tintIkon = onPrimaryContainer,
                    onClick = onKelolaAdmin
                )
            )
        }
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_kelola_asisten),
                ikon = Icons.Outlined.Groups,
                containerIkon = secondaryContainer,
                tintIkon = onSecondaryContainer,
                onClick = onKelolaAsisten
            )
        )
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_kelola_instruktur),
                ikon = Icons.Outlined.CoPresent,
                containerIkon = secondaryContainer,
                tintIkon = onSecondaryContainer,
                onClick = onKelolaInstruktur
            )
        )
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_kelola_jadwal),
                ikon = Icons.Outlined.CalendarMonth,
                containerIkon = secondaryContainer,
                tintIkon = onSecondaryContainer,
                onClick = onKelolaJadwal
            )
        )
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_pengambilan_hari_ini),
                ikon = Icons.Outlined.FactCheck,
                containerIkon = secondaryContainer,
                tintIkon = onSecondaryContainer,
                onClick = onPengambilanHariIni
            )
        )
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_kelola_matakuliah),
                ikon = Icons.Outlined.MenuBook,
                containerIkon = neutralContainer,
                tintIkon = neutralContent,
                onClick = onKelolaMatakuliah
            )
        )
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_kelola_periode),
                ikon = Icons.Outlined.DateRange,
                containerIkon = neutralContainer,
                tintIkon = neutralContent,
                onClick = onKelolaPeriode
            )
        )
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_log_broadcast),
                ikon = Icons.Outlined.History,
                containerIkon = neutralContainer,
                tintIkon = neutralContent,
                onClick = onLogBroadcast
            )
        )
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.informasi_ganti_password),
                ikon = Icons.Outlined.LockReset,
                containerIkon = neutralContainer,
                tintIkon = neutralContent,
                onClick = viewModel::bukaDialogGantiPassword
            )
        )
    }

    val namaTampil = uiState.nama.ifBlank { namaAdmin }
    val statusTampilan = when {
        uiState.sedangMemuat && uiState.ringkasan == null -> StatusTampilanBerandaAdmin.MEMUAT
        uiState.pesanGagalMuat != null && uiState.ringkasan == null -> StatusTampilanBerandaAdmin.GAGAL
        else -> StatusTampilanBerandaAdmin.SIAP
    }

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
            },
            snackbarHost = {
                PesanHost(hostState = snackbarHostState)
            }
        ) { innerPadding ->
            WadahTarikSegar(
                isRefreshing = uiState.sedangMemuat && uiState.ringkasan != null,
                onRefresh = viewModel::muatRingkasan,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AnimatedContent(
                        targetState = statusTampilan,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                        },
                        label = "beranda_admin_state"
                    ) { status ->
                        when (status) {
                            StatusTampilanBerandaAdmin.MEMUAT -> {
                                SkeletonBerandaAdmin(
                                    modifier = Modifier
                                        .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = dimensionResource(R.dimen.padding_screen),
                                            vertical = paddingMedium
                                        )
                                )
                            }

                            StatusTampilanBerandaAdmin.GAGAL -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    StatusKosong(
                                        ikon = Icons.Outlined.ErrorOutline,
                                        judul = stringResource(R.string.pesan_gagal_memuat_judul),
                                        keterangan = uiState.pesanGagalMuat.orEmpty(),
                                        teksTombol = stringResource(R.string.aksi_coba_lagi),
                                        onTombolClick = viewModel::muatRingkasan
                                    )
                                }
                            }

                            StatusTampilanBerandaAdmin.SIAP -> {
                                val ringkasan = uiState.ringkasan
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                        .fillMaxWidth()
                                        .verticalScroll(scrollState)
                                        .padding(
                                            horizontal = dimensionResource(R.dimen.padding_screen),
                                            vertical = paddingMedium
                                        ),
                                    verticalArrangement = Arrangement.spacedBy(
                                        dimensionResource(R.dimen.padding_large)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = stringResource(R.string.format_sapaan, namaTampil),
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = paddingSmall)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(
                                                dimensionResource(R.dimen.radius_pill)
                                            ),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        ) {
                                            Text(
                                                text = stringResource(
                                                    if (isSuperAdmin) {
                                                        R.string.peran_super_admin
                                                    } else {
                                                        R.string.peran_admin
                                                    }
                                                ),
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(
                                                    horizontal = dimensionResource(R.dimen.padding_row_vertical),
                                                    vertical = dimensionResource(R.dimen.padding_extra_small)
                                                )
                                            )
                                        }
                                    }

                                    KartuRingkasan(onClick = onPengambilanHariIni) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(paddingSmall)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(paddingMedium)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(dimensionResource(R.dimen.size_avatar_list))
                                                        .background(
                                                            color = MaterialTheme.colorScheme.primary,
                                                            shape = RoundedCornerShape(
                                                                dimensionResource(R.dimen.radius_icon_box)
                                                            )
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.LunchDining,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(
                                                            dimensionResource(R.dimen.size_icon_small)
                                                        )
                                                    )
                                                }
                                                Text(
                                                    text = stringResource(R.string.beranda_makan_siang_judul),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                ChipStatus(
                                                    teks = ringkasan?.hari.orEmpty(),
                                                    varian = VarianStatusChip.INSTRUKTUR
                                                )
                                            }

                                            Row(
                                                verticalAlignment = Alignment.Bottom,
                                                horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                                            ) {
                                                Text(
                                                    text = (ringkasan?.jumlah_makan_siang ?: 0).toString(),
                                                    style = MaterialTheme.typography.displaySmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                                Text(
                                                    text = stringResource(R.string.beranda_porsi),
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(
                                                        bottom = dimensionResource(
                                                            R.dimen.padding_extra_small
                                                        )
                                                    )
                                                )
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = stringResource(
                                                        R.string.format_ringkasan_ambil,
                                                        ringkasan?.sudah_mengambil ?: 0,
                                                        ringkasan?.belum_mengambil ?: 0
                                                    ),
                                                    style = MaterialTheme.typography.titleSmall.copy(
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(
                                                        dimensionResource(R.dimen.size_icon_small)
                                                    )
                                                )
                                            }

                                            if (
                                                !ringkasan?.semester.isNullOrBlank() &&
                                                !ringkasan?.tahun_ajaran.isNullOrBlank()
                                            ) {
                                                Text(
                                                    text = stringResource(
                                                        R.string.format_periode,
                                                        ringkasan?.semester.orEmpty(),
                                                        ringkasan?.tahun_ajaran.orEmpty()
                                                    ),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                                    ) {
                                        TombolUtama(
                                            teks = stringResource(R.string.aksi_qr_harian),
                                            onClick = onQrHarian,
                                            modifier = Modifier.weight(1f),
                                            compact = true,
                                            ikon = Icons.Outlined.QrCode2
                                        )
                                        TombolSekunder(
                                            teks = stringResource(R.string.aksi_broadcast),
                                            onClick = onBroadcast,
                                            modifier = Modifier.weight(1f),
                                            compact = true,
                                            ikon = Icons.Outlined.Campaign
                                        )
                                    }

                                    WadahDaftarGrup {
                                        menuMaster.forEachIndexed { index, item ->
                                            BarisMenuGrup(
                                                judul = item.judul,
                                                ikon = item.ikon,
                                                onClick = item.onClick,
                                                containerIkon = item.containerIkon,
                                                tintIkon = item.tintIkon,
                                                tampilPemisah = index < menuMaster.lastIndex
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

    if (uiState.tampilDialogGantiPassword) {
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_ganti_password_judul),
            pesan = "",
            teksKonfirmasi = stringResource(R.string.aksi_simpan),
            onKonfirmasi = viewModel::simpanGantiPassword,
            onBatal = viewModel::tutupDialogGantiPassword,
            sedangMemuat = uiState.sedangGantiPassword
        ) {
            KolomPassword(
                nilai = uiState.passwordLama,
                onNilaiBerubah = viewModel::ubahPasswordLama,
                label = stringResource(R.string.label_password_lama),
                enabled = !uiState.sedangGantiPassword,
                pesanError = uiState.kesalahanPassword["password_lama"]
            )
            KolomPassword(
                nilai = uiState.passwordBaru,
                onNilaiBerubah = viewModel::ubahPasswordBaru,
                label = stringResource(R.string.label_password_baru),
                enabled = !uiState.sedangGantiPassword,
                pesanError = uiState.kesalahanPassword["password_baru"]
            )
            if (!uiState.errorDialogPassword.isNullOrBlank()) {
                Text(
                    text = uiState.errorDialogPassword.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = WarnaMakanYuk.errorText
                )
            }
        }
    }
}
