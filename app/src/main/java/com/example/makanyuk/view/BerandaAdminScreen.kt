package com.example.makanyuk.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.PenerimaHariIniModel
import com.example.makanyuk.modeldata.RingkasanModel
import com.example.makanyuk.ui.theme.LocalReducedMotion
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
    unameAdmin: String = "",
    reducedMotion: Boolean = false,
    onUbahReducedMotion: (Boolean) -> Unit = {},
    viewModel: BerandaAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val kurangiAnimasi = LocalReducedMotion.current
    val snackbarHostState = remember { SnackbarHostState() }
    var tabAktif by rememberSaveable { mutableIntStateOf(0) }
    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = tabAktif != 0) {
        tabAktif = 0
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.muatRingkasan()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(pesan) {
        val teks = pesan
        if (!teks.isNullOrBlank()) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(teks)
            viewModel.hapusPesan()
        }
    }

    val namaTampil = uiState.nama.ifBlank { namaAdmin }
    val statusTampilan = when {
        uiState.sedangMemuat && uiState.ringkasan == null -> StatusTampilanBerandaAdmin.MEMUAT
        uiState.pesanGagalMuat != null && uiState.ringkasan == null -> StatusTampilanBerandaAdmin.GAGAL
        else -> StatusTampilanBerandaAdmin.SIAP
    }

    val menuHarian = listOf(
        ItemMenuGrupAdmin(
            judul = stringResource(R.string.judul_qr_harian),
            ikon = Icons.Outlined.QrCode2,
            containerIkon = MaterialTheme.colorScheme.secondaryContainer,
            tintIkon = MaterialTheme.colorScheme.onSecondaryContainer,
            onClick = onQrHarian
        ),
        ItemMenuGrupAdmin(
            judul = stringResource(R.string.judul_broadcast),
            ikon = Icons.Outlined.Campaign,
            containerIkon = WarnaMakanYuk.statusPendingContainer,
            tintIkon = WarnaMakanYuk.statusPending,
            onClick = onBroadcast
        ),
        ItemMenuGrupAdmin(
            judul = stringResource(R.string.judul_pengambilan_hari_ini),
            ikon = Icons.Outlined.FactCheck,
            containerIkon = MaterialTheme.colorScheme.surfaceContainerLow,
            tintIkon = MaterialTheme.colorScheme.onSurface,
            onClick = onPengambilanHariIni
        ),
        ItemMenuGrupAdmin(
            judul = stringResource(R.string.judul_log_broadcast),
            ikon = Icons.Outlined.History,
            containerIkon = MaterialTheme.colorScheme.surfaceContainerLow,
            tintIkon = MaterialTheme.colorScheme.onSurface,
            onClick = onLogBroadcast
        )
    )

    val menuData = buildList {
        if (isSuperAdmin) {
            add(
                ItemMenuGrupAdmin(
                    judul = stringResource(R.string.judul_kelola_admin),
                    ikon = Icons.Outlined.AdminPanelSettings,
                    containerIkon = MaterialTheme.colorScheme.secondaryContainer,
                    tintIkon = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onKelolaAdmin
                )
            )
        }
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_kelola_asisten),
                ikon = Icons.Outlined.Groups,
                containerIkon = MaterialTheme.colorScheme.surfaceContainerLow,
                tintIkon = MaterialTheme.colorScheme.onSurface,
                onClick = onKelolaAsisten
            )
        )
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_kelola_instruktur),
                ikon = Icons.Outlined.CoPresent,
                containerIkon = MaterialTheme.colorScheme.surfaceContainerLow,
                tintIkon = MaterialTheme.colorScheme.onSurface,
                onClick = onKelolaInstruktur
            )
        )
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_kelola_jadwal),
                ikon = Icons.Outlined.CalendarMonth,
                containerIkon = MaterialTheme.colorScheme.surfaceContainerLow,
                tintIkon = MaterialTheme.colorScheme.onSurface,
                onClick = onKelolaJadwal
            )
        )
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_kelola_matakuliah),
                ikon = Icons.Outlined.MenuBook,
                containerIkon = MaterialTheme.colorScheme.surfaceContainerLow,
                tintIkon = MaterialTheme.colorScheme.onSurface,
                onClick = onKelolaMatakuliah
            )
        )
        add(
            ItemMenuGrupAdmin(
                judul = stringResource(R.string.judul_kelola_periode),
                ikon = Icons.Outlined.DateRange,
                containerIkon = MaterialTheme.colorScheme.surfaceContainerLow,
                tintIkon = MaterialTheme.colorScheme.onSurface,
                onClick = onKelolaPeriode
            )
        )
    }

    LatarKaca(modifier = modifier) {
        AturIkonStatusBar(
            ikonTerang = tabAktif == 0 && statusTampilan == StatusTampilanBerandaAdmin.SIAP
        )
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                NavigasiBawahAdmin(
                    tabAktif = tabAktif,
                    onPilihTab = { tabAktif = it }
                )
            },
            snackbarHost = {
                PesanHost(hostState = snackbarHostState)
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                AnimatedContent(
                    targetState = tabAktif,
                    transitionSpec = {
                        fadeIn(tween(DURASI_KELUAR_MS)) togetherWith fadeOut(tween(DURASI_KELUAR_MS))
                    },
                    label = "admin_tab_content"
                ) { tab ->
                    when (tab) {
                        0 -> WadahTarikSegar(
                            isRefreshing = uiState.sedangMemuat && uiState.ringkasan != null,
                            onRefresh = viewModel::muatRingkasan,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            AnimatedContent(
                                targetState = statusTampilan,
                                transitionSpec = { transisiStatusKonten(kurangiAnimasi) },
                                label = "beranda_admin_state"
                            ) { status ->
                                when (status) {
                                    StatusTampilanBerandaAdmin.MEMUAT -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .statusBarsPadding(),
                                            contentAlignment = Alignment.TopCenter
                                        ) {
                                            SkeletonBerandaAdmin(
                                                modifier = Modifier
                                                    .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                                    .fillMaxWidth()
                                                    .padding(
                                                        horizontal = dimensionResource(R.dimen.padding_screen),
                                                        vertical = dimensionResource(R.dimen.padding_medium)
                                                    )
                                            )
                                        }
                                    }

                                    StatusTampilanBerandaAdmin.GAGAL -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .statusBarsPadding(),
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
                                        KontenTabBerandaAdmin(
                                            namaTampil = namaTampil,
                                            isSuperAdmin = isSuperAdmin,
                                            ringkasan = uiState.ringkasan,
                                            onPengambilanHariIni = onPengambilanHariIni,
                                            onQrHarian = onQrHarian,
                                            onBroadcast = onBroadcast
                                        )
                                    }
                                }
                            }
                        }

                        1 -> KontenTabMenuAdmin(
                            judul = stringResource(R.string.tab_harian),
                            daftarMenu = menuHarian
                        )

                        2 -> KontenTabMenuAdmin(
                            judul = stringResource(R.string.tab_data),
                            daftarMenu = menuData
                        )

                        else -> KontenTabAkunAdmin(
                            judul = stringResource(R.string.tab_akun),
                            namaTampil = namaTampil,
                            uname = unameAdmin,
                            isSuperAdmin = isSuperAdmin,
                            reducedMotion = reducedMotion,
                            onUbahReducedMotion = onUbahReducedMotion,
                            onGantiPassword = viewModel::bukaDialogGantiPassword,
                            onLogout = { tampilDialogLogout = true }
                        )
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
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = viewModel::tutupDialogGantiPassword,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(
                topStart = dimensionResource(R.dimen.radius_extra_large),
                topEnd = dimensionResource(R.dimen.radius_extra_large)
            )
        ) {
            val paddingMedium = dimensionResource(R.dimen.padding_medium)
            val paddingSmall = dimensionResource(R.dimen.padding_small)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(
                        start = paddingMedium,
                        end = paddingMedium,
                        bottom = dimensionResource(R.dimen.padding_large)
                    ),
                verticalArrangement = Arrangement.spacedBy(paddingMedium)
            ) {
                Text(
                    text = stringResource(R.string.dialog_ganti_password_judul),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                ) {
                    TombolSekunder(
                        teks = stringResource(R.string.aksi_batal),
                        onClick = viewModel::tutupDialogGantiPassword,
                        enabled = !uiState.sedangGantiPassword,
                        modifier = Modifier.weight(1f),
                        compact = true
                    )
                    TombolUtama(
                        teks = stringResource(R.string.aksi_simpan),
                        onClick = viewModel::simpanGantiPassword,
                        sedangMemuat = uiState.sedangGantiPassword,
                        modifier = Modifier.weight(1f),
                        compact = true
                    )
                }
            }
        }
    }
}

