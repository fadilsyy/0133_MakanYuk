package com.example.makanyuk.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.LogBroadcastModel
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.LogBroadcastViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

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
        2 to stringResource(R.string.filter_2_bulan),
        3 to stringResource(R.string.filter_3_bulan)
    )

    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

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

                    when {
                        uiState.sedangMemuat -> {
                            IndikatorMuat(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        }

                        uiState.pesanGagalMuat != null -> {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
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

                        uiState.daftarLog.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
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

                        else -> {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentPadding = PaddingValues(
                                    top = paddingMedium,
                                    bottom = dimensionResource(R.dimen.padding_list_bottom)
                                ),
                                verticalArrangement = Arrangement.spacedBy(paddingMedium)
                            ) {
                                items(uiState.daftarLog, key = { it.id_log }) { log ->
                                    KartuLogBroadcast(
                                        log = log,
                                        onUbah = { onUbah(log.id_log) },
                                        onHapus = { viewModel.mintaHapus(log) }
                                    )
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

@Composable
private fun KartuLogBroadcast(
    log: LogBroadcastModel,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val penerima = log.nama?.takeIf { it.isNotBlank() } ?: log.uname

    KartuKaca {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.padding_extra_small)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = dimensionResource(R.dimen.padding_extra_small)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.size_icon_container))
                        .background(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_icon_box))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(dimensionResource(R.dimen.size_icon))
                    )
                }
                Text(
                    text = penerima,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            BarisDataLog(ikon = Icons.Outlined.Schedule, nilai = log.waktu_kirim, maksBaris = 1)
            if (!log.keterangan.isNullOrBlank()) {
                BarisDataLog(
                    ikon = Icons.Outlined.Notes,
                    nilai = log.keterangan,
                    maksBaris = 3
                )
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = paddingSmall),
                thickness = dimensionResource(R.dimen.border_width),
                color = WarnaMakanYuk.divider
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(paddingSmall)
            ) {
                TombolSekunder(
                    teks = stringResource(R.string.aksi_ubah),
                    onClick = onUbah,
                    modifier = Modifier.weight(1f),
                    compact = true,
                    ikon = Icons.Outlined.Edit
                )
                TombolDestruktif(
                    teks = stringResource(R.string.aksi_hapus),
                    onClick = onHapus,
                    modifier = Modifier.weight(1f),
                    compact = true,
                    ikon = Icons.Outlined.Delete
                )
            }
        }
    }
}

@Composable
private fun BarisDataLog(
    ikon: ImageVector,
    nilai: String,
    maksBaris: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
    ) {
        Icon(
            imageVector = ikon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = maksBaris,
            overflow = TextOverflow.Ellipsis
        )
    }
}
