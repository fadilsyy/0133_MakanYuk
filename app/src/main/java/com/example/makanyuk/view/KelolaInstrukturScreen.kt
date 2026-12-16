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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CoPresent
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
                        placeholder = stringResource(R.string.pencarian_instruktur),
                        modifier = Modifier.padding(top = paddingSmall)
                    )

                    when {
                        uiState.sedangMemuat -> {
                            IndikatorMuat(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        }

                        uiState.pesanGagalMuat != null -> {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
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

                        uiState.daftarInstruktur.isEmpty() -> {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                val adaKueri = uiState.kueri.isNotBlank()
                                StatusKosong(
                                    ikon = Icons.Outlined.CoPresent,
                                    judul = stringResource(
                                        if (adaKueri) {
                                            R.string.pesan_kosong_pencarian_judul
                                        } else {
                                            R.string.pesan_kosong_instruktur_judul
                                        }
                                    ),
                                    keterangan = stringResource(
                                        if (adaKueri) {
                                            R.string.pesan_kosong_pencarian_keterangan
                                        } else {
                                            R.string.pesan_kosong_instruktur_keterangan
                                        }
                                    )
                                )
                            }
                        }

                        else -> {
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
                                items(uiState.daftarInstruktur, key = { it.uname }) { instruktur ->
                                    KartuInstruktur(
                                        instruktur = instruktur,
                                        onUbah = { onUbah(instruktur.uname) },
                                        onHapus = { viewModel.mintaHapus(instruktur) },
                                        onResetPassword = { viewModel.mintaResetPassword(instruktur) }
                                    )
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
                R.string.dialog_hapus_instruktur_pesan,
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

@Composable
private fun KartuInstruktur(
    instruktur: InstrukturModel,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    onResetPassword: () -> Unit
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
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_icon_box))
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(paddingSmall)
            ) {
                TombolTeks(
                    teks = stringResource(R.string.aksi_reset_password),
                    onClick = onResetPassword,
                    modifier = Modifier.weight(1f),
                    ikon = Icons.Outlined.LockReset
                )
                TombolSekunder(
                    teks = stringResource(R.string.aksi_ubah),
                    onClick = onUbah,
                    compact = true,
                    ikon = Icons.Outlined.Edit
                )
                Surface(
                    onClick = onHapus,
                    modifier = Modifier.sizeIn(
                        minWidth = dimensionResource(R.dimen.size_touch_min),
                        minHeight = dimensionResource(R.dimen.size_touch_min)
                    ),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.aksi_hapus),
                            modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
                        )
                    }
                }
            }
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
