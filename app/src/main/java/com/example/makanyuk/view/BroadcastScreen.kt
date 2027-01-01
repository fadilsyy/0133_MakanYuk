package com.example.makanyuk.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.BroadcastViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BroadcastScreen(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BroadcastViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    var tampilDialogKirim by rememberSaveable { mutableStateOf(false) }

    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    LaunchedEffect(Unit) {
        viewModel.muatStatus()
    }

    LaunchedEffect(pesan) {
        val teks = pesan
        if (!teks.isNullOrBlank()) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(teks)
            viewModel.hapusPesan()
        }
    }

    val statusAktif = uiState.status
    val dapatKirim = statusAktif != null &&
        statusAktif.fcm_tersedia &&
        statusAktif.dalam_jam_operasional &&
        !statusAktif.aktif &&
        statusAktif.sisa_penerima > 0

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_broadcast),
                    onKembali = onKembali
                )
            },
            bottomBar = {
                if (statusAktif != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                        ) {
                            HorizontalDivider(
                                thickness = dimensionResource(R.dimen.border_width),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = dimensionResource(R.dimen.padding_screen),
                                            vertical = dimensionResource(R.dimen.padding_row_vertical)
                                        )
                                ) {
                                    TombolUtama(
                                        teks = stringResource(R.string.aksi_kirim_broadcast),
                                        onClick = { tampilDialogKirim = true },
                                        enabled = dapatKirim,
                                        sedangMemuat = uiState.sedangMengirim,
                                        modifier = Modifier.fillMaxWidth(),
                                        ikon = Icons.AutoMirrored.Outlined.Send
                                    )
                                }
                            }
                        }
                    }
                }
            },
            snackbarHost = {
                PesanHost(hostState = snackbarHostState)
            }
        ) { innerPadding ->
            WadahTarikSegar(
                isRefreshing = uiState.sedangMemuat && uiState.status != null,
                onRefresh = viewModel::muatStatus,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (uiState.sedangMemuat && uiState.status == null) {
                        SkeletonForm(
                            modifier = Modifier
                                .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                .fillMaxWidth()
                                .padding(
                                    horizontal = dimensionResource(R.dimen.padding_screen),
                                    vertical = paddingMedium
                                )
                        )
                    } else if (uiState.pesanGagalMuat != null && uiState.status == null) {
                        StatusKosong(
                            ikon = Icons.Outlined.ErrorOutline,
                            judul = stringResource(R.string.pesan_gagal_memuat_judul),
                            keterangan = uiState.pesanGagalMuat.orEmpty(),
                            teksTombol = stringResource(R.string.aksi_coba_lagi),
                            onTombolClick = viewModel::muatStatus
                        )
                    } else {
                        val status = uiState.status

                        Column(
                            modifier = Modifier
                                .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                .fillMaxSize()
                                .verticalScroll(scrollState)
                                .padding(
                                    horizontal = dimensionResource(R.dimen.padding_screen),
                                    vertical = paddingMedium
                                ),
                            verticalArrangement = Arrangement.spacedBy(paddingMedium)
                        ) {
                            if (status != null) {
                                KartuKaca {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(paddingSmall)
                                    ) {
                                        ChipStatus(
                                            teks = stringResource(
                                                when {
                                                    status.aktif -> R.string.broadcast_status_aktif
                                                    !status.fcm_tersedia -> R.string.broadcast_status_fcm_mati
                                                    !status.dalam_jam_operasional -> R.string.broadcast_status_di_luar_jam
                                                    else -> R.string.broadcast_status_siap
                                                }
                                            ),
                                            varian = when {
                                                status.aktif -> VarianStatusChip.SUKSES
                                                !status.fcm_tersedia || !status.dalam_jam_operasional -> VarianStatusChip.GAGAL
                                                else -> VarianStatusChip.MENUNGGU
                                            }
                                        )

                                        if (!status.fcm_tersedia) {
                                            Text(
                                                text = stringResource(R.string.pesan_broadcast_fcm_belum_siap),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = WarnaMakanYuk.errorText
                                            )
                                        } else if (!status.dalam_jam_operasional) {
                                            Text(
                                                text = stringResource(R.string.pesan_broadcast_di_luar_jam),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            Text(
                                                text = stringResource(
                                                    R.string.format_broadcast_penerima,
                                                    status.sisa_penerima,
                                                    status.penerima_punya_perangkat
                                                ),
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (status.aktif) {
                                                Text(
                                                    text = stringResource(
                                                        R.string.format_broadcast_putaran,
                                                        status.putaran,
                                                        status.dimulai_pada.orEmpty()
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (!status.jadwal_berikutnya.isNullOrBlank()) {
                                                    Text(
                                                        text = stringResource(
                                                            R.string.format_broadcast_berikutnya,
                                                            status.jadwal_berikutnya
                                                        ),
                                                        style = MaterialTheme.typography.bodySmall.copy(
                                                            fontFeatureSettings = "tnum"
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            } else if (status.sisa_penerima == 0) {
                                                Text(
                                                    text = stringResource(R.string.pesan_broadcast_kosong),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (!status.berlaku_hingga.isNullOrBlank()) {
                                                Text(
                                                    text = stringResource(
                                                        R.string.format_broadcast_batas,
                                                        status.hari.orEmpty(),
                                                        status.berlaku_hingga
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFeatureSettings = "tnum"
                                                    ),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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

    if (tampilDialogKirim) {
        DialogKonfirmasi(
            pesan = stringResource(
                R.string.dialog_kirim_broadcast_pesan,
                uiState.status?.sisa_penerima ?: 0
            ),
            teksKonfirmasi = stringResource(R.string.aksi_kirim),
            onKonfirmasi = {
                viewModel.kirimBroadcast { tampilDialogKirim = false }
            },
            onBatal = { if (!uiState.sedangMengirim) tampilDialogKirim = false },
            sedangMemuat = uiState.sedangMengirim
        )
    }
}
