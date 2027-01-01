package com.example.makanyuk.view

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.LocalReducedMotion
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.KelolaAsistenViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class StatusTampilanKelolaAsisten {
    MEMUAT,
    GAGAL,
    KOSONG,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaAsistenScreen(
    onKembali: () -> Unit,
    onImporCsv: () -> Unit,
    onTambah: () -> Unit,
    onUbah: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanSukses: String? = null,
    onPesanSuksesDikonsumsi: () -> Unit = {},
    viewModel: KelolaAsistenViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var kontenTemplateTertunda by remember { mutableStateOf<String?>(null) }
    var speedDialTerbuka by rememberSaveable { mutableStateOf(false) }

    val launcherSimpanTemplate = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val konten = kontenTemplateTertunda
        kontenTemplateTertunda = null
        if (uri == null || konten == null) return@rememberLauncherForActivityResult
        scope.launch {
            val berhasil = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(konten.toByteArray(Charsets.UTF_8))
                    } != null
                }.getOrDefault(false)
            }
            viewModel.catatHasilSimpanTemplate(berhasil)
        }
    }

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
    val kurangiAnimasi = LocalReducedMotion.current
    val modePilihAktif = uiState.idTerpilih.isNotEmpty()
    val daftarBolehHapus = uiState.daftarAsisten.filter { it.boleh_hapus }
    val semuaTerpilih = daftarBolehHapus.isNotEmpty() &&
        daftarBolehHapus.all { it.uname in uiState.idTerpilih }

    BackHandler(enabled = modePilihAktif) {
        viewModel.keluarModePilih()
    }

    val statusTampilan = when {
        uiState.sedangMemuat && uiState.daftarAsisten.isEmpty() -> StatusTampilanKelolaAsisten.MEMUAT
        uiState.pesanGagalMuat != null && uiState.daftarAsisten.isEmpty() -> StatusTampilanKelolaAsisten.GAGAL
        uiState.daftarAsisten.isEmpty() -> StatusTampilanKelolaAsisten.KOSONG
        else -> StatusTampilanKelolaAsisten.SIAP
    }

    LatarKaca(modifier = modifier) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                        judul = stringResource(R.string.judul_kelola_asisten),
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
                        placeholder = stringResource(R.string.pencarian_asisten),
                        modifier = Modifier.padding(top = paddingSmall)
                    )

                    WadahTarikSegar(
                        isRefreshing = uiState.sedangMemuat && uiState.daftarAsisten.isNotEmpty(),
                        onRefresh = viewModel::muatDaftar,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        AnimatedContent(
                            targetState = statusTampilan,
                            transitionSpec = { transisiStatusKonten(kurangiAnimasi) },
                            label = "kelola_asisten_state"
                        ) { status ->
                            when (status) {
                                StatusTampilanKelolaAsisten.MEMUAT -> {
                                    SkeletonDaftar()
                                }

                                StatusTampilanKelolaAsisten.GAGAL -> {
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

                                StatusTampilanKelolaAsisten.KOSONG -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val adaKueri = uiState.kueri.isNotBlank()
                                        StatusKosong(
                                            ikon = Icons.Outlined.Groups,
                                            judul = stringResource(
                                                if (adaKueri) {
                                                    R.string.pesan_kosong_pencarian_judul
                                                } else {
                                                    R.string.pesan_kosong_asisten_judul
                                                }
                                            ),
                                            keterangan = if (adaKueri) {
                                                stringResource(R.string.pesan_kosong_pencarian_keterangan)
                                            } else {
                                                ""
                                            },
                                            teksTombol = if (adaKueri) null else stringResource(R.string.aksi_tambah_manual),
                                            onTombolClick = if (adaKueri) null else onTambah,
                                            teksTombolSekunder = stringResource(
                                                if (adaKueri) {
                                                    R.string.aksi_bersihkan_pencarian
                                                } else {
                                                    R.string.aksi_impor_csv
                                                }
                                            ),
                                            onTombolSekunderClick = if (adaKueri) {
                                                { viewModel.ubahKueri("") }
                                            } else {
                                                onImporCsv
                                            }
                                        )
                                    }
                                }

                                StatusTampilanKelolaAsisten.SIAP -> {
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
                                            items = uiState.daftarAsisten,
                                            key = { _, asisten -> asisten.uname }
                                        ) { index, asisten ->
                                            BarisDaftarKelola(
                                                modifier = if (kurangiAnimasi) Modifier else Modifier.animateItem(),
                                                nama = asisten.nama,
                                                barisPendukung = "${asisten.uname} • ${asisten.id_tele}",
                                                onKlikBaris = { onUbah(asisten.uname) },
                                                onUbah = { onUbah(asisten.uname) },
                                                onResetPassword = { viewModel.mintaResetPassword(asisten) },
                                                onHapus = { viewModel.mintaHapus(asisten) },
                                                bolehHapus = asisten.boleh_hapus,
                                                modePilihAktif = modePilihAktif,
                                                terpilih = asisten.uname in uiState.idTerpilih,
                                                onLongClick = { viewModel.mulaiPilih(asisten) },
                                                onTogglePilih = { viewModel.togglePilih(asisten) },
                                                chipSamping = if (!asisten.status.equals("Aktif", ignoreCase = true)) {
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
                                                total = uiState.daftarAsisten.size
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
            val kosongTanpaKueri = statusTampilan == StatusTampilanKelolaAsisten.KOSONG &&
                uiState.kueri.isBlank()
            val tampilFab = !modePilihAktif && !kosongTanpaKueri
            if (speedDialTerbuka && tampilFab) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.scrim)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClickLabel = stringResource(R.string.cd_tutup_menu_tambah),
                            onClick = { speedDialTerbuka = false }
                        )
                )
            }
            if (tampilFab) {
                TombolSpeedDial(
                    onTambahManual = onTambah,
                    onImporCsv = onImporCsv,
                    onEksporCsv = viewModel::mintaEksporCsv,
                    terbuka = speedDialTerbuka,
                    onUbahTerbuka = { speedDialTerbuka = it },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(paddingMedium)
                )
            }
        }
    }

    uiState.targetHapus?.let { target ->
        DialogKonfirmasi(
            pesan = stringResource(
                R.string.dialog_hapus_asisten_pesan,
                target.nama,
                target.uname
            ),
            teksKonfirmasi = stringResource(R.string.aksi_hapus),
            onKonfirmasi = viewModel::konfirmasiHapus,
            onBatal = viewModel::batalHapus,
            destruktif = true,
            sedangMemuat = uiState.sedangMenghapus
        )
    }

    if (uiState.konfirmasiEksporCsv) {
        DialogKonfirmasi(
            pesan = stringResource(R.string.dialog_template_csv_pesan),
            teksKonfirmasi = stringResource(R.string.aksi_template_csv),
            onKonfirmasi = {
                viewModel.siapkanTemplateCsv { namaBerkas, konten ->
                    kontenTemplateTertunda = konten
                    launcherSimpanTemplate.launch(namaBerkas)
                }
            },
            onBatal = viewModel::batalEksporCsv,
            sedangMemuat = uiState.sedangUnduhTemplate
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
                target.nama,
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
