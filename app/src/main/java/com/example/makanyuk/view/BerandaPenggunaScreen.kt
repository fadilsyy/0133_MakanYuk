package com.example.makanyuk.view

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.BerandaPenggunaViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private enum class StatusTampilanBerandaPengguna {
    MEMUAT,
    GAGAL,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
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
    val scrollState = rememberScrollState()
    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }
    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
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
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_beranda),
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
                        label = "beranda_pengguna_state"
                    ) { status ->
                        when (status) {
                            StatusTampilanBerandaPengguna.MEMUAT -> {
                                SkeletonBerandaPengguna(
                                    modifier = Modifier
                                        .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = dimensionResource(R.dimen.padding_screen),
                                            vertical = paddingMedium
                                        )
                                )
                            }

                            StatusTampilanBerandaPengguna.GAGAL -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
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
                                    if (isInstruktur) {
                                        R.string.peran_instruktur
                                    } else {
                                        R.string.peran_asisten
                                    }
                                )
                                val instrukturAktif = jenisTampil == stringResource(R.string.peran_instruktur)
                                val berjadwal = saya?.berjadwal_hari_ini == true
                                val sudahMengambil = saya?.sudah_mengambil == true
                                val teksStatus = when {
                                    sudahMengambil -> stringResource(R.string.status_sudah_mengambil)
                                    berjadwal -> stringResource(R.string.status_belum_mengambil)
                                    else -> stringResource(R.string.status_tidak_ada_jadwal)
                                }
                                val bannerContainer = when {
                                    sudahMengambil -> WarnaMakanYuk.statusSuccessContainer
                                    berjadwal -> WarnaMakanYuk.statusPendingContainer
                                    else -> WarnaMakanYuk.statusNeutralContainer
                                }
                                val bannerBorder = when {
                                    sudahMengambil -> MaterialTheme.colorScheme.secondary
                                    berjadwal -> WarnaMakanYuk.heroBorder
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                                val bannerIconContainer = when {
                                    sudahMengambil -> MaterialTheme.colorScheme.secondary
                                    berjadwal -> MaterialTheme.colorScheme.tertiary
                                    else -> MaterialTheme.colorScheme.outline
                                }
                                val bannerIconTint = when {
                                    sudahMengambil -> MaterialTheme.colorScheme.onSecondary
                                    berjadwal -> MaterialTheme.colorScheme.onTertiary
                                    else -> MaterialTheme.colorScheme.surfaceContainerLowest
                                }
                                val bannerTextColor = when {
                                    sudahMengambil -> WarnaMakanYuk.statusSuccess
                                    berjadwal -> MaterialTheme.colorScheme.onTertiaryContainer
                                    else -> WarnaMakanYuk.statusNeutralContent
                                }
                                val bannerIcon = when {
                                    sudahMengambil -> Icons.Filled.CheckCircle
                                    berjadwal -> Icons.Outlined.Schedule
                                    else -> Icons.Outlined.CalendarMonth
                                }
                                val daftarHariTampil = saya?.hari?.takeIf { it.isNotEmpty() }
                                    ?.joinToString(", ")
                                    ?: stringResource(R.string.label_belum_ada_jadwal)

                                Column(
                                    modifier = Modifier
                                        .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                        .fillMaxWidth()
                                        .verticalScroll(scrollState)
                                        .padding(
                                            horizontal = dimensionResource(R.dimen.padding_screen),
                                            vertical = paddingMedium
                                        ),
                                    verticalArrangement = Arrangement.spacedBy(paddingMedium)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.format_sapaan, namaTampil),
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        ChipStatus(
                                            teks = jenisTampil,
                                            varian = if (instrukturAktif) {
                                                VarianStatusChip.INSTRUKTUR
                                            } else {
                                                VarianStatusChip.ASISTEN
                                            }
                                        )
                                    }

                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
                                        color = bannerContainer,
                                        border = BorderStroke(
                                            dimensionResource(R.dimen.border_width),
                                            bannerBorder
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(paddingMedium),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(paddingMedium)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(dimensionResource(R.dimen.size_avatar_list))
                                                    .background(
                                                        color = bannerIconContainer,
                                                        shape = RoundedCornerShape(
                                                            dimensionResource(R.dimen.radius_icon_box)
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = bannerIcon,
                                                    contentDescription = null,
                                                    tint = bannerIconTint,
                                                    modifier = Modifier.size(
                                                        dimensionResource(R.dimen.size_icon_small)
                                                    )
                                                )
                                            }
                                            Text(
                                                text = teksStatus,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = bannerTextColor,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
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
                                                modifier = Modifier.padding(
                                                    top = dimensionResource(R.dimen.padding_extra_small)
                                                )
                                            )
                                        }
                                        KartuKaca(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = stringResource(R.string.label_jadwal_hari_ini),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Box(
                                                modifier = Modifier.padding(
                                                    top = dimensionResource(R.dimen.padding_extra_small)
                                                )
                                            ) {
                                                ChipStatus(
                                                    teks = stringResource(
                                                        if (berjadwal) R.string.status_ya else R.string.status_tidak
                                                    ),
                                                    varian = if (berjadwal) {
                                                        VarianStatusChip.SUKSES
                                                    } else {
                                                        VarianStatusChip.MENUNGGU
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    KartuKaca {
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
