package com.example.makanyuk.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import com.example.makanyuk.viewmodel.LogBroadcastViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private enum class StatusTampilanLogBroadcast {
    MEMUAT,
    GAGAL,
    KOSONG,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogBroadcastScreen(
    onKembali: () -> Unit,
    onTambah: () -> Unit,
    onUbah: (Int) -> Unit,
    modifier: Modifier = Modifier,
    pesanSukses: String? = null,
    onPesanSuksesDikonsumsi: () -> Unit = {},
    viewModel: LogBroadcastViewModel = viewModel(factory = PenyediaViewModel.Factory)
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

    val daftarFilter = listOf(
        1 to stringResource(R.string.filter_1_bulan),
        3 to stringResource(R.string.filter_3_bulan),
        6 to stringResource(R.string.filter_6_bulan),
        12 to stringResource(R.string.filter_12_bulan),
        24 to stringResource(R.string.filter_24_bulan)
    )

    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val statusTampilan = when {
        uiState.sedangMemuat && uiState.daftarLog.isEmpty() -> StatusTampilanLogBroadcast.MEMUAT
        uiState.pesanGagalMuat != null && uiState.daftarLog.isEmpty() -> StatusTampilanLogBroadcast.GAGAL
        uiState.daftarLog.isEmpty() -> StatusTampilanLogBroadcast.KOSONG
        else -> StatusTampilanLogBroadcast.SIAP
    }

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_log_broadcast),
                    onKembali = onKembali,
                    isScrolled = listState.canScrollBackward
                )
            },
            snackbarHost = {
                PesanHost(hostState = snackbarHostState)
            },
            floatingActionButton = {
                TombolTambah(onClick = onTambah)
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
                        placeholder = stringResource(R.string.pencarian_log),
                        modifier = Modifier.padding(top = paddingSmall)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = paddingSmall),
                        horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                    ) {
                        daftarFilter.forEach { (bulan, label) ->
                            ChipFilter(
                                teks = label,
                                terpilih = uiState.bulanTerpilih == bulan,
                                onClick = { viewModel.pilihBulan(bulan) }
                            )
                        }
                    }

                    PullToRefreshBox(
                        isRefreshing = uiState.sedangMemuat && uiState.daftarLog.isNotEmpty(),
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
                            label = "log_broadcast_state"
                        ) { status ->
                            when (status) {
                                StatusTampilanLogBroadcast.MEMUAT -> {
                                    SkeletonDaftar()
                                }

                                StatusTampilanLogBroadcast.GAGAL -> {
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

                                StatusTampilanLogBroadcast.KOSONG -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val adaFilter = uiState.kueri.isNotBlank() ||
                                            uiState.bulanTerpilih != null
                                        StatusKosong(
                                            ikon = Icons.Outlined.History,
                                            judul = stringResource(
                                                if (adaFilter) {
                                                    R.string.pesan_kosong_pencarian_judul
                                                } else {
                                                    R.string.pesan_kosong_log_judul
                                                }
                                            ),
                                            keterangan = stringResource(
                                                if (adaFilter) {
                                                    R.string.pesan_kosong_pencarian_keterangan
                                                } else {
                                                    R.string.pesan_kosong_log_keterangan
                                                }
                                            )
                                        )
                                    }
                                }

                                StatusTampilanLogBroadcast.SIAP -> {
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
                                            items = uiState.daftarLog,
                                            key = { _, log -> log.id_log }
                                        ) { index, log ->
                                            val penerima = log.nama?.takeIf { it.isNotBlank() }
                                                ?: log.uname
                                            BarisDaftarKelola(
                                                nama = penerima,
                                                barisPendukung = log.waktu_kirim,
                                                barisPendukungTabular = true,
                                                barisTambahan = log.keterangan,
                                                onKlikBaris = { onUbah(log.id_log) },
                                                onUbah = { onUbah(log.id_log) },
                                                onHapus = { viewModel.mintaHapus(log) },
                                                containerAvatar = MaterialTheme.colorScheme.secondaryContainer,
                                                contentAvatar = MaterialTheme.colorScheme.onSecondaryContainer,
                                                index = index,
                                                total = uiState.daftarLog.size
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
        val penerima = target.nama?.takeIf { it.isNotBlank() } ?: target.uname
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_hapus_judul),
            pesan = stringResource(
                R.string.dialog_hapus_log_pesan,
                penerima,
                target.waktu_kirim
            ),
            teksKonfirmasi = stringResource(R.string.aksi_hapus),
            onKonfirmasi = viewModel::konfirmasiHapus,
            onBatal = viewModel::batalHapus,
            destruktif = true,
            sedangMemuat = uiState.sedangMenghapus
        )
    }
}
