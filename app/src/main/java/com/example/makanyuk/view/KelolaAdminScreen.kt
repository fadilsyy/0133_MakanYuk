package com.example.makanyuk.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.KelolaAdminViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

private enum class StatusTampilanKelolaAdmin {
    MEMUAT,
    GAGAL,
    KOSONG,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaAdminScreen(
    onKembali: () -> Unit,
    onTambah: () -> Unit,
    onUbah: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanSukses: String? = null,
    onPesanSuksesDikonsumsi: () -> Unit = {},
    viewModel: KelolaAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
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
    val statusTampilan = when {
        uiState.sedangMemuat && uiState.daftarAdmin.isEmpty() -> StatusTampilanKelolaAdmin.MEMUAT
        uiState.pesanGagalMuat != null && uiState.daftarAdmin.isEmpty() -> StatusTampilanKelolaAdmin.GAGAL
        uiState.daftarAdmin.isEmpty() -> StatusTampilanKelolaAdmin.KOSONG
        else -> StatusTampilanKelolaAdmin.SIAP
    }

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_kelola_admin),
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
                        placeholder = stringResource(R.string.pencarian_admin),
                        modifier = Modifier.padding(top = paddingSmall)
                    )

                    PullToRefreshBox(
                        isRefreshing = uiState.sedangMemuat && uiState.daftarAdmin.isNotEmpty(),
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
                            label = "kelola_admin_state"
                        ) { status ->
                            when (status) {
                                StatusTampilanKelolaAdmin.MEMUAT -> {
                                    SkeletonDaftar()
                                }

                                StatusTampilanKelolaAdmin.GAGAL -> {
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

                                StatusTampilanKelolaAdmin.KOSONG -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val adaKueri = uiState.kueri.isNotBlank()
                                        StatusKosong(
                                            ikon = Icons.Outlined.AdminPanelSettings,
                                            judul = stringResource(
                                                if (adaKueri) {
                                                    R.string.pesan_kosong_pencarian_judul
                                                } else {
                                                    R.string.pesan_kosong_admin_judul
                                                }
                                            ),
                                            keterangan = stringResource(
                                                if (adaKueri) {
                                                    R.string.pesan_kosong_pencarian_keterangan
                                                } else {
                                                    R.string.pesan_kosong_admin_keterangan
                                                }
                                            )
                                        )
                                    }
                                }

                                StatusTampilanKelolaAdmin.SIAP -> {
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
                                            items = uiState.daftarAdmin,
                                            key = { _, admin -> admin.uname }
                                        ) { index, admin ->
                                            BarisDaftarKelola(
                                                nama = admin.nama_admin,
                                                barisPendukung = "${admin.uname} • ${admin.no_tlpn}",
                                                barisTambahan = admin.alamat,
                                                onKlikBaris = { onUbah(admin.uname) },
                                                onUbah = { onUbah(admin.uname) },
                                                onResetPassword = { viewModel.mintaResetPassword(admin) },
                                                onHapus = { viewModel.mintaHapus(admin) },
                                                chipSamping = {
                                                    val teksBadge = if (admin.status.equals("Aktif", ignoreCase = true)) {
                                                        admin.peran
                                                    } else {
                                                        stringResource(R.string.status_nonaktif)
                                                    }
                                                    val warnaContainer = if (admin.status.equals("Aktif", ignoreCase = true)) {
                                                        MaterialTheme.colorScheme.primaryContainer
                                                    } else {
                                                        WarnaMakanYuk.statusPendingContainer
                                                    }
                                                    val warnaKonten = if (admin.status.equals("Aktif", ignoreCase = true)) {
                                                        MaterialTheme.colorScheme.onPrimaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.onTertiaryContainer
                                                    }
                                                    Surface(
                                                        shape = RoundedCornerShape(
                                                            dimensionResource(R.dimen.radius_small)
                                                        ),
                                                        color = warnaContainer,
                                                        contentColor = warnaKonten
                                                    ) {
                                                        Text(
                                                            text = teksBadge,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(
                                                                horizontal = dimensionResource(
                                                                    R.dimen.padding_small
                                                                ),
                                                                vertical = dimensionResource(
                                                                    R.dimen.padding_extra_small
                                                                )
                                                            )
                                                        )
                                                    }
                                                },
                                                index = index,
                                                total = uiState.daftarAdmin.size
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
            judul = stringResource(R.string.dialog_hapus_judul),
            pesan = stringResource(
                R.string.dialog_hapus_admin_pesan,
                target.nama_admin,
                target.uname
            ),
            teksKonfirmasi = stringResource(R.string.aksi_hapus),
            onKonfirmasi = viewModel::konfirmasiHapus,
            onBatal = viewModel::batalHapus,
            destruktif = true,
            sedangMemuat = uiState.sedangMenghapus
        )
    }

    uiState.targetReset?.let { target ->
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_reset_password_judul),
            pesan = stringResource(
                R.string.dialog_reset_password_pesan,
                target.nama_admin,
                target.uname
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
