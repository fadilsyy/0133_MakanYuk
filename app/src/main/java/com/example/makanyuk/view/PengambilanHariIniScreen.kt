package com.example.makanyuk.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.PenerimaHariIniModel
import com.example.makanyuk.ui.theme.LocalReducedMotion
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.FilterPengambilan
import com.example.makanyuk.viewmodel.PengambilanHariIniViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private enum class StatusTampilanPengambilan {
    MEMUAT,
    GAGAL,
    KOSONG,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengambilanHariIniScreen(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PengambilanHariIniViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val paddingScreen = dimensionResource(R.dimen.padding_screen)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val paddingExtraSmall = dimensionResource(R.dimen.padding_extra_small)
    val widthContentMax = dimensionResource(R.dimen.width_content_max)
    val labelInstruktur = stringResource(R.string.peran_instruktur)
    var penerimaDetail by remember { mutableStateOf<PenerimaHariIniModel?>(null) }

    LaunchedEffect(Unit) {
        viewModel.muatData()
    }

    val semuaDaftar = uiState.ringkasan?.daftar_penerima.orEmpty()
    val jumlahBelum = semuaDaftar.count { !it.sudah_mengambil }
    val jumlahSudah = semuaDaftar.count { it.sudah_mengambil }
    val daftarTersaring = when (uiState.filter) {
        FilterPengambilan.SEMUA -> semuaDaftar
        FilterPengambilan.BELUM_AMBIL -> semuaDaftar.filter { !it.sudah_mengambil }
        FilterPengambilan.SUDAH_AMBIL -> semuaDaftar.filter { it.sudah_mengambil }
    }

    val statusTampilan = when {
        uiState.sedangMemuat && uiState.ringkasan == null -> StatusTampilanPengambilan.MEMUAT
        uiState.pesanGagalMuat != null && uiState.ringkasan == null -> StatusTampilanPengambilan.GAGAL
        daftarTersaring.isEmpty() -> StatusTampilanPengambilan.KOSONG
        else -> StatusTampilanPengambilan.SIAP
    }

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_pengambilan_hari_ini),
                    onKembali = onKembali,
                    isScrolled = listState.canScrollBackward
                )
            }
        ) { innerPadding ->
            WadahTarikSegar(
                isRefreshing = uiState.sedangMemuat && uiState.ringkasan != null,
                onRefresh = viewModel::muatData,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = widthContentMax)
                            .fillMaxSize()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = paddingScreen, vertical = paddingSmall),
                            horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                        ) {
                            ChipFilter(
                                teks = stringResource(
                                    R.string.format_filter_semua,
                                    semuaDaftar.size
                                ),
                                terpilih = uiState.filter == FilterPengambilan.SEMUA,
                                onClick = { viewModel.pilihFilter(FilterPengambilan.SEMUA) }
                            )
                            ChipFilter(
                                teks = stringResource(
                                    R.string.format_filter_belum_ambil,
                                    jumlahBelum
                                ),
                                terpilih = uiState.filter == FilterPengambilan.BELUM_AMBIL,
                                onClick = { viewModel.pilihFilter(FilterPengambilan.BELUM_AMBIL) }
                            )
                            ChipFilter(
                                teks = stringResource(
                                    R.string.format_filter_sudah_ambil,
                                    jumlahSudah
                                ),
                                terpilih = uiState.filter == FilterPengambilan.SUDAH_AMBIL,
                                onClick = { viewModel.pilihFilter(FilterPengambilan.SUDAH_AMBIL) }
                            )
                        }

                        val kurangiAnimasi = LocalReducedMotion.current
                        AnimatedContent(
                            targetState = statusTampilan,
                            transitionSpec = { transisiStatusKonten(kurangiAnimasi) },
                            label = "pengambilan_hari_ini_state",
                            modifier = Modifier.weight(1f)
                        ) { status ->
                            when (status) {
                                StatusTampilanPengambilan.MEMUAT -> {
                                    SkeletonDaftar(
                                        modifier = Modifier.padding(horizontal = paddingScreen)
                                    )
                                }

                                StatusTampilanPengambilan.GAGAL -> {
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

                                StatusTampilanPengambilan.KOSONG -> {
                                    val judulKosong = when {
                                        semuaDaftar.isEmpty() -> R.string.pesan_kosong_pengambilan_judul
                                        uiState.filter == FilterPengambilan.BELUM_AMBIL -> {
                                            R.string.pesan_kosong_belum_ambil_judul
                                        }
                                        uiState.filter == FilterPengambilan.SUDAH_AMBIL -> {
                                            R.string.pesan_kosong_sudah_ambil_judul
                                        }
                                        else -> R.string.pesan_kosong_pengambilan_judul
                                    }
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        StatusKosong(
                                            ikon = Icons.Outlined.FactCheck,
                                            judul = stringResource(judulKosong),
                                            keterangan = ""
                                        )
                                    }
                                }

                                StatusTampilanPengambilan.SIAP -> {
                                    val kurangiAnimasi = LocalReducedMotion.current
                                    LazyColumn(
                                        state = listState,
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            start = paddingScreen,
                                            end = paddingScreen,
                                            top = paddingSmall,
                                            bottom = dimensionResource(R.dimen.padding_list_bottom)
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                                    ) {
                                        itemsIndexed(
                                            items = daftarTersaring,
                                            key = { _, item -> item.uname }
                                        ) { index, item ->
                                            BarisPenerimaHariIni(
                                                item = item,
                                                index = index,
                                                total = daftarTersaring.size,
                                                isInstruktur = item.jenis.equals(
                                                    labelInstruktur,
                                                    ignoreCase = true
                                                ),
                                                paddingMedium = paddingMedium,
                                                paddingSmall = paddingSmall,
                                                paddingExtraSmall = paddingExtraSmall,
                                                onClick = { penerimaDetail = item },
                                                modifier = if (kurangiAnimasi) Modifier else Modifier.animateItem()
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

    penerimaDetail?.let { item ->
        val isInstruktur = item.jenis.equals(labelInstruktur, ignoreCase = true)
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { penerimaDetail = null },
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
                        verticalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                    ) {
                        Text(
                            text = item.nama,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.uname,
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
                    text = if (item.sudah_mengambil && !item.waktu_ambil.isNullOrBlank()) {
                        "${item.jenis} • ${stringResource(R.string.format_waktu_wib, item.waktu_ambil)}"
                    } else {
                        item.jenis
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurface
                )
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

@Composable
private fun BarisPenerimaHariIni(
    item: PenerimaHariIniModel,
    index: Int,
    total: Int,
    isInstruktur: Boolean,
    paddingMedium: androidx.compose.ui.unit.Dp,
    paddingSmall: androidx.compose.ui.unit.Dp,
    paddingExtraSmall: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keterangan = if (item.sudah_mengambil && !item.waktu_ambil.isNullOrBlank()) {
        "${item.jenis} • ${stringResource(R.string.format_waktu_wib, item.waktu_ambil)}"
    } else {
        item.jenis
    }

    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = bentukItemGrup(index = index, total = total),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            dimensionResource(R.dimen.border_width),
            MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = dimensionResource(R.dimen.height_list_row_min))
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
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(paddingExtraSmall)
            ) {
                Text(
                    text = item.nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = keterangan,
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
                },
                modifier = Modifier.padding(start = paddingSmall)
            )
        }
    }
}
