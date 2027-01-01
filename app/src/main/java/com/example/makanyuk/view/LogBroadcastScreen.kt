package com.example.makanyuk.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.LogBroadcastModel
import com.example.makanyuk.ui.theme.LocalReducedMotion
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
    val haptic = LocalHapticFeedback.current
    var logDetail by remember { mutableStateOf<LogBroadcastModel?>(null) }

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

    val modePilihAktif = uiState.idTerpilih.isNotEmpty()
    val daftarBolehHapus = uiState.daftarLog.filter { it.boleh_hapus }
    val semuaTerpilih = daftarBolehHapus.isNotEmpty() &&
        daftarBolehHapus.all { it.id_log in uiState.idTerpilih }

    BackHandler(enabled = modePilihAktif) {
        viewModel.keluarModePilih()
    }

    val daftarFilter = listOf(
        FilterLogBroadcast.SEMUA to stringResource(R.string.filter_semua),
        FilterLogBroadcast.SATU_BULAN to stringResource(R.string.filter_1_bulan),
        FilterLogBroadcast.TIGA_BULAN to stringResource(R.string.filter_3_bulan),
        FilterLogBroadcast.ENAM_BULAN to stringResource(R.string.filter_6_bulan),
        FilterLogBroadcast.DUA_BELAS_BULAN to stringResource(R.string.filter_12_bulan),
        FilterLogBroadcast.LEBIH_DUA_BELAS_BULAN to stringResource(R.string.filter_lebih_12_bulan)
    )

    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val paddingExtraSmall = dimensionResource(R.dimen.padding_extra_small)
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
                        judul = stringResource(R.string.judul_log_broadcast),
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

                    WadahTarikSegar(
                        isRefreshing = uiState.sedangMemuat && uiState.daftarLog.isNotEmpty(),
                        onRefresh = viewModel::muatDaftar,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        val kurangiAnimasi = LocalReducedMotion.current
                        AnimatedContent(
                            targetState = statusTampilan,
                            transitionSpec = { transisiStatusKonten(kurangiAnimasi) },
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
                                            keterangan = if (adaFilter) {
                                                stringResource(R.string.pesan_kosong_pencarian_keterangan)
                                            } else {
                                                ""
                                            }
                                        )
                                    }
                                }

                                StatusTampilanLogBroadcast.SIAP -> {
                                    LazyColumn(
                                        state = listState,
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            top = paddingMedium,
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
                                            val tampilCheckbox = modePilihAktif && log.boleh_hapus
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

                                            val kurangiItem = LocalReducedMotion.current
                                            Surface(
                                                modifier = (if (kurangiItem) Modifier else Modifier.animateItem())
                                                    .fillMaxWidth()
                                                    .clip(shape)
                                                    .combinedClickable(
                                                        onClick = {
                                                            if (modePilihAktif) {
                                                                if (log.boleh_hapus) {
                                                                    viewModel.togglePilihLog(log)
                                                                }
                                                            } else {
                                                                logDetail = log
                                                            }
                                                        },
                                                        onLongClick = if (!modePilihAktif) {
                                                            {
                                                                haptic.performHapticFeedback(
                                                                    HapticFeedbackType.LongPress
                                                                )
                                                                viewModel.mulaiPilih(log)
                                                            }
                                                        } else {
                                                            null
                                                        }
                                                    ),
                                                shape = shape,
                                                color = warnaKartu,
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
                                                            start = if (tampilCheckbox) {
                                                                paddingSmall
                                                            } else {
                                                                paddingMedium
                                                            },
                                                            end = paddingMedium,
                                                            top = dimensionResource(
                                                                R.dimen.padding_row_vertical
                                                            ),
                                                            bottom = dimensionResource(
                                                                R.dimen.padding_row_vertical
                                                            )
                                                        ),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(
                                                        if (tampilCheckbox) {
                                                            paddingSmall
                                                        } else {
                                                            paddingMedium
                                                        }
                                                    )
                                                ) {
                                                    if (tampilCheckbox) {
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
                                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                    Column(
                                                        modifier = Modifier.weight(1f),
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
                                                            text = formatWaktuIndonesia(log.waktu_kirim),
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

    if (uiState.konfirmasiHapusBanyak) {
        DialogKonfirmasi(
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

    logDetail?.let { log ->
        val penerima = log.nama?.takeIf { it.isNotBlank() } ?: log.uname
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { logDetail = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(
                topStart = dimensionResource(R.dimen.radius_extra_large),
                topEnd = dimensionResource(R.dimen.radius_extra_large)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        start = paddingMedium,
                        end = paddingMedium,
                        bottom = dimensionResource(R.dimen.padding_large)
                    ),
                verticalArrangement = Arrangement.spacedBy(paddingSmall)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(paddingMedium)
                ) {
                    AvatarInisial(
                        nama = penerima,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                    ) {
                        Text(
                            text = penerima,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = log.uname,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(
                    thickness = dimensionResource(R.dimen.border_width),
                    color = WarnaMakanYuk.divider
                )
                Text(
                    text = formatWaktuIndonesia(log.waktu_kirim),
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!log.keterangan.isNullOrBlank()) {
                    Text(
                        text = log.keterangan,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
