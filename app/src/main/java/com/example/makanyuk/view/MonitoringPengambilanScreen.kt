package com.example.makanyuk.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.FilterMonitoring
import com.example.makanyuk.viewmodel.MonitoringPengambilanViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private enum class StatusTampilanMonitoring {
    MEMUAT,
    GAGAL,
    KOSONG,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitoringPengambilanScreen(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MonitoringPengambilanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val instrukturLabel = stringResource(R.string.peran_instruktur)

    LaunchedEffect(Unit) {
        viewModel.muatData()
    }

    val semuaDaftar = uiState.data?.daftar.orEmpty()
    val daftarTersaring = when (uiState.filter) {
        FilterMonitoring.SEMUA -> semuaDaftar
        FilterMonitoring.BELUM_AMBIL -> semuaDaftar.filter { !it.sudah_mengambil }
        FilterMonitoring.SUDAH_AMBIL -> semuaDaftar.filter { it.sudah_mengambil }
    }

    val statusTampilan = when {
        uiState.sedangMemuat && uiState.data == null -> StatusTampilanMonitoring.MEMUAT
        uiState.pesanGagalMuat != null && uiState.data == null -> StatusTampilanMonitoring.GAGAL
        daftarTersaring.isEmpty() -> StatusTampilanMonitoring.KOSONG
        else -> StatusTampilanMonitoring.SIAP
    }

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_monitoring_pengambilan),
                    onKembali = onKembali,
                    isScrolled = listState.canScrollBackward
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
                        .fillMaxSize()
                        .padding(horizontal = dimensionResource(R.dimen.padding_screen))
                ) {
                    val data = uiState.data
                    if (data != null) {
                        KartuRingkasan(modifier = Modifier.padding(top = paddingSmall)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.format_monitoring_rasio,
                                        data.sudah_mengambil,
                                        data.jumlah_makan_siang
                                    ),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                ChipStatus(
                                    teks = data.hari,
                                    varian = VarianStatusChip.INSTRUKTUR
                                )
                            }
                            Text(
                                text = data.tanggal,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(
                                    top = dimensionResource(R.dimen.padding_extra_small)
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = paddingSmall),
                        horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                    ) {
                        ChipFilter(
                            teks = stringResource(R.string.filter_semua),
                            terpilih = uiState.filter == FilterMonitoring.SEMUA,
                            onClick = { viewModel.pilihFilter(FilterMonitoring.SEMUA) }
                        )
                        ChipFilter(
                            teks = stringResource(R.string.filter_belum_ambil),
                            terpilih = uiState.filter == FilterMonitoring.BELUM_AMBIL,
                            onClick = { viewModel.pilihFilter(FilterMonitoring.BELUM_AMBIL) }
                        )
                        ChipFilter(
                            teks = stringResource(R.string.filter_sudah_ambil),
                            terpilih = uiState.filter == FilterMonitoring.SUDAH_AMBIL,
                            onClick = { viewModel.pilihFilter(FilterMonitoring.SUDAH_AMBIL) }
                        )
                    }

                    PullToRefreshBox(
                        isRefreshing = uiState.sedangMemuat && uiState.data != null,
                        onRefresh = viewModel::muatData,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        AnimatedContent(
                            targetState = statusTampilan,
                            transitionSpec = {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                            },
                            label = "monitoring_pengambilan_state"
                        ) { status ->
                            when (status) {
                                StatusTampilanMonitoring.MEMUAT -> {
                                    SkeletonDaftar()
                                }

                                StatusTampilanMonitoring.GAGAL -> {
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

                                StatusTampilanMonitoring.KOSONG -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val karenaFilter = semuaDaftar.isNotEmpty()
                                        StatusKosong(
                                            ikon = Icons.Outlined.FactCheck,
                                            judul = stringResource(
                                                if (karenaFilter) {
                                                    R.string.pesan_kosong_monitoring_filter_judul
                                                } else {
                                                    R.string.pesan_kosong_monitoring_judul
                                                }
                                            ),
                                            keterangan = stringResource(
                                                if (karenaFilter) {
                                                    R.string.pesan_kosong_monitoring_filter_keterangan
                                                } else {
                                                    R.string.pesan_kosong_monitoring_keterangan
                                                }
                                            )
                                        )
                                    }
                                }

                                StatusTampilanMonitoring.SIAP -> {
                                    LazyColumn(
                                        state = listState,
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            top = paddingMedium,
                                            bottom = paddingMedium
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(
                                            dimensionResource(R.dimen.padding_extra_small)
                                        )
                                    ) {
                                        itemsIndexed(
                                            items = daftarTersaring,
                                            key = { _, item -> item.uname }
                                        ) { index, item ->
                                            val isInstruktur = item.jenis == instrukturLabel
                                            val shape = bentukItemGrup(index, daftarTersaring.size)
                                            Surface(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = shape,
                                                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                                                border = BorderStroke(
                                                    dimensionResource(R.dimen.border_width),
                                                    MaterialTheme.colorScheme.outlineVariant
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(
                                                            min = dimensionResource(
                                                                R.dimen.height_list_row_min
                                                            )
                                                        )
                                                        .padding(
                                                            horizontal = paddingMedium,
                                                            vertical = dimensionResource(
                                                                R.dimen.padding_row_vertical
                                                            )
                                                        ),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(
                                                        paddingMedium
                                                    )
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
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(
                                                            dimensionResource(
                                                                R.dimen.padding_extra_small
                                                            )
                                                        )
                                                    ) {
                                                        Text(
                                                            text = item.nama,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = if (
                                                                item.sudah_mengambil &&
                                                                !item.waktu_ambil.isNullOrBlank()
                                                            ) {
                                                                "${item.jenis} • ${
                                                                    stringResource(
                                                                        R.string.format_waktu_wib,
                                                                        item.waktu_ambil
                                                                    )
                                                                }"
                                                            } else {
                                                                "${item.jenis} • ${item.uname}"
                                                            },
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontFeatureSettings = "tnum"
                                                            ),
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    ChipStatus(
                                                        teks = stringResource(
                                                            if (item.sudah_mengambil) {
                                                                R.string.status_sudah_ambil_ringkas
                                                            } else {
                                                                R.string.status_belum_ambil_ringkas
                                                            }
                                                        ),
                                                        varian = if (item.sudah_mengambil) {
                                                            VarianStatusChip.SUKSES
                                                        } else {
                                                            VarianStatusChip.MENUNGGU
                                                        }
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
        }
    }
}
