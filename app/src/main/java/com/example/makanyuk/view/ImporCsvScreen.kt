package com.example.makanyuk.view

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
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
import androidx.compose.material.icons.outlined.Download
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.ImporCsvViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private const val BATAS_BYTE_CSV = 450_000

private sealed interface HasilBacaCsv {
    data class Berhasil(val nama: String, val konten: String) : HasilBacaCsv
    data object TerlaluBesar : HasilBacaCsv
    data object Gagal : HasilBacaCsv
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImporCsvScreen(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ImporCsvViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var kontenTemplateTertunda by remember { mutableStateOf<String?>(null) }

    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val paddingExtraSmall = dimensionResource(R.dimen.padding_extra_small)
    val radiusCard = dimensionResource(R.dimen.radius_card)
    val sibuk = uiState.sedangUnduhTemplate || uiState.sedangImpor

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

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_impor_csv),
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
                    KartuKaca {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(paddingSmall)
                        ) {
                            Text(
                                text = stringResource(R.string.impor_format_berkas),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.impor_penjelasan_format),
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

                    TombolSekunder(
                        teks = stringResource(R.string.aksi_unduh_template_csv),
                        onClick = {
                            viewModel.siapkanTemplateCsv { namaBerkas, konten ->
                                kontenTemplateTertunda = konten
                                launcherSimpanTemplate.launch(namaBerkas)
                            }
                        },
                        enabled = !sibuk,
                        modifier = Modifier.fillMaxWidth(),
                        ikon = Icons.Outlined.Download
                    )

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
                        enabled = !sibuk,
                        modifier = Modifier.fillMaxWidth(),
                        ikon = Icons.Outlined.UploadFile
                    )

                    val teksBerkas = if (uiState.namaBerkas != null) {
                        stringResource(
                            R.string.format_impor_berkas_terpilih,
                            uiState.namaBerkas.orEmpty(),
                            uiState.perkiraanBaris
                        )
                    } else {
                        stringResource(R.string.impor_belum_ada_berkas)
                    }
                    Text(
                        text = teksBerkas,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (uiState.namaBerkas != null) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = paddingSmall)
                    )

                    TombolUtama(
                        teks = stringResource(R.string.aksi_impor),
                        onClick = viewModel::impor,
                        enabled = !uiState.kontenCsv.isNullOrBlank() && !uiState.sedangUnduhTemplate,
                        sedangMemuat = uiState.sedangImpor,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val hasilSukses = uiState.hasilSukses
                    if (hasilSukses != null) {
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
                                            R.string.format_impor_hasil_rincian,
                                            hasilSukses.jumlah_berhasil,
                                            hasilSukses.jumlah_asisten,
                                            hasilSukses.jumlah_instruktur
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

private fun bacaBerkasCsv(context: Context, uri: Uri): HasilBacaCsv {
    val nama = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull() ?: uri.lastPathSegment.orEmpty().ifBlank { "data.csv" }

    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val buffer = ByteArray(8192)
            val output = ByteArrayOutputStream()
            var total = 0
            while (true) {
                val dibaca = stream.read(buffer)
                if (dibaca <= 0) break
                total += dibaca
                if (total > BATAS_BYTE_CSV) return@runCatching HasilBacaCsv.TerlaluBesar
                output.write(buffer, 0, dibaca)
            }
            HasilBacaCsv.Berhasil(nama, output.toString(Charsets.UTF_8.name()))
        } ?: HasilBacaCsv.Gagal
    }.getOrDefault(HasilBacaCsv.Gagal)
}
