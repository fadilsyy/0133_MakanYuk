package com.example.makanyuk.view

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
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
import com.example.makanyuk.viewmodel.KelolaJadwalViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class StatusTampilanKelolaJadwal {
    MEMUAT,
    GAGAL,
    KOSONG,
    SIAP
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaJadwalScreen(
    onKembali: () -> Unit,
    onImporCsv: (String?) -> Unit,
    onTambah: () -> Unit,
    onDetail: (String, String) -> Unit,
    onUbah: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    pesanSukses: String? = null,
    onPesanSuksesDikonsumsi: () -> Unit = {},
    viewModel: KelolaJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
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
    val paddingExtraSmall = dimensionResource(R.dimen.padding_extra_small)
    val instrukturLabel = stringResource(R.string.peran_instruktur)
    val modePilihAktif = uiState.idTerpilih.isNotEmpty()
    val daftarBolehHapus = uiState.daftarJadwal.filter { it.bolehHapus }
    val semuaTerpilih = daftarBolehHapus.isNotEmpty() &&
        daftarBolehHapus.all { it.kunci in uiState.idTerpilih }

    BackHandler(enabled = modePilihAktif) {
        viewModel.keluarModePilih()
    }

    val statusTampilan = when {
        uiState.sedangMemuat && uiState.daftarJadwal.isEmpty() -> StatusTampilanKelolaJadwal.MEMUAT
        uiState.pesanGagalMuat != null && uiState.daftarJadwal.isEmpty() -> StatusTampilanKelolaJadwal.GAGAL
        uiState.daftarJadwal.isEmpty() -> StatusTampilanKelolaJadwal.KOSONG
        else -> StatusTampilanKelolaJadwal.SIAP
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
                        judul = stringResource(R.string.judul_kelola_jadwal),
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
                        placeholder = stringResource(R.string.pencarian_jadwal),
                        modifier = Modifier.padding(top = paddingSmall)
                    )

                    if (uiState.daftarPeriode.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(top = paddingSmall),
                            horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                        ) {
                            uiState.daftarPeriode.forEach { periode ->
                                ChipFilter(
                                    teks = stringResource(
                                        R.string.format_periode,
                                        periode.semester,
                                        periode.tahun_ajaran
                                    ),
                                    terpilih = uiState.periodeTerpilih == periode.periode_id,
                                    onClick = { viewModel.pilihPeriode(periode.periode_id) }
                                )
                            }
                        }
                    }

                    WadahTarikSegar(
                        isRefreshing = uiState.sedangMemuat && uiState.daftarJadwal.isNotEmpty(),
                        onRefresh = viewModel::muatDaftar,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        val kurangiAnimasi = LocalReducedMotion.current
                        AnimatedContent(
                            targetState = statusTampilan,
                            transitionSpec = { transisiStatusKonten(kurangiAnimasi) },
                            label = "kelola_jadwal_state"
                        ) { status ->
                            when (status) {
                                StatusTampilanKelolaJadwal.MEMUAT -> {
                                    SkeletonDaftar()
                                }

                                StatusTampilanKelolaJadwal.GAGAL -> {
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

                                StatusTampilanKelolaJadwal.KOSONG -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val adaKueri = uiState.kueri.isNotBlank()
                                        StatusKosong(
                                            ikon = Icons.Outlined.CalendarMonth,
                                            judul = stringResource(
                                                if (adaKueri) {
                                                    R.string.pesan_kosong_pencarian_judul
                                                } else {
                                                    R.string.pesan_kosong_jadwal_judul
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
                                                { onImporCsv(uiState.periodeTerpilih) }
                                            }
                                        )
                                    }
                                }

                                StatusTampilanKelolaJadwal.SIAP -> {
                                    val kurangiAnimasi = LocalReducedMotion.current
                                    LazyColumn(
                                        state = listState,
                                        modifier = Modifier.fillMaxSize(),
                                        contentPadding = PaddingValues(
                                            top = paddingMedium,
                                            bottom = dimensionResource(R.dimen.padding_list_bottom)
                                        ),
                                        verticalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                                    ) {
                                        itemsIndexed(
                                            items = uiState.daftarJadwal,
                                            key = { _, jadwal -> jadwal.kunci }
                                        ) { index, jadwal ->
                                            val varianJenis = if (jadwal.jenis == instrukturLabel) {
                                                VarianStatusChip.INSTRUKTUR
                                            } else {
                                                VarianStatusChip.ASISTEN
                                            }
                                            val isAktif = jadwal.status.equals("Aktif", ignoreCase = true)
                                            BarisDaftarKelola(
                                                modifier = if (kurangiAnimasi) Modifier else Modifier.animateItem(),
                                                nama = jadwal.nama,
                                                barisPendukung = stringResource(
                                                    R.string.format_jumlah_matakuliah,
                                                    jadwal.jumlahMatakuliah
                                                ),
                                                barisTambahan = jadwal.daftarHari.joinToString(", "),
                                                onKlikBaris = {
                                                    onDetail(jadwal.uname, jadwal.periodeId)
                                                },
                                                onDetail = {
                                                    onDetail(jadwal.uname, jadwal.periodeId)
                                                },
                                                onUbah = {
                                                    onUbah(jadwal.uname, jadwal.periodeId)
                                                },
                                                onHapus = { viewModel.mintaHapus(jadwal) },
                                                teksHapus = stringResource(R.string.aksi_hapus_semua_jadwal),
                                                chipSamping = {
                                                    ChipStatus(
                                                        teks = jadwal.jenis,
                                                        varian = varianJenis
                                                    )
                                                    if (!isAktif) {
                                                        ChipStatus(
                                                            teks = stringResource(
                                                                R.string.status_nonaktif
                                                            ),
                                                            varian = VarianStatusChip.MENUNGGU
                                                        )
                                                    }
                                                },
                                                containerAvatar = if (jadwal.jenis == instrukturLabel) {
                                                    WarnaMakanYuk.heroCardSurface
                                                } else {
                                                    MaterialTheme.colorScheme.primaryContainer
                                                },
                                                contentAvatar = if (jadwal.jenis == instrukturLabel) {
                                                    WarnaMakanYuk.heroOnSurface
                                                } else {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                },
                                                index = index,
                                                total = uiState.daftarJadwal.size,
                                                bolehHapus = jadwal.bolehHapus,
                                                modePilihAktif = modePilihAktif,
                                                terpilih = jadwal.kunci in uiState.idTerpilih,
                                                onLongClick = { viewModel.mulaiPilih(jadwal) },
                                                onTogglePilih = { viewModel.togglePilih(jadwal) }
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
            val kosongTanpaKueri = statusTampilan == StatusTampilanKelolaJadwal.KOSONG &&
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
                    onImporCsv = { onImporCsv(uiState.periodeTerpilih) },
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
                R.string.dialog_hapus_jadwal_pesan,
                target.nama,
                stringResource(R.string.format_jumlah_matakuliah, target.jumlahMatakuliah),
                target.daftarHari.joinToString(", ")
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
            onBatal = viewModel::batalHapusBanyak,
            destruktif = true,
            sedangMemuat = uiState.sedangMenghapus
        )
    }
}