@Composable
private fun KontenTabBerandaAdmin(
    namaTampil: String,
    isSuperAdmin: Boolean,
    ringkasan: RingkasanModel?,
    onPengambilanHariIni: () -> Unit,
    onQrHarian: () -> Unit,
    onBroadcast: () -> Unit
) {
    val kurangiAnimasi = LocalReducedMotion.current
    val scrollState = rememberScrollState()
    val paddingScreen = dimensionResource(R.dimen.padding_screen)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val paddingExtraSmall = dimensionResource(R.dimen.padding_extra_small)
    val radiusHero = dimensionResource(R.dimen.radius_hero_bottom)

    val total = ringkasan?.jumlah_makan_siang ?: 0
    val sudah = ringkasan?.sudah_mengambil ?: 0
    val belum = ringkasan?.belum_mengambil ?: 0
    val targetProgres = if (total > 0) (sudah.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val progres by animateFloatAsState(
        targetValue = targetProgres,
        animationSpec = if (kurangiAnimasi) {
            tween(DURASI_KELUAR_MS)
        } else {
            spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
        },
        label = "progres_porsi"
    )
    val previewPenerima = ringkasan?.daftar_penerima.orEmpty().take(4)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(bottom = dimensionResource(R.dimen.padding_large)),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Full-Bleed Espresso Hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = WarnaMakanYuk.heroSurface,
                    shape = RoundedCornerShape(
                        bottomStart = radiusHero,
                        bottomEnd = radiusHero
                    )
                )
                .statusBarsPadding()
                .padding(
                    start = paddingScreen,
                    end = paddingScreen,
                    top = paddingMedium,
                    bottom = dimensionResource(R.dimen.padding_large)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = dimensionResource(R.dimen.width_content_max))
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(paddingMedium)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = paddingSmall)
                    ) {
                        val subInfo = buildList {
                            ringkasan?.hari?.takeIf { it.isNotBlank() }?.let { add(it) }
                            if (!ringkasan?.semester.isNullOrBlank() && !ringkasan?.tahun_ajaran.isNullOrBlank()) {
                                add(
                                    stringResource(
                                        R.string.format_periode,
                                        ringkasan?.semester.orEmpty(),
                                        ringkasan?.tahun_ajaran.orEmpty()
                                    )
                                )
                            }
                        }.joinToString(" • ")
                        if (subInfo.isNotBlank()) {
                            Text(
                                text = subInfo,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarnaMakanYuk.heroOnSurfaceMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = stringResource(R.string.format_sapaan, namaTampil),
                            style = MaterialTheme.typography.titleLarge,
                            color = WarnaMakanYuk.heroOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                        color = WarnaMakanYuk.heroCardSurface,
                        contentColor = WarnaMakanYuk.heroOnSurface
                    ) {
                        Text(
                            text = stringResource(
                                if (isSuperAdmin) R.string.peran_super_admin else R.string.peran_admin
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.padding_row_vertical),
                                vertical = paddingExtraSmall
                            )
                        )
                    }
                }

                // Kartu Ringkasan Hero interaktif
                val interactionHero = remember { MutableInteractionSource() }
                Surface(
                    onClick = onPengambilanHariIni,
                    modifier = Modifier
                        .fillMaxWidth()
                        .skalaTekan(enabled = true, interactionSource = interactionHero),
                    interactionSource = interactionHero,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
                    color = WarnaMakanYuk.heroCardSurface,
                    border = BorderStroke(
                        dimensionResource(R.dimen.border_width),
                        WarnaMakanYuk.heroBorder
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(paddingMedium),
                        verticalArrangement = Arrangement.spacedBy(paddingSmall)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.beranda_makan_siang_judul),
                                style = MaterialTheme.typography.labelLarge,
                                color = WarnaMakanYuk.heroOnSurfaceMuted
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = null,
                                tint = WarnaMakanYuk.inversePrimary,
                                modifier = Modifier.size(dimensionResource(R.dimen.size_icon_chip))
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                        ) {
                            AngkaBergulir(
                                nilai = total,
                                style = MaterialTheme.typography.displaySmall,
                                color = WarnaMakanYuk.heroOnSurface
                            )
                            Text(
                                text = stringResource(R.string.beranda_porsi),
                                style = MaterialTheme.typography.bodyLarge,
                                color = WarnaMakanYuk.heroOnSurfaceMuted,
                                modifier = Modifier.padding(bottom = paddingExtraSmall)
                            )
                        }

                        // Progress Bar Hijau Pandan
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.height_progress_bar))
                                .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_pill)))
                                .background(WarnaMakanYuk.heroTrack)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progres)
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_pill)))
                                    .background(WarnaMakanYuk.pandanBrand)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(dimensionResource(R.dimen.size_status_dot))
                                        .background(
                                            WarnaMakanYuk.pandanBrand,
                                            RoundedCornerShape(dimensionResource(R.dimen.radius_pill))
                                        )
                                )
                                Text(
                                    text = stringResource(R.string.status_sudah_ambil_ringkas),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarnaMakanYuk.heroOnSurfaceMuted
                                )
                                AngkaBergulir(
                                    nilai = sudah,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarnaMakanYuk.heroOnSurface
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(dimensionResource(R.dimen.size_status_dot))
                                        .background(
                                            WarnaMakanYuk.heroOnSurfaceMuted,
                                            RoundedCornerShape(dimensionResource(R.dimen.radius_pill))
                                        )
                                )
                                Text(
                                    text = stringResource(R.string.status_belum_ambil_ringkas),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = WarnaMakanYuk.heroOnSurfaceMuted
                                )
                                AngkaBergulir(
                                    nilai = belum,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WarnaMakanYuk.heroOnSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .widthIn(max = dimensionResource(R.dimen.width_content_max))
                .fillMaxWidth()
                .padding(horizontal = paddingScreen, vertical = paddingMedium),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .animasiMasukBertahap(index = 0),
                horizontalArrangement = Arrangement.spacedBy(paddingSmall)
            ) {
                KartuAksiCepatAdmin(
                    judul = stringResource(R.string.aksi_qr_harian),
                    ikon = Icons.Outlined.QrCode2,
                    containerIkon = MaterialTheme.colorScheme.secondaryContainer,
                    tintIkon = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = onQrHarian,
                    modifier = Modifier.weight(1f)
                )
                KartuAksiCepatAdmin(
                    judul = stringResource(R.string.aksi_broadcast),
                    ikon = Icons.Outlined.Campaign,
                    containerIkon = MaterialTheme.colorScheme.surfaceContainerLow,
                    tintIkon = MaterialTheme.colorScheme.onSurface,
                    onClick = onBroadcast,
                    modifier = Modifier.weight(1f)
                )
            }

            if (previewPenerima.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animasiMasukBertahap(index = 1),
                    verticalArrangement = Arrangement.spacedBy(paddingSmall)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = paddingExtraSmall),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.label_status_terbaru),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.aksi_lihat_semua),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_small)))
                                .clickable(onClick = onPengambilanHariIni)
                                .padding(horizontal = paddingSmall, vertical = paddingExtraSmall)
                        )
                    }
                    WadahDaftarGrup {
                        previewPenerima.forEachIndexed { index, item ->
                            BarisPreviewPenerima(
                                item = item,
                                tampilPemisah = index < previewPenerima.lastIndex
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuAksiCepatAdmin(
    judul: String,
    ikon: ImageVector,
    containerIkon: Color,
    tintIkon: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    KartuKaca(modifier = modifier, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.size_avatar_list))
                    .background(
                        color = containerIkon,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_icon_box))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    tint = tintIkon,
                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
                )
            }
            Text(
                text = judul,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BarisPreviewPenerima(
    item: PenerimaHariIniModel,
    tampilPemisah: Boolean
) {
    val labelInstruktur = stringResource(R.string.peran_instruktur)
    val isInstruktur = item.jenis.equals(labelInstruktur, ignoreCase = true)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val keterangan = if (item.sudah_mengambil && !item.waktu_ambil.isNullOrBlank()) {
        "${item.jenis} • ${stringResource(R.string.format_waktu_wib, item.waktu_ambil)}"
    } else {
        item.jenis
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = paddingMedium,
                    vertical = dimensionResource(R.dimen.padding_row_vertical)
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(paddingMedium)
        ) {
            AvatarInisial(
                nama = item.nama,
                containerColor = if (isInstruktur) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                contentColor = if (isInstruktur) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                }
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.nama,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = keterangan,
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ChipStatus(
                teks = stringResource(
                    if (item.sudah_mengambil) R.string.status_sudah_ambil_ringkas else R.string.status_belum_ambil_ringkas
                ),
                varian = if (item.sudah_mengambil) VarianStatusChip.SUKSES else VarianStatusChip.MENUNGGU
            )
        }
        if (tampilPemisah) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = paddingMedium),
                thickness = dimensionResource(R.dimen.border_width),
                color = WarnaMakanYuk.divider
            )
        }
    }
}

