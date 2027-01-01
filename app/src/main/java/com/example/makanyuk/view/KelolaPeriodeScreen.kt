package com.example.makanyuk.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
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
import com.example.makanyuk.ui.theme.LocalReducedMotion
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.KelolaPeriodeViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private enum class StatusTampilanKelolaPeriode {
    MEMUAT,
    GAGAL,
    KOSONG,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaPeriodeScreen(
    onKembali: () -> Unit,
    onTambah: () -> Unit,
    onUbah: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanSukses: String? = null,
    onPesanSuksesDikonsumsi: () -> Unit = {},
    viewModel: KelolaPeriodeViewModel = viewModel(factory = PenyediaViewModel.Factory)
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

    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val modePilihAktif = uiState.idTerpilih.isNotEmpty()
    val daftarBolehHapus = uiState.daftar.filter { it.boleh_hapus }
    val semuaTerpilih = daftarBolehHapus.isNotEmpty() &&
        daftarBolehHapus.all { it.periode_id in uiState.idTerpilih }

    BackHandler(enabled = modePilihAktif) {
        viewModel.keluarModePilih()
    }

    val statusTampilan = when {
        uiState.sedangMemuat && uiState.daftar.isEmpty() -> StatusTampilanKelolaPeriode.MEMUAT
        uiState.pesanGagalMuat != null && uiState.daftar.isEmpty() -> StatusTampilanKelolaPeriode.GAGAL
        uiState.daftar.isEmpty() -> StatusTampilanKelolaPeriode.KOSONG
        else -> StatusTampilanKelolaPeriode.SIAP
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
                        judul = stringResource(R.string.judul_kelola_periode),
                        onKembali = onKembali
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
                val kosongTanpaKueri = statusTampilan == StatusTampilanKelolaPeriode.KOSONG &&
                    uiState.kueri.isBlank()
                if (!modePilihAktif && !kosongTanpaKueri) {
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
                        placeholder = stringResource(R.string.pencarian_periode),
                        modifier = Modifier.padding(top = paddingSmall)
                    )

                    WadahTarikSegar(
                        isRefreshing = uiState.sedangMemuat && uiState.daftar.isNotEmpty(),
                        onRefresh = viewModel::muatDaftar,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        val kurangiAnimasi = LocalReducedMotion.current
                        AnimatedContent(
                            targetState = statusTampilan,
                            transitionSpec = { transisiStatusKonten(kurangiAnimasi) },
                            label = "kelola_periode_state"
                        ) { status ->
                            when (status) {
                                StatusTampilanKelolaPeriode.MEMUAT -> SkeletonDaftar()

                                StatusTampilanKelolaPeriode.GAGAL -> {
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

                                StatusTampilanKelolaPeriode.KOSONG -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val adaKueri = uiState.kueri.isNotBlank()
                                        StatusKosong(
                                            ikon = Icons.Outlined.DateRange,
                                            judul = stringResource(
                                                if (adaKueri) {
                                                    R.string.pesan_kosong_pencarian_judul
                                                } else {
                                                    R.string.pesan_kosong_periode_judul
                                                }
                                            ),
                                            keterangan = if (adaKueri) {
                                                stringResource(R.string.pesan_kosong_pencarian_keterangan)
                                            } else {
                                                ""
                                            },
                                            teksTombol = if (adaKueri) null else stringResource(R.string.aksi_tambah),
                                            onTombolClick = if (adaKueri) null else onTambah,
                                            teksTombolSekunder = if (adaKueri) {
                                                stringResource(R.string.aksi_bersihkan_pencarian)
                                            } else {
                                                null
                                            },
                                            onTombolSekunderClick = if (adaKueri) {
                                                { viewModel.ubahKueri("") }
                                            } else {
                                                null
                                            }
                                        )
                                    }
                                }

                                StatusTampilanKelolaPeriode.SIAP -> {
                                    val kurangiAnimasi = LocalReducedMotion.current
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
                                            items = uiState.daftar,
                                            key = { _, item -> item.periode_id }
                                        ) { index, item ->
                                            BarisDaftarKelola(
                                                modifier = if (kurangiAnimasi) Modifier else Modifier.animateItem(),
                                                nama = item.tahun_ajaran,
                                                barisPendukung = item.semester,
                                                ikonAwal = Icons.Outlined.DateRange,
                                                containerAvatar = if (item.aktif) {
                                                    MaterialTheme.colorScheme.secondaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                },
                                                contentAvatar = if (item.aktif) {
                                                    MaterialTheme.colorScheme.onSecondaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                },
                                                onKlikBaris = { onUbah(item.periode_id) },
                                                onAktifkan = if (!item.aktif) {
                                                    { viewModel.mintaAktifkan(item) }
                                                } else {
                                                    null
                                                },
                                                onUbah = { onUbah(item.periode_id) },
                                                onHapus = { viewModel.mintaHapus(item) },
                                                bolehHapus = item.boleh_hapus,
                                                modePilihAktif = modePilihAktif,
                                                terpilih = item.periode_id in uiState.idTerpilih,
                                                onLongClick = { viewModel.mulaiPilih(item) },
                                                onTogglePilih = { viewModel.togglePilih(item) },
                                                chipSamping = if (item.aktif) {
                                                    {
                                                        ChipStatus(
                                                            teks = stringResource(R.string.status_aktif),
                                                            varian = VarianStatusChip.SUKSES
                                                        )
                                                    }
                                                } else {
                                                    null
                                                },
                                                index = index,
                                                total = uiState.daftar.size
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
            pesan = stringResource(
                R.string.dialog_hapus_periode_pesan,
                target.semester,
                target.tahun_ajaran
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

    uiState.targetAktifkan?.let { target ->
        DialogKonfirmasi(
            pesan = stringResource(
                R.string.dialog_aktifkan_periode_pesan,
                target.semester,
                target.tahun_ajaran
            ),
            teksKonfirmasi = stringResource(R.string.aksi_aktifkan),
            onKonfirmasi = viewModel::konfirmasiAktifkan,
            onBatal = viewModel::batalAktifkan,
            sedangMemuat = uiState.sedangMengaktifkan
        )
    }
}
