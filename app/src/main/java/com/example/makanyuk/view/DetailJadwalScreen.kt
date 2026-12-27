package com.example.makanyuk.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.DetailJadwalViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private enum class StatusTampilanDetailJadwal {
    MEMUAT,
    GAGAL,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailJadwalScreen(
    onKembali: () -> Unit,
    onUbah: (String, String) -> Unit,
    onBerhasilHapus: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanSukses: String? = null,
    onPesanSuksesDikonsumsi: () -> Unit = {},
    viewModel: DetailJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val pesanKembali by viewModel.pesanKembali.collectAsState()
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.muatDetail()
    }

    LaunchedEffect(pesanSukses) {
        if (!pesanSukses.isNullOrBlank()) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(pesanSukses)
            onPesanSuksesDikonsumsi()
            viewModel.muatDetail()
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

    LaunchedEffect(pesanKembali) {
        val teks = pesanKembali
        if (!teks.isNullOrBlank()) {
            viewModel.hapusPesanKembali()
            onBerhasilHapus(teks)
        }
    }

    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val paddingLarge = dimensionResource(R.dimen.padding_large)
    val paddingExtraSmall = dimensionResource(R.dimen.padding_extra_small)
    val instrukturLabel = stringResource(R.string.peran_instruktur)

    val statusTampilan = when {
        uiState.sedangMemuat && uiState.detail == null -> StatusTampilanDetailJadwal.MEMUAT
        uiState.pesanGagalMuat != null && uiState.detail == null -> StatusTampilanDetailJadwal.GAGAL
        else -> StatusTampilanDetailJadwal.SIAP
    }

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_detail_jadwal),
                    onKembali = onKembali,
                    isScrolled = scrollState.canScrollBackward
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
                WadahTarikSegar(
                    isRefreshing = uiState.sedangMemuat && uiState.detail != null,
                    onRefresh = viewModel::muatDetail,
                    modifier = Modifier
                        .widthIn(max = dimensionResource(R.dimen.width_content_max))
                        .fillMaxSize()
                ) {
                    AnimatedContent(
                        targetState = statusTampilan,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(150))
                        },
                        label = "detail_jadwal_state"
                    ) { status ->
                        when (status) {
                            StatusTampilanDetailJadwal.MEMUAT -> {
                                SkeletonForm(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = dimensionResource(R.dimen.padding_screen),
                                            vertical = paddingMedium
                                        )
                                )
                            }

                            StatusTampilanDetailJadwal.GAGAL -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    StatusKosong(
                                        ikon = Icons.Outlined.ErrorOutline,
                                        judul = stringResource(R.string.pesan_gagal_memuat_judul),
                                        keterangan = uiState.pesanGagalMuat.orEmpty(),
                                        teksTombol = stringResource(R.string.aksi_coba_lagi),
                                        onTombolClick = viewModel::muatDetail
                                    )
                                }
                            }

                            StatusTampilanDetailJadwal.SIAP -> {
                                val detail = uiState.detail ?: return@AnimatedContent
                                val isInstruktur = detail.jenis == instrukturLabel
                                val isAktif = detail.status.equals("Aktif", ignoreCase = true)

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(scrollState)
                                        .padding(
                                            horizontal = dimensionResource(R.dimen.padding_screen),
                                            vertical = paddingMedium
                                        ),
                                    verticalArrangement = Arrangement.spacedBy(paddingLarge)
                                ) {
                                    KartuKaca {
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
                                                    nama = detail.nama,
                                                    ukuran = dimensionResource(R.dimen.size_avatar_profile),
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
                                                        paddingExtraSmall
                                                    )
                                                ) {
                                                    Text(
                                                        text = detail.nama,
                                                        style = MaterialTheme.typography.titleLarge,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = detail.uname,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(
                                                            paddingExtraSmall
                                                        ),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        ChipStatus(
                                                            teks = detail.jenis,
                                                            varian = if (isInstruktur) {
                                                                VarianStatusChip.INSTRUKTUR
                                                            } else {
                                                                VarianStatusChip.ASISTEN
                                                            }
                                                        )
                                                        if (!isAktif) {
                                                            ChipStatus(
                                                                teks = stringResource(
                                                                    R.string.status_nonaktif
                                                                ),
                                                                varian = VarianStatusChip.MENUNGGU
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            HorizontalDivider(
                                                thickness = dimensionResource(R.dimen.border_width),
                                                color = WarnaMakanYuk.divider
                                            )

                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(paddingSmall)
                                            ) {
                                                BarisRingkasanJadwal(
                                                    label = stringResource(R.string.label_periode),
                                                    nilai = uiState.labelPeriode
                                                )
                                                BarisRingkasanJadwal(
                                                    label = stringResource(R.string.label_matakuliah),
                                                    nilai = stringResource(
                                                        R.string.format_jumlah_matakuliah,
                                                        uiState.daftarMk.size
                                                    )
                                                )
                                                BarisRingkasanJadwal(
                                                    label = stringResource(R.string.label_hari_mengajar),
                                                    nilai = uiState.daftarHariGabungan.joinToString(", ")
                                                )
                                            }
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(paddingSmall)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.label_daftar_matakuliah),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        WadahDaftarGrup {
                                            uiState.daftarMk.forEachIndexed { index, mk ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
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
                                                        nama = mk.namaMatakuliah.ifBlank { mk.kodeMk },
                                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                                    )
                                                    Column(
                                                        modifier = Modifier.weight(1f),
                                                        verticalArrangement = Arrangement.spacedBy(
                                                            paddingExtraSmall
                                                        )
                                                    ) {
                                                        Text(
                                                            text = mk.namaMatakuliah.ifBlank { mk.kodeMk },
                                                            style = MaterialTheme.typography.titleMedium,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                        if (mk.kodeMk.isNotBlank()) {
                                                            Text(
                                                                text = mk.kodeMk,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                }
                                                if (index < uiState.daftarMk.lastIndex) {
                                                    HorizontalDivider(
                                                        modifier = Modifier.padding(
                                                            horizontal = paddingMedium
                                                        ),
                                                        thickness = dimensionResource(
                                                            R.dimen.border_width
                                                        ),
                                                        color = WarnaMakanYuk.divider
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(paddingSmall)
                                    ) {
                                        TombolUtama(
                                            teks = stringResource(R.string.aksi_ubah),
                                            onClick = { onUbah(detail.uname, detail.periode_id) },
                                            ikon = Icons.Outlined.Edit,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        if (detail.boleh_hapus_semua) {
                                            TombolDestruktif(
                                                teks = stringResource(
                                                    R.string.aksi_hapus_semua_jadwal
                                                ),
                                                onClick = viewModel::mintaHapus,
                                                ikon = Icons.Outlined.Delete,
                                                compact = false,
                                                modifier = Modifier.fillMaxWidth()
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

    if (uiState.konfirmasiHapus) {
        val detail = uiState.detail
        if (detail != null) {
            DialogKonfirmasi(
                judul = stringResource(R.string.dialog_hapus_judul),
                pesan = stringResource(
                    R.string.dialog_hapus_jadwal_pesan,
                    detail.nama,
                    stringResource(R.string.format_jumlah_matakuliah, uiState.daftarMk.size),
                    uiState.daftarHariGabungan.joinToString(", ")
                ),
                teksKonfirmasi = stringResource(R.string.aksi_hapus),
                onKonfirmasi = viewModel::konfirmasiHapus,
                onBatal = viewModel::batalHapus,
                destruktif = true,
                sedangMemuat = uiState.sedangMenghapus
            )
        }
    }
}

@Composable
private fun BarisRingkasanJadwal(
    label: String,
    nilai: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}