@Composable
private fun KontenTabMenuAdmin(
    judul: String,
    daftarMenu: List<ItemMenuGrupAdmin>
) {
    val scrollState = rememberScrollState()
    val paddingScreen = dimensionResource(R.dimen.padding_screen)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = dimensionResource(R.dimen.width_content_max))
                .fillMaxWidth()
                .padding(horizontal = paddingScreen, vertical = paddingMedium),
            verticalArrangement = Arrangement.spacedBy(paddingMedium)
        ) {
            Text(
                text = judul,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            WadahDaftarGrup(modifier = Modifier.animasiMasukBertahap(index = 0)) {
                daftarMenu.forEachIndexed { index, item ->
                    BarisMenuGrup(
                        judul = item.judul,
                        ikon = item.ikon,
                        onClick = item.onClick,
                        containerIkon = item.containerIkon,
                        tintIkon = item.tintIkon,
                        tampilPemisah = index < daftarMenu.lastIndex
                    )
                }
            }
        }
    }
}

@Composable
private fun KontenTabAkunAdmin(
    judul: String,
    namaTampil: String,
    uname: String,
    isSuperAdmin: Boolean,
    reducedMotion: Boolean,
    onUbahReducedMotion: (Boolean) -> Unit,
    onGantiPassword: () -> Unit,
    onLogout: () -> Unit
) {
    val scrollState = rememberScrollState()
    val paddingScreen = dimensionResource(R.dimen.padding_screen)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = dimensionResource(R.dimen.width_content_max))
                .fillMaxWidth()
                .padding(horizontal = paddingScreen, vertical = paddingMedium),
            verticalArrangement = Arrangement.spacedBy(paddingMedium)
        ) {
            Text(
                text = judul,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            KartuKaca(modifier = Modifier.animasiMasukBertahap(index = 0)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(paddingMedium)
                ) {
                    AvatarInisial(
                        nama = namaTampil,
                        ukuran = dimensionResource(R.dimen.size_avatar_profile),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
                    ) {
                        Text(
                            text = namaTampil,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (uname.isNotBlank()) {
                            Text(
                                text = uname,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) {
                            Text(
                                text = stringResource(
                                    if (isSuperAdmin) R.string.peran_super_admin else R.string.peran_admin
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(
                                    horizontal = paddingSmall,
                                    vertical = dimensionResource(R.dimen.padding_extra_small)
                                )
                            )
                        }
                    }
                }
            }

            WadahDaftarGrup(modifier = Modifier.animasiMasukBertahap(index = 1)) {
                BarisMenuGrup(
                    judul = stringResource(R.string.informasi_ganti_password),
                    ikon = Icons.Outlined.LockReset,
                    onClick = onGantiPassword,
                    containerIkon = MaterialTheme.colorScheme.surfaceContainerLow,
                    tintIkon = MaterialTheme.colorScheme.onSurface,
                    tampilPemisah = true
                )
                BarisPengaturanAnimasi(
                    aktif = reducedMotion,
                    onUbah = onUbahReducedMotion
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = paddingMedium),
                    thickness = dimensionResource(R.dimen.border_width),
                    color = WarnaMakanYuk.divider
                )
                BarisMenuGrup(
                    judul = stringResource(R.string.aksi_keluar),
                    ikon = Icons.AutoMirrored.Outlined.Logout,
                    onClick = onLogout,
                    containerIkon = MaterialTheme.colorScheme.errorContainer,
                    tintIkon = WarnaMakanYuk.errorText,
                    tampilPemisah = false
                )
            }
        }
    }
}
