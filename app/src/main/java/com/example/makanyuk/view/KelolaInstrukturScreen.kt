package com.example.makanyuk.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CoPresent
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.KelolaInstrukturViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private enum class StatusTampilanKelolaInstruktur {
    MEMUAT,
    GAGAL,
    KOSONG,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaInstrukturScreen(
    onKembali: () -> Unit,
    onImporCsv: () -> Unit,
    onTambah: () -> Unit,
    onUbah: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanSukses: String? = null,
    onPesanSuksesDikonsumsi: () -> Unit = {},
    viewModel: KelolaInstrukturViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.muatDaftar()
    }

    LaunchedEffect(pesanSukses) {
        if (!pesanSukses.isNullOrBlank()) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(pesanSukses)
            onPesanSuksesDikonsumsi()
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

    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val modePilihAktif = uiState.idTerpilih.isNotEmpty()
    val daftarBolehHapus = uiState.daftarInstruktur.filter { it.boleh_hapus }
    val semuaTerpilih = daftarBolehHapus.isNotEmpty() &&
        daftarBolehHapus.all { it.uname in uiState.idTerpilih }

    BackHandler(enabled = modePilihAktif) {
        viewModel.keluarModePilih()
    }

    val statusTampilan = when {
        uiState.sedangMemuat && uiState.daftarInstruktur.isEmpty() -> StatusTampilanKelolaInstruktur.MEMUAT
        uiState.pesanGagalMuat != null && uiState.daftarInstruktur.isEmpty() -> StatusTampilanKelolaInstruktur.GAGAL
        uiState.daftarInstruktur.isEmpty() -> StatusTampilanKelolaInstruktur.KOSONG
        else -> StatusTampilanKelolaInstruktur.SIAP
    }

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                if (modePilihAktif) {
                    AppBarModePilih(
                        jumlahTerpilih = uiState.idTerpilih.size,
                        semuaTerpilih = semuaTerpilih,
                        sedangMemuat = uiState.sedangMenghapus,
                        onBatal = viewModel::keluarModePilih,
                        onTogglePilihSemua = viewModel::togglePilihSemua
                    )
                } else {
                    AppBarKelola(
                        judul = stringResource(R.string.judul_kelola_instruktur),
                        onKembali = onKembali,
                        isScrolled = listState.canScrollBackward,
                        actions = {
                            IconButton(
                                onClick = onImporCsv,
                                modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.UploadFile,
                                    contentDescription = stringResource(R.string.cd_impor_csv)
                                )
                            }
                        }
                    )
                }
            },
            bottomBar = {
                if (modePilihAktif) {
                    BarBawahHapus(
                        jumlahTerpilih = uiState.idTerpilih.size,
                        sedangMenghapus = uiState.sedangMenghapus,
                        onHapus = viewModel::mintaHapusBanyak
                    )
                }
            },
            snackbarHost = {
                PesanHost(hostState = snackbarHostState)
            },
            floatingActionButton = {
                if (!modePilihAktif) {
                    TombolTambah(onClick = onTambah)
                }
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
                        .fillMaxSize()
                        .padding(horizontal = dimensionResource(R.dimen.padding_screen))
                ) {
                    KolomPencarian(
                        nilai = uiState.kueri,
                        onNilaiBerubah = viewModel::ubahKueri,
                        placeholder = stringResource(R.string.pencarian_instruktur),
                        modifier = Modifier.padding(top = paddingSmall)
                    )

                    WadahTarikSegar(
                        isRefreshing = uiState.sedangMemuat && uiState.daftarInstruktur.isNotEmpty(),
                        onRefresh = viewModel::muatDaftar,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        AnimatedContent(
                            targetState = statusTampilan,
                            transitionSpec = {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                            },
                            label = "kelola_instruktur_state"
                        ) { status ->
                            when (status) {
                                StatusTampilanKelolaInstruktur.MEMUAT -> {
                                    SkeletonDaftar()
                                }

                                StatusTampilanKelolaInstruktur.GAGAL -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        StatusKosong(
                                            ikon = Icons.Outlined.ErrorOutline,
                                            judul = stringResource(R.string.pesan_gagal_memuat_judul),
                                            keterangan = uiState.pesanGagalMuat.orEmpty(),
                                            teksTombol = stringResource(R.string.aksi_coba_lagi),
                                            onTombolClick = viewModel::muatDaftar
                                        )
                                    }
                                }

                                StatusTampilanKelolaInstruktur.KOSONG -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val adaKueri = uiState.kueri.isNotBlank()
                                        StatusKosong(
                                            ikon = Icons.Outlined.CoPresent,
                                            judul = stringResource(
                                                if (adaKueri) {
                                                    R.string.pesan_kosong_pencarian_judul
                                                } else {
                                                    R.string.pesan_kosong_instruktur_judul
                                                }
                                            ),
                                            keterangan = stringResource(
                                                if (adaKueri) {
                                                    R.string.pesan_kosong_pencarian_keterangan
                                                } else {
                                                    R.string.pesan_kosong_instruktur_keterangan
                                                }
                                            )
                                        )
                                    }
                                }

                                StatusTampilanKelolaInstruktur.SIAP -> {
                                    LazyColumn(
                                        state = listState,
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            top = paddingMedium,
                                            bottom = dimensionResource(R.dimen.padding_list_bottom)
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.padding_extra_small)
                                        )
                                    ) {
                                        itemsIndexed(
                                            items = uiState.daftarInstruktur,
                                            key = { _, instruktur -> instruktur.uname }
                                        ) { index, instruktur ->
                                            BarisDaftarKelola(
                                                nama = instruktur.nama,
                                                barisPendukung = "${instruktur.uname} • ${instruktur.id_tele}",
                                                onKlikBaris = { onUbah(instruktur.uname) },
                                                onUbah = { onUbah(instruktur.uname) },
                                                onResetPassword = { viewModel.mintaResetPassword(instruktur) },
                                                onHapus = { viewModel.mintaHapus(instruktur) },
                                                bolehHapus = instruktur.boleh_hapus,
                                                modePilihAktif = modePilihAktif,
                                                terpilih = instruktur.uname in uiState.idTerpilih,
                                                onLongClick = { viewModel.mulaiPilih(instruktur) },
                                                onTogglePilih = { viewModel.togglePilih(instruktur) },
                                                chipSamping = if (!instruktur.status.equals("Aktif", ignoreCase = true)) {
                                                    {
                                                        ChipStatus(
                                                            teks = stringResource(R.string.status_nonaktif),
                                                            varian = VarianStatusChip.MENUNGGU
                                                        )
                                                    }
                                                } else {
                                                    null
                                                },
                                                containerAvatar = MaterialTheme.colorScheme.secondaryContainer,
                                                contentAvatar = MaterialTheme.colorScheme.onSecondaryContainer,
                                                index = index,
                                                total = uiState.daftarInstruktur.size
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

    uiState.targetHapus?.let { target ->
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_hapus_judul),
            pesan = stringResource(
                R.string.dialog_hapus_instruktur_pesan,
                target.nama,
                target.uname
            ),
            teksKonfirmasi = stringResource(R.string.aksi_hapus),
            onKonfirmasi = viewModel::konfirmasiHapus,
            onBatal = viewModel::batalHapus,
            destruktif = true,
            sedangMemuat = uiState.sedangMenghapus
        )
    }

    if (uiState.konfirmasiHapusBanyak) {
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_hapus_judul),
            pesan = stringResource(
                R.string.dialog_hapus_banyak_data_pesan,
                uiState.idTerpilih.size
            ),
            teksKonfirmasi = stringResource(R.string.aksi_hapus),
            onKonfirmasi = viewModel::konfirmasiHapusBanyak,
            onBatal = viewModel::batalHapus,
            destruktif = true,
            sedangMemuat = uiState.sedangMenghapus
        )
    }

    uiState.targetReset?.let { target ->
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_reset_password_judul),
            pesan = stringResource(
                R.string.dialog_reset_password_pesan,
                target.nama,
                target.uname
            ),
            teksKonfirmasi = stringResource(R.string.aksi_simpan),
            onKonfirmasi = viewModel::konfirmasiResetPassword,
            onBatal = viewModel::batalResetPassword,
            sedangMemuat = uiState.sedangReset
        ) {
            KolomPassword(
                nilai = uiState.passwordBaru,
                onNilaiBerubah = viewModel::ubahPasswordBaru,
                label = stringResource(R.string.label_password_baru),
                enabled = !uiState.sedangReset,
                pesanError = uiState.errorPasswordBaru
            )
            if (!uiState.errorDialogReset.isNullOrBlank()) {
                Text(
                    text = uiState.errorDialogReset.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = WarnaMakanYuk.errorText
                )
            }
        }
    }
}
