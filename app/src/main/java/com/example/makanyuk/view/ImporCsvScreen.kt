package com.example.makanyuk.view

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImporCsvScreen(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val pesanBelumTersedia = stringResource(R.string.pesan_belum_tersedia)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    val tampilkanBelumTersedia: () -> Unit = {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(pesanBelumTersedia)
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
                                horizontalArrangement = Arrangement.spacedBy(
                                    dimensionResource(R.dimen.padding_extra_small)
                                )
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
                        onClick = tampilkanBelumTersedia,
                        modifier = Modifier.fillMaxWidth(),
                        ikon = Icons.Outlined.Download
                    )

                    TombolSekunder(
                        teks = stringResource(R.string.aksi_pilih_berkas_csv),
                        onClick = tampilkanBelumTersedia,
                        modifier = Modifier.fillMaxWidth(),
                        ikon = Icons.Outlined.UploadFile
                    )

                    Text(
                        text = stringResource(R.string.impor_belum_ada_berkas),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = paddingSmall)
                    )

                    TombolUtama(
                        teks = stringResource(R.string.aksi_impor),
                        onClick = tampilkanBelumTersedia,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
