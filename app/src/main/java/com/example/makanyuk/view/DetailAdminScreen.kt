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
import androidx.compose.material.icons.outlined.LockReset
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
import com.example.makanyuk.viewmodel.DetailAdminViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private enum class StatusTampilanDetailAdmin {
    MEMUAT,
    GAGAL,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailAdminScreen(
    onKembali: () -> Unit,
    onUbah: (String) -> Unit,
    onBerhasilHapus: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanSukses: String? = null,
    onPesanSuksesDikonsumsi: () -> Unit = {},
    viewModel: DetailAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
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
    val statusTampilan = when {
        uiState.sedangMemuat && uiState.admin == null -> StatusTampilanDetailAdmin.MEMUAT
        uiState.pesanGagalMuat != null && uiState.admin == null -> StatusTampilanDetailAdmin.GAGAL
        else -> StatusTampilanDetailAdmin.SIAP
    }

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_detail_admin),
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
                    isRefreshing = uiState.sedangMemuat && uiState.admin != null,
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
                        label = "detail_admin_state"
                    ) { status ->
                        when (status) {
                            StatusTampilanDetailAdmin.MEMUAT -> {
                                SkeletonForm(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = dimensionResource(R.dimen.padding_screen),
                                            vertical = paddingMedium
                                        )
                                )
                            }

                            StatusTampilanDetailAdmin.GAGAL -> {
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

                            StatusTampilanDetailAdmin.SIAP -> {
                                val admin = uiState.admin ?: return@AnimatedContent
                                val isAktif = admin.status.equals("Aktif", ignoreCase = true)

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
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(paddingMedium)
                                    ) {
                                        AvatarInisial(
                                            nama = admin.nama_admin,
                                            ukuran = dimensionResource(R.dimen.size_avatar_profile)
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                                        ) {
                                            Text(
                                                text = admin.nama_admin,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = admin.uname,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            ChipStatus(
                                                teks = stringResource(
                                                    if (isAktif) {
                                                        R.string.status_aktif
                                                    } else {
                                                        R.string.status_nonaktif
                                                    }
                                                ),
                                                varian = if (isAktif) {
                                                    VarianStatusChip.SUKSES
                                                } else {
                                                    VarianStatusChip.MENUNGGU
                                                }
                                            )
                                        }
                                    }

                                    WadahDaftarGrup {
                                        BarisDetailAdmin(
                                            label = stringResource(R.string.label_id_personel),
                                            nilai = admin.person_id.ifBlank { "-" }
                                        )
                                        PemisahDetailAdmin()
                                        BarisDetailAdmin(
                                            label = stringResource(R.string.label_uname),
                                            nilai = admin.uname
                                        )
                                        PemisahDetailAdmin()
                                        BarisDetailAdmin(
                                            label = stringResource(R.string.label_no_tlpn),
                                            nilai = admin.no_tlpn
                                        )
                                        PemisahDetailAdmin()
                                        BarisDetailAdmin(
                                            label = stringResource(R.string.label_alamat),
                                            nilai = admin.alamat
                                        )
                                        PemisahDetailAdmin()
                                        BarisDetailAdmin(
                                            label = stringResource(R.string.label_status),
                                            nilai = admin.status
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(paddingSmall)
                                    ) {
                                        TombolUtama(
                                            teks = stringResource(R.string.aksi_ubah),
                                            onClick = { onUbah(admin.uname) },
                                            ikon = Icons.Outlined.Edit,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        TombolSekunder(
                                            teks = stringResource(R.string.aksi_reset_password),
                                            onClick = viewModel::mintaResetPassword,
                                            ikon = Icons.Outlined.LockReset,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        if (admin.boleh_hapus) {
                                            TombolDestruktif(
                                                teks = stringResource(R.string.aksi_hapus),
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
        val admin = uiState.admin
        if (admin != null) {
            DialogKonfirmasi(
                judul = stringResource(R.string.dialog_hapus_judul),
                pesan = stringResource(
                    R.string.dialog_hapus_admin_pesan,
                    admin.nama_admin,
                    admin.uname
                ),
                teksKonfirmasi = stringResource(R.string.aksi_hapus),
                onKonfirmasi = viewModel::konfirmasiHapus,
                onBatal = viewModel::batalHapus,
                destruktif = true,
                sedangMemuat = uiState.sedangMenghapus
            )
        }
    }

    if (uiState.tampilDialogReset) {
        val admin = uiState.admin
        if (admin != null) {
            DialogKonfirmasi(
                judul = stringResource(R.string.dialog_reset_password_judul),
                pesan = stringResource(
                    R.string.dialog_reset_password_pesan,
                    admin.nama_admin,
                    admin.uname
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
}

@Composable
private fun BarisDetailAdmin(
    label: String,
    nilai: String
) {
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = paddingMedium,
                vertical = dimensionResource(R.dimen.padding_row_vertical)
            ),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(paddingMedium)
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

@Composable
private fun PemisahDetailAdmin() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium)),
        thickness = dimensionResource(R.dimen.border_width),
        color = WarnaMakanYuk.divider
    )
}
