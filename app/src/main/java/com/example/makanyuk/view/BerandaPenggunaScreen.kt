package com.example.makanyuk.view

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.LocalReducedMotion
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.BerandaPenggunaViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private enum class StatusTampilanBerandaPengguna {
    MEMUAT,
    GAGAL,
    SIAP
}

@Composable
fun BerandaPenggunaScreen(
    nama: String,
    isInstruktur: Boolean,
    onLogout: () -> Unit,
    onPilihTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaPenggunaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val kurangiAnimasi = LocalReducedMotion.current
    val scrollState = rememberScrollState()
    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }
    val paddingScreen = dimensionResource(R.dimen.padding_screen)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val paddingExtraSmall = dimensionResource(R.dimen.padding_extra_small)
    val radiusHero = dimensionResource(R.dimen.radius_hero_bottom)
    val context = LocalContext.current
    val launcherIzinNotifikasi = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {}

    LaunchedEffect(Unit) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            launcherIzinNotifikasi.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.muatData()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val statusTampilan = when {
        uiState.sedangMemuat && uiState.saya == null -> StatusTampilanBerandaPengguna.MEMUAT
        uiState.pesanGagalMuat != null && uiState.saya == null -> StatusTampilanBerandaPengguna.GAGAL
        else -> StatusTampilanBerandaPengguna.SIAP
    }

    LatarKaca(modifier = modifier) {
        AturIkonStatusBar(
            ikonTerang = statusTampilan == StatusTampilanBerandaPengguna.SIAP
        )
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                NavigasiBawah(
                    tabAktif = 0,
                    onPilihTab = onPilihTab
                )
            }
        ) { innerPadding ->
            WadahTarikSegar(
                isRefreshing = uiState.sedangMemuat && uiState.saya != null,
                onRefresh = viewModel::muatData,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                AnimatedContent(
                    targetState = statusTampilan,
                    transitionSpec = { transisiStatusKonten(kurangiAnimasi) },
                    label = "beranda_pengguna_state"
                ) { status ->
                    when (status) {
                        StatusTampilanBerandaPengguna.MEMUAT -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding(),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                SkeletonBerandaPengguna(
                                    modifier = Modifier
                                        .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                        .fillMaxWidth()
                                        .padding(horizontal = paddingScreen, vertical = paddingMedium)
                                )
                            }
                        }

                        StatusTampilanBerandaPengguna.GAGAL -> {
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
                                    onTombolClick = viewModel::muatData
                                )
                            }
                        }

                        StatusTampilanBerandaPengguna.SIAP -> {
                            val saya = uiState.saya
                            val namaTampil = saya?.nama?.ifBlank {
                                uiState.namaSesi.ifBlank { nama }
                            } ?: uiState.namaSesi.ifBlank { nama }
                            val jenisTampil = saya?.jenis ?: stringResource(
                                if (isInstruktur) R.string.peran_instruktur else R.string.peran_asisten
                            )
                            val berjadwal = saya?.berjadwal_hari_ini == true
                            val sudahMengambil = saya?.sudah_mengambil == true
                            val teksStatus = when {
                                sudahMengambil -> stringResource(R.string.status_sudah_mengambil)
                                berjadwal -> stringResource(R.string.status_belum_mengambil)
                                else -> stringResource(R.string.status_tidak_ada_jadwal)
                            }
                            val ikonBg = when {
                                sudahMengambil -> WarnaMakanYuk.pandanBrand
                                berjadwal -> WarnaMakanYuk.statusPendingContainer
                                else -> WarnaMakanYuk.heroTrack
                            }
                            val ikonTint = when {
                                sudahMengambil -> WarnaMakanYuk.onPandanBrand
                                berjadwal -> WarnaMakanYuk.statusPending
                                else -> WarnaMakanYuk.heroOnSurfaceMuted
                            }
                            val ikonStatus = when {
                                sudahMengambil -> Icons.Filled.CheckCircle
                                berjadwal -> Icons.Outlined.Schedule
                                else -> Icons.Outlined.CalendarMonth
                            }
                            val daftarHariTampil = saya?.hari?.takeIf { it.isNotEmpty() }
                                ?.joinToString(", ")
                                ?: stringResource(R.string.label_belum_ada_jadwal)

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
                                                if (!saya?.hari_ini.isNullOrBlank()) {
                                                    Text(
                                                        text = saya?.hari_ini.orEmpty(),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = WarnaMakanYuk.heroOnSurfaceMuted
                                                    )
                                                }
                                                Text(
                                                    text = stringResource(R.string.format_sapaan, namaTampil),
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = WarnaMakanYuk.heroOnSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill)),
                                                color = WarnaMakanYuk.heroCardSurface,
                                                contentColor = WarnaMakanYuk.heroOnSurface
                                            ) {
                                                Text(
                                                    text = jenisTampil,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    modifier = Modifier.padding(
                                                        horizontal = dimensionResource(R.dimen.padding_row_vertical),
                                                        vertical = paddingExtraSmall
                                                    )
                                                )
                                            }
                                        }

                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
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
                                                verticalArrangement = Arrangement.spacedBy(paddingMedium)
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
                                                                color = ikonBg,
                                                                shape = RoundedCornerShape(
                                                                    dimensionResource(R.dimen.radius_icon_box)
                                                                )
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = ikonStatus,
                                                            contentDescription = null,
                                                            tint = ikonTint,
                                                            modifier = Modifier.size(
                                                                dimensionResource(R.dimen.size_icon_small)
                                                            )
                                                        )
                                                    }
                                                    Text(
                                                        text = teksStatus,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = WarnaMakanYuk.heroOnSurface,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                                if (berjadwal && !sudahMengambil) {
                                                    val interactionScan = remember { MutableInteractionSource() }
                                                    Button(
                                                        onClick = { onPilihTab(1) },
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .heightIn(min = dimensionResource(R.dimen.height_button))
                                                            .skalaTekan(enabled = true, interactionSource = interactionScan),
                                                        interactionSource = interactionScan,
                                                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
                                                        colors = ButtonDefaults.buttonColors(
                                                            containerColor = WarnaMakanYuk.pandanBrand,
                                                            contentColor = WarnaMakanYuk.onPandanBrand
                                                        )
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.QrCodeScanner,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
                                                        )
                                                        Spacer(modifier = Modifier.width(paddingSmall))
                                                        Text(
                                                            text = stringResource(R.string.aksi_scan_qr_sekarang),
                                                            style = MaterialTheme.typography.labelLarge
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
                                    verticalArrangement = Arrangement.spacedBy(paddingSmall)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animasiMasukBertahap(index = 0),
                                        horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                                    ) {
                                        KartuKaca(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.label_hari),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = saya?.hari_ini.orEmpty(),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.padding(top = paddingExtraSmall)
                                            )
                                        }
                                        KartuKaca(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.label_berjadwal),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = stringResource(
                                                    if (berjadwal) R.string.status_ya else R.string.status_tidak
                                                ),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (berjadwal) {
                                                    MaterialTheme.colorScheme.secondary
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.padding(top = paddingExtraSmall)
                                            )
                                        }
                                    }

                                    KartuKaca(modifier = Modifier.animasiMasukBertahap(index = 1)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = stringResource(R.string.label_hari_mengajar),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(end = paddingSmall)
                                            )
                                            Text(
                                                text = daftarHariTampil,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.End,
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
