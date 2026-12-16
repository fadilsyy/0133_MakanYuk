package com.example.makanyuk.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CoPresent
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.InstrukturModel
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.KelolaInstrukturViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaInstrukturScreen(
    onKembali: () -> Unit,
    onImporCsv: () -> Unit,
    onTambah: () -> Unit,
    onUbah: (String) -> Unit,
    modifier: Modifier = Modifier,
    pesanSukses: String? = null,
    onPesanSuksesDikonsumsi: () -> Unit = {},
    viewModel: KelolaInstrukturViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val daftarInstruktur by viewModel.daftarInstruktur.collectAsState()
    var kueri by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_kelola_instruktur),
                    onKembali = onKembali,
                    isScrolled = listState.canScrollBackward,
                    actions = {
                        IconButton(
                            onClick = onImporCsv,
                            modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.UploadFile,
                                contentDescription = stringResource(R.string.cd_impor_csv)
                            )
                        }
                    }
                )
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
                        nilai = kueri,
                        onNilaiBerubah = { kueri = it },
                        placeholder = stringResource(R.string.pencarian_instruktur),
                        modifier = Modifier.padding(top = paddingSmall)
                    )

                    if (daftarInstruktur.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            StatusKosong(
                                ikon = Icons.Outlined.CoPresent,
                                judul = stringResource(R.string.pesan_kosong_instruktur_judul),
                                keterangan = stringResource(R.string.pesan_kosong_instruktur_keterangan)
                            )
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(
                                top = paddingMedium,
                                bottom = dimensionResource(R.dimen.padding_list_bottom)
                            ),
                            verticalArrangement = Arrangement.spacedBy(paddingMedium)
                        ) {
                            items(daftarInstruktur) { instruktur ->
                                KartuInstruktur(
                                    instruktur = instruktur,
                                    onUbah = { onUbah(instruktur.uname) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuInstruktur(
    instruktur: InstrukturModel,
    onUbah: () -> Unit
) {
    val paddingSmall = dimensionResource(R.dimen.padding_small)

    KartuKaca {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(
                dimensionResource(R.dimen.padding_extra_small)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = dimensionResource(R.dimen.padding_extra_small)),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.size_icon_container))
                        .background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(dimensionResource(R.dimen.size_icon))
                    )
                }
                Text(
                    text = instruktur.nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            BarisDataInstruktur(ikon = Icons.Outlined.Badge, nilai = instruktur.uname)
            BarisDataInstruktur(ikon = Icons.Outlined.AlternateEmail, nilai = instruktur.id_tele)

            HorizontalDivider(
                modifier = Modifier.padding(vertical = paddingSmall),
                thickness = dimensionResource(R.dimen.border_width),
                color = WarnaMakanYuk.divider
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(paddingSmall)
            ) {
                TombolSekunder(
                    teks = stringResource(R.string.aksi_ubah),
                    onClick = onUbah,
                    modifier = Modifier.weight(1f),
                    compact = true,
                    ikon = Icons.Outlined.Edit
                )
                TombolDestruktif(
                    teks = stringResource(R.string.aksi_hapus),
                    onClick = {},
                    modifier = Modifier.weight(1f),
                    compact = true,
                    ikon = Icons.Outlined.Delete
                )
            }

            TombolTeks(
                teks = stringResource(R.string.aksi_reset_password),
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                ikon = Icons.Outlined.LockReset
            )
        }
    }
}

@Composable
private fun BarisDataInstruktur(
    ikon: ImageVector,
    nilai: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
    ) {
        Icon(
            imageVector = ikon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
