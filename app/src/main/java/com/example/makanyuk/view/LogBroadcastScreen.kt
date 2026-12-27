package com.example.makanyuk.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.FilterLogBroadcast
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
    modifier: Modifier = Modifier,
    viewModel: LogBroadcastViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.muatDaftar()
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
        FilterLogBroadcast.SEMUA to stringResource(R.string.filter_semua),
        FilterLogBroadcast.SATU_BULAN to stringResource(R.string.filter_1_bulan),
        FilterLogBroadcast.TIGA_BULAN to stringResource(R.string.filter_3_bulan),
        FilterLogBroadcast.ENAM_BULAN to stringResource(R.string.filter_6_bulan),
        FilterLogBroadcast.DUA_BELAS_BULAN to stringResource(R.string.filter_12_bulan),
        FilterLogBroadcast.LEBIH_DUA_BELAS_BULAN to stringResource(R.string.filter_lebih_12_bulan)
    )

    val daftarBolehHapus = uiState.daftarLog.filter { it.boleh_hapus }
    val semuaTerpilih = daftarBolehHapus.isNotEmpty() &&
        daftarBolehHapus.all { it.id_log in uiState.idTerpilih }

    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val paddingExtraSmall = dimensionResource(R.dimen.padding_extra_small)
    val touchMin = dimensionResource(R.dimen.size_touch_min)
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
                        daftarFilter.forEach { (filter, label) ->
                            ChipFilter(
                                teks = label,
                                terpilih = uiState.filterTerpilih == filter,
                                onClick = { viewModel.pilihFilter(filter) }
                            )
                        }
                    }

                    if (daftarBolehHapus.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = paddingExtraSmall),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_small)))
                                    .clickable(enabled = !uiState.sedangMenghapus) {
                                        viewModel.togglePilihSemua()
                                    }
                                    .heightIn(min = touchMin)
                                    .padding(end = paddingSmall),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = semuaTerpilih,
                                    onCheckedChange = { viewModel.togglePilihSemua() },
                                    enabled = !uiState.sedangMenghapus
                                )
                                Text(
                                    text = if (uiState.idTerpilih.isNotEmpty()) {
                                        stringResource(
                                            R.string.format_terpilih,
                                            uiState.idTerpilih.size
                                        )
                                    } else {
                                        stringResource(
                                            R.string.aksi_pilih_semua,
                                            daftarBolehHapus.size
                                        )
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (uiState.idTerpilih.isNotEmpty()) {
                                FilledTonalButton(
                                    onClick = viewModel::mintaHapusBanyak,
                                    enabled = !uiState.sedangMenghapus,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(
                                            dimensionResource(R.dimen.size_icon_small)
                                        )
                                    )
                                    Spacer(modifier = Modifier.width(paddingSmall))
                                    Text(
                                        text = stringResource(
                                            R.string.aksi_hapus_terpilih,
                                            uiState.idTerpilih.size
                                        ),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFeatureSettings = "tnum"
                                        )
                                    )
                                }
                            }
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
                                            uiState.filterTerpilih != FilterLogBroadcast.SEMUA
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
                                            top = paddingSmall,
                                            bottom = paddingMedium
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                                    ) {
                                        itemsIndexed(
                                            items = uiState.daftarLog,
                                            key = { _, log -> log.id_log }
                                        ) { index, log ->
                                            val penerima = log.nama?.takeIf { it.isNotBlank() }
                                                ?: log.uname
                                            val terpilih = log.id_log in uiState.idTerpilih
                                            val shape = bentukItemGrup(
                                                index = index,
                                                total = uiState.daftarLog.size
                                            )
                                            val warnaKartu = if (terpilih) {
                                                MaterialTheme.colorScheme.errorContainer.copy(
                                                    alpha = 0.25f
                                                )
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerLowest
                                            }
                                            val kontenBaris: @Composable () -> Unit = {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(
                                                            min = dimensionResource(
                                                                R.dimen.height_list_row_min
                                                            )
                                                        )
                                                        .padding(
                                                            start = if (log.boleh_hapus) {
                                                                paddingSmall
                                                            } else {
                                                                paddingMedium
                                                            },
                                                            end = paddingSmall,
                                                            top = dimensionResource(
                                                                R.dimen.padding_row_vertical
                                                            ),
                                                            bottom = dimensionResource(
                                                                R.dimen.padding_row_vertical
                                                            )
                                                        ),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(
                                                        paddingSmall
                                                    )
                                                ) {
                                                    if (log.boleh_hapus) {
                                                        Checkbox(
                                                            checked = terpilih,
                                                            onCheckedChange = {
                                                                viewModel.togglePilihLog(log)
                                                            },
                                                            enabled = !uiState.sedangMenghapus
                                                        )
                                                    }
                                                    AvatarInisial(
                                                        nama = penerima,
                                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                                    )
                                                    Column(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .padding(start = paddingExtraSmall),
                                                        verticalArrangement = Arrangement.spacedBy(
                                                            paddingExtraSmall
                                                        )
                                                    ) {
                                                        Text(
                                                            text = penerima,
                                                            style = MaterialTheme.typography.titleMedium,
                                                            color = MaterialTheme.colorScheme.onSurface,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = log.waktu_kirim,
                                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                                fontFeatureSettings = "tnum"
                                                            ),
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        if (!log.keterangan.isNullOrBlank()) {
                                                            Text(
                                                                text = log.keterangan,
                                                                style = MaterialTheme.typography.bodySmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                    IconButton(
                                                        onClick = { viewModel.mintaHapus(log) },
                                                        enabled = log.boleh_hapus &&
                                                            uiState.idTerpilih.isEmpty() &&
                                                            !uiState.sedangMenghapus,
                                                        modifier = Modifier.sizeIn(
                                                            minWidth = touchMin,
                                                            minHeight = touchMin
                                                        ),
                                                        colors = IconButtonDefaults.iconButtonColors(
                                                            contentColor = MaterialTheme.colorScheme.error,
                                                            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                                                alpha = 0.38f
                                                            )
                                                        )
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.DeleteOutline,
                                                            contentDescription = stringResource(
                                                                R.string.aksi_hapus
                                                            )
                                                        )
                                                    }
                                                }
                                            }

                                            if (log.boleh_hapus) {
                                                Surface(
                                                    onClick = { viewModel.togglePilihLog(log) },
                                                    enabled = !uiState.sedangMenghapus,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = shape,
                                                    color = warnaKartu,
                                                    border = BorderStroke(
                                                        dimensionResource(R.dimen.border_width),
                                                        MaterialTheme.colorScheme.outlineVariant
                                                    ),
                                                    content = kontenBaris
                                                )
                                            } else {
                                                Surface(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = shape,
                                                    color = warnaKartu,
                                                    border = BorderStroke(
                                                        dimensionResource(R.dimen.border_width),
                                                        MaterialTheme.colorScheme.outlineVariant
                                                    ),
                                                    content = kontenBaris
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

    if (uiState.konfirmasiHapusBanyak) {
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_hapus_judul),
            pesan = stringResource(
                R.string.dialog_hapus_banyak_log_pesan,
                uiState.idTerpilih.size
            ),
            teksKonfirmasi = stringResource(R.string.aksi_hapus),
            onKonfirmasi = viewModel::konfirmasiHapusBanyak,
            onBatal = viewModel::batalHapus,
            destruktif = true,
            sedangMemuat = uiState.sedangMenghapus
        )
    }
}
