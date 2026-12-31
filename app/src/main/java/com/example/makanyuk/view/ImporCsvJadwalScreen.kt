package com.example.makanyuk.view

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.ImporCsvJadwalViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImporCsvJadwalScreen(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ImporCsvJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val paddingExtraSmall = dimensionResource(R.dimen.padding_extra_small)
    val radiusCard = dimensionResource(R.dimen.radius_card)

    val launcherPilihCsv = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            when (val hasil = withContext(Dispatchers.IO) { bacaBerkasCsv(context, uri) }) {
                is HasilBacaCsv.Berhasil -> viewModel.pilihBerkas(hasil.nama, hasil.konten)
                HasilBacaCsv.TerlaluBesar -> viewModel.laporkanErrorLokal(
                    context.getString(R.string.pesan_berkas_csv_terlalu_besar)
                )
                HasilBacaCsv.Gagal -> viewModel.laporkanErrorLokal(
                    context.getString(R.string.pesan_berkas_csv_gagal_baca)
                )
            }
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

    BackHandler(enabled = uiState.sedangImpor) {}

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_impor_csv_jadwal),
                    onKembali = { if (!uiState.sedangImpor) onKembali() },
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
                Column(
                    modifier = Modifier
                        .widthIn(max = dimensionResource(R.dimen.width_content_max))
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(
                            horizontal = dimensionResource(R.dimen.padding_screen),
                            vertical = paddingMedium
                        ),
                    verticalArrangement = Arrangement.spacedBy(paddingMedium)
                ) {
                    val langkahAktif = when {
                        uiState.hasilSukses != null -> 2
                        !uiState.kontenCsv.isNullOrBlank() -> 1
                        else -> 0
                    }
                    StepperLangkah(
                        daftarLangkah = listOf(
                            stringResource(R.string.langkah_berkas),
                            stringResource(R.string.langkah_impor)
                        ),
                        langkahAktif = langkahAktif
                    )

                    KartuKaca {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(paddingSmall)
                        ) {
                            Text(
                                text = stringResource(R.string.impor_jadwal_penjelasan_format),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon_chip))
                                )
                                Text(
                                    text = stringResource(R.string.impor_catatan_batal),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    DropdownPilihan(
                        label = stringResource(R.string.label_periode),
                        pilihan = uiState.daftarPeriode.map { it.label },
                        terpilih = uiState.labelPeriodeTerpilih,
                        onPilih = viewModel::pilihPeriode,
                        enabled = !uiState.sedangMemuatPeriode &&
                            !uiState.sedangImpor &&
                            uiState.daftarPeriode.isNotEmpty(),
                        pesanError = uiState.pesanGagalMuatPeriode
                    )

                    if (uiState.pesanGagalMuatPeriode != null) {
                        TextButton(
                            onClick = viewModel::muatPeriode,
                            enabled = !uiState.sedangMemuatPeriode
                        ) {
                            Text(text = stringResource(R.string.aksi_coba_lagi))
                        }
                    } else if (!uiState.sedangMemuatPeriode && uiState.daftarPeriode.isEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(dimensionResource(R.dimen.size_icon_chip))
                            )
                            Text(
                                text = stringResource(R.string.pesan_belum_ada_periode),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    TombolSekunder(
                        teks = stringResource(R.string.aksi_pilih_berkas_csv),
                        onClick = {
                            launcherPilihCsv.launch(
                                arrayOf(
                                    "text/csv",
                                    "text/comma-separated-values",
                                    "text/plain",
                                    "*/*"
                                )
                            )
                        },
                        enabled = !uiState.sedangImpor,
                        modifier = Modifier.fillMaxWidth(),
                        ikon = Icons.Outlined.UploadFile
                    )

                    if (uiState.namaBerkas != null) {
                        Text(
                            text = stringResource(
                                R.string.format_impor_berkas_terpilih,
                                uiState.namaBerkas.orEmpty(),
                                uiState.perkiraanBaris
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = paddingSmall)
                        )
                    }

                    TombolUtama(
                        teks = stringResource(R.string.aksi_impor),
                        onClick = viewModel::impor,
                        enabled = !uiState.kontenCsv.isNullOrBlank() &&
                            uiState.periodeIdTerpilih.isNotBlank(),
                        sedangMemuat = uiState.sedangImpor,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val hasilSukses = uiState.hasilSukses
                    if (hasilSukses != null) {
                        val labelPeriodeHasil = if (
                            hasilSukses.semester.isNotBlank() &&
                            hasilSukses.tahun_ajaran.isNotBlank()
                        ) {
                            stringResource(
                                R.string.format_periode,
                                hasilSukses.semester,
                                hasilSukses.tahun_ajaran
                            )
                        } else {
                            hasilSukses.periode_id.ifBlank { uiState.labelPeriodeTerpilih }
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(radiusCard),
                            color = WarnaMakanYuk.statusSuccessContainer,
                            contentColor = WarnaMakanYuk.statusSuccess
                        ) {
                            Row(
                                modifier = Modifier.padding(paddingMedium),
                                horizontalArrangement = Arrangement.spacedBy(paddingSmall),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(paddingExtraSmall)) {
                                    Text(
                                        text = stringResource(R.string.impor_hasil_judul),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = stringResource(
                                            R.string.format_impor_jadwal_hasil_rincian,
                                            hasilSukses.jumlah_berhasil,
                                            hasilSukses.jumlah_pengguna,
                                            labelPeriodeHasil
                                        ),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    if (!uiState.pesanErrorUmum.isNullOrBlank() || uiState.daftarErrorBaris.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(radiusCard),
                            color = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ) {
                            Column(
                                modifier = Modifier.padding(paddingMedium),
                                verticalArrangement = Arrangement.spacedBy(paddingExtraSmall)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(paddingSmall),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.ErrorOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
                                    )
                                    Text(
                                        text = stringResource(R.string.impor_gagal_judul),
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                if (!uiState.pesanErrorUmum.isNullOrBlank()) {
                                    Text(
                                        text = uiState.pesanErrorUmum.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                uiState.daftarErrorBaris.forEach { detail ->
                                    Text(
                                        text = "• $detail",
                                        style = MaterialTheme.typography.bodySmall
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
