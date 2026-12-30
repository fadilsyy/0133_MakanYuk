package com.example.makanyuk.view

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.LocalReducedMotion
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.InformasiViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private enum class StatusTampilanInformasi {
    MEMUAT,
    GAGAL,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InformasiScreen(
    nama: String,
    isInstruktur: Boolean,
    onLogout: () -> Unit,
    onPilihTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
    reducedMotion: Boolean = false,
    onUbahReducedMotion: (Boolean) -> Unit = {},
    viewModel: InformasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val kurangiAnimasi = LocalReducedMotion.current
    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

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

    LaunchedEffect(pesan) {
        val teks = pesan
        if (!teks.isNullOrBlank()) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(teks)
            viewModel.hapusPesan()
        }
    }

    val statusTampilan = when {
        uiState.sedangMemuat -> StatusTampilanInformasi.MEMUAT
        uiState.pesanGagalMuat != null -> StatusTampilanInformasi.GAGAL
        else -> StatusTampilanInformasi.SIAP
    }

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.tab_akun),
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
            },
            bottomBar = {
                NavigasiBawah(
                    tabAktif = 2,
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
                AnimatedContent(
                    targetState = statusTampilan,
                    transitionSpec = { transisiStatusKonten(kurangiAnimasi) },
                    label = "informasi_state"
                ) { status ->
                    when (status) {
                        StatusTampilanInformasi.MEMUAT -> {
                            SkeletonForm(
                                modifier = Modifier
                                    .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = dimensionResource(R.dimen.padding_screen),
                                        vertical = paddingMedium
                                    )
                            )
                        }

                        StatusTampilanInformasi.GAGAL -> {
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

                        StatusTampilanInformasi.SIAP -> {
                            val saya = uiState.saya
                            val namaTampil = saya?.nama?.ifBlank { nama } ?: nama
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
                            val varianStatus = if (sudahMengambil) {
                                VarianStatusChip.SUKSES
                            } else {
                                VarianStatusChip.MENUNGGU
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
                                verticalArrangement = Arrangement.spacedBy(
                                    dimensionResource(R.dimen.padding_large)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(paddingMedium)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(paddingMedium)
                                    ) {
                                        AvatarInisial(
                                            nama = namaTampil,
                                            ukuran = dimensionResource(R.dimen.size_avatar_profile),
                                            containerColor = if (instrukturAktif) {
                                                MaterialTheme.colorScheme.secondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.primaryContainer
                                            },
                                            contentColor = if (instrukturAktif) {
                                                MaterialTheme.colorScheme.onSecondaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            }
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(
                                                dimensionResource(R.dimen.padding_extra_small)
                                            )
                                        ) {
                                            Text(
                                                text = namaTampil,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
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
                                    }

                                    WadahDaftarGrup {
                                        BarisInformasi(
                                            label = stringResource(R.string.label_uname),
                                            modifier = Modifier.padding(
                                                horizontal = paddingMedium,
                                                vertical = dimensionResource(R.dimen.padding_row_vertical)
                                            )
                                        ) {
                                            Text(
                                                text = saya?.uname.orEmpty(),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.End
                                            )
                                        }
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = paddingMedium),
                                            thickness = dimensionResource(R.dimen.border_width),
                                            color = WarnaMakanYuk.divider
                                        )
                                        BarisInformasi(
                                            label = stringResource(R.string.label_id_tele),
                                            modifier = Modifier.padding(
                                                horizontal = paddingMedium,
                                                vertical = dimensionResource(R.dimen.padding_row_vertical)
                                            )
                                        ) {
                                            Text(
                                                text = saya?.id_tele.orEmpty(),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.End
                                            )
                                        }
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = paddingMedium),
                                            thickness = dimensionResource(R.dimen.border_width),
                                            color = WarnaMakanYuk.divider
                                        )
                                        BarisInformasi(
                                            label = stringResource(R.string.label_hari_mengajar),
                                            modifier = Modifier.padding(
                                                horizontal = paddingMedium,
                                                vertical = dimensionResource(R.dimen.padding_row_vertical)
                                            )
                                        ) {
                                            Text(
                                                text = daftarHariTampil,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.End
                                            )
                                        }
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = paddingMedium),
                                            thickness = dimensionResource(R.dimen.border_width),
                                            color = WarnaMakanYuk.divider
                                        )
                                        BarisInformasi(
                                            label = stringResource(R.string.label_status_hari_ini),
                                            modifier = Modifier.padding(
                                                horizontal = paddingMedium,
                                                vertical = dimensionResource(R.dimen.padding_row_vertical)
                                            )
                                        ) {
                                            ChipStatus(
                                                teks = teksStatus,
                                                varian = varianStatus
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
                                            nilai = uiState.passwordLama,
                                            onNilaiBerubah = viewModel::ubahPasswordLama,
                                            label = stringResource(R.string.label_password_lama),
                                            enabled = !uiState.sedangMenyimpan,
                                            pesanError = uiState.kesalahanField["password_lama"]
                                        )
                                        KolomPassword(
                                            nilai = uiState.passwordBaru,
                                            onNilaiBerubah = viewModel::ubahPasswordBaru,
                                            label = stringResource(R.string.label_password_baru),
                                            enabled = !uiState.sedangMenyimpan,
                                            pesanError = uiState.kesalahanField["password_baru"]
                                        )
                                        TombolUtama(
                                            teks = stringResource(R.string.aksi_simpan),
                                            onClick = viewModel::mintaGantiPassword,
                                            modifier = Modifier.fillMaxWidth(),
                                            sedangMemuat = uiState.sedangMenyimpan
                                        )
                                    }
                                }

                                WadahDaftarGrup {
                                    BarisPengaturanAnimasi(
                                        aktif = reducedMotion,
                                        onUbah = onUbahReducedMotion
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (uiState.tampilDialogKonfirmasi) {
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_ganti_password_judul),
            pesan = stringResource(R.string.dialog_ganti_password_pesan),
            teksKonfirmasi = stringResource(R.string.aksi_simpan),
            onKonfirmasi = viewModel::konfirmasiGantiPassword,
            onBatal = viewModel::batalGantiPassword
        )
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
    modifier: Modifier = Modifier,
    konten: @Composable () -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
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
