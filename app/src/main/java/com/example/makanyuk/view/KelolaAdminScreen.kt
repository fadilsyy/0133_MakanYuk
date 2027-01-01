package com.example.makanyuk.view

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.LocalReducedMotion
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
    onDetail: (String) -> Unit,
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
    val modePilihAktif = uiState.idTerpilih.isNotEmpty()
    val daftarBolehHapus = uiState.daftarAdmin.filter { it.boleh_hapus }
    val semuaTerpilih = daftarBolehHapus.isNotEmpty() &&
        daftarBolehHapus.all { it.uname in uiState.idTerpilih }

    BackHandler(enabled = modePilihAktif) {
        viewModel.keluarModePilih()
    }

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
                        judul = stringResource(R.string.judul_kelola_admin),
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
            },
            floatingActionButton = {
                val kosongTanpaKueri = statusTampilan == StatusTampilanKelolaAdmin.KOSONG &&
                    uiState.kueri.isBlank()
                if (!modePilihAktif && !kosongTanpaKueri) {
                    TombolTambah(onClick = onTambah)
                }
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

                    WadahTarikSegar(
                        isRefreshing = uiState.sedangMemuat && uiState.daftarAdmin.isNotEmpty(),
                        onRefresh = viewModel::muatDaftar,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        val kurangiAnimasi = LocalReducedMotion.current
                        AnimatedContent(
                            targetState = statusTampilan,
                            transitionSpec = { transisiStatusKonten(kurangiAnimasi) },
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
                                            keterangan = if (adaKueri) {
                                                stringResource(R.string.pesan_kosong_pencarian_keterangan)
                                            } else {
                                                ""
                                            },
                                            teksTombol = if (adaKueri) null else stringResource(R.string.aksi_tambah),
                                            onTombolClick = if (adaKueri) null else onTambah,
                                            teksTombolSekunder = if (adaKueri) {
                                                stringResource(R.string.aksi_bersihkan_pencarian)
                                            } else {
                                                null
                                            },
                                            onTombolSekunderClick = if (adaKueri) {
                                                { viewModel.ubahKueri("") }
                                            } else {
                                                null
                                            }
                                        )
                                    }
                                }

                                StatusTampilanKelolaAdmin.SIAP -> {
                                    val kurangiAnimasi = LocalReducedMotion.current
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
                                            val isAktif = admin.status.equals("Aktif", ignoreCase = true)
                                            BarisDaftarKelola(
                                                modifier = if (kurangiAnimasi) Modifier else Modifier.animateItem(),
                                                nama = admin.nama_admin,
                                                barisPendukung = admin.uname,
                                                onKlikBaris = { onDetail(admin.uname) },
                                                onDetail = { onDetail(admin.uname) },
                                                onUbah = { onUbah(admin.uname) },
                                                onResetPassword = { viewModel.mintaResetPassword(admin) },
                                                onHapus = { viewModel.mintaHapus(admin) },
                                                chipSamping = if (!isAktif) {
                                                    {
                                                        ChipStatus(
                                                            teks = stringResource(R.string.status_nonaktif),
                                                            varian = VarianStatusChip.MENUNGGU
                                                        )
                                                    }
                                                } else {
                                                    null
                                                },
                                                index = index,
                                                total = uiState.daftarAdmin.size,
                                                bolehHapus = admin.boleh_hapus,
                                                modePilihAktif = modePilihAktif,
                                                terpilih = admin.uname in uiState.idTerpilih,
                                                onLongClick = { viewModel.mulaiPilih(admin) },
                                                onTogglePilih = { viewModel.togglePilih(admin) }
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

    if (uiState.konfirmasiHapusBanyak) {
        DialogKonfirmasi(
            pesan = stringResource(
                R.string.dialog_hapus_banyak_data_pesan,
                uiState.idTerpilih.size
            ),
            teksKonfirmasi = stringResource(R.string.aksi_hapus),
            onKonfirmasi = viewModel::konfirmasiHapusBanyak,
            onBatal = viewModel::batalHapusBanyak,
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
