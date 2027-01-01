package com.example.makanyuk.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.FormPeriodeViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPeriodeScreen(
    judul: String,
    isUbah: Boolean,
    onKembali: () -> Unit,
    onBerhasil: (String) -> Unit = { onKembali() },
    viewModel: FormPeriodeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.pesanBerhasil) {
        val teks = uiState.pesanBerhasil
        if (teks != null) {
            onBerhasil(teks)
            viewModel.resetBerhasil()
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

    if (uiState.sedangMemuatAwal || uiState.pesanGagalMuat != null) {
        LatarKaca {
            Scaffold(
                containerColor = WarnaMakanYuk.transparent,
                topBar = {
                    AppBarKelola(judul = judul, onKembali = onKembali)
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = if (uiState.sedangMemuatAwal) {
                        Alignment.TopCenter
                    } else {
                        Alignment.Center
                    }
                ) {
                    if (uiState.sedangMemuatAwal) {
                        SkeletonForm(
                            modifier = Modifier
                                .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                .fillMaxWidth()
                                .padding(
                                    horizontal = dimensionResource(R.dimen.padding_screen),
                                    vertical = dimensionResource(R.dimen.padding_medium)
                                )
                        )
                    } else {
                        StatusKosong(
                            ikon = Icons.Outlined.ErrorOutline,
                            judul = stringResource(R.string.pesan_gagal_memuat_judul),
                            keterangan = uiState.pesanGagalMuat.orEmpty(),
                            teksTombol = stringResource(R.string.aksi_coba_lagi),
                            onTombolClick = viewModel::muatDataAwal
                        )
                    }
                }
            }
        }
        return
    }

    val opsiSemester = listOf(
        stringResource(R.string.semester_ganjil),
        stringResource(R.string.semester_genap)
    )

    KerangkaForm(
        judul = judul,
        onKembali = onKembali,
        onSimpan = viewModel::simpan,
        simpanAktif = !uiState.sedangMenyimpan,
        sedangMemuat = uiState.sedangMenyimpan,
        snackbarHostState = snackbarHostState
    ) {
        KolomTeks(
            nilai = uiState.tahunAjaran,
            onNilaiBerubah = viewModel::ubahTahunAjaran,
            label = stringResource(R.string.label_tahun_ajaran),
            enabled = !uiState.sedangMenyimpan,
            pesanError = uiState.kesalahanField["tahun_ajaran"]
        )
        DropdownPilihan(
            label = stringResource(R.string.label_semester),
            pilihan = opsiSemester,
            terpilih = uiState.semester,
            onPilih = viewModel::pilihSemester,
            enabled = !uiState.sedangMenyimpan,
            pesanError = uiState.kesalahanField["semester"]
        )
        val switchAktif = !uiState.sedangMenyimpan && !uiState.sudahAktifAwal
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_medium)))
                .toggleable(
                    value = uiState.jadikanAktif,
                    enabled = switchAktif,
                    role = Role.Switch,
                    onValueChange = viewModel::ubahJadikanAktif
                )
                .heightIn(min = dimensionResource(R.dimen.size_touch_min))
                .padding(vertical = dimensionResource(R.dimen.padding_extra_small)),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.padding_extra_small)
                )
            ) {
                Text(
                    text = stringResource(R.string.label_jadikan_periode_aktif),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (uiState.sudahAktifAwal) {
                    Text(
                        text = stringResource(R.string.info_periode_sudah_aktif),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = uiState.jadikanAktif,
                onCheckedChange = null,
                enabled = switchAktif,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onSecondary,
                    checkedTrackColor = MaterialTheme.colorScheme.secondary,
                    uncheckedThumbColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    uncheckedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
        }
    }
}
