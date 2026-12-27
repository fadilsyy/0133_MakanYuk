package com.example.makanyuk.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.FormJadwalViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormJadwalScreen(
    judul: String,
    isUbah: Boolean,
    onKembali: () -> Unit,
    onBerhasil: (String) -> Unit = { onKembali() },
    viewModel: FormJadwalViewModel = viewModel(factory = PenyediaViewModel.Factory)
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

    val siapSimpan = isUbah || (
        uiState.daftarOpsi.isNotEmpty() &&
            uiState.daftarMatakuliah.isNotEmpty() &&
            uiState.daftarPeriode.isNotEmpty()
        )

    KerangkaForm(
        judul = judul,
        onKembali = onKembali,
        onSimpan = viewModel::simpan,
        simpanAktif = !uiState.sedangMenyimpan && siapSimpan,
        sedangMemuat = uiState.sedangMenyimpan,
        snackbarHostState = snackbarHostState
    ) {
        if (isUbah) {
            KolomBacaSaja(
                nilai = uiState.namaBacaSaja,
                label = stringResource(R.string.label_nama)
            )
            KolomBacaSaja(
                nilai = uiState.jenisBacaSaja,
                label = stringResource(R.string.label_jenis)
            )
            KolomBacaSaja(
                nilai = uiState.periodeBacaSaja,
                label = stringResource(R.string.label_periode)
            )
            DropdownPilihan(
                label = stringResource(R.string.label_matakuliah),
                pilihan = uiState.daftarMatakuliah.map { it.label },
                terpilih = uiState.labelMkTerpilih,
                onPilih = viewModel::pilihMatakuliah,
                enabled = !uiState.sedangMenyimpan && uiState.daftarMatakuliah.isNotEmpty(),
                pesanError = uiState.kesalahanField["kode_mk"]
            )
        } else {
            DropdownPilihan(
                label = stringResource(R.string.label_periode),
                pilihan = uiState.daftarPeriode.map { it.label },
                terpilih = uiState.labelPeriodeTerpilih,
                onPilih = viewModel::pilihPeriode,
                enabled = !uiState.sedangMenyimpan && uiState.daftarPeriode.isNotEmpty(),
                pesanError = uiState.kesalahanField["periode_id"]
            )
            if (uiState.daftarPeriode.isEmpty()) {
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
                        text = stringResource(R.string.pesan_belum_ada_periode),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            DropdownPilihan(
                label = stringResource(R.string.label_asisten_atau_instruktur),
                pilihan = uiState.daftarOpsi.map { it.label },
                terpilih = uiState.labelTerpilih,
                onPilih = viewModel::pilihAnggota,
                enabled = !uiState.sedangMenyimpan && uiState.daftarOpsi.isNotEmpty(),
                pesanError = uiState.kesalahanField["uname"]
            )
            if (uiState.daftarOpsi.isEmpty()) {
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
                        text = stringResource(R.string.pesan_belum_ada_anggota),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            DropdownPilihan(
                label = stringResource(R.string.label_matakuliah),
                pilihan = uiState.daftarMatakuliah.map { it.label },
                terpilih = uiState.labelMkTerpilih,
                onPilih = viewModel::pilihMatakuliah,
                enabled = !uiState.sedangMenyimpan && uiState.daftarMatakuliah.isNotEmpty(),
                pesanError = uiState.kesalahanField["kode_mk"]
            )
            if (uiState.daftarMatakuliah.isEmpty()) {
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
                        text = stringResource(R.string.pesan_belum_ada_matakuliah),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        PilihanHari(
            hariTerpilih = uiState.hariTerpilih,
            onToggleHari = { if (!uiState.sedangMenyimpan) viewModel.toggleHari(it) },
            pesanError = uiState.kesalahanField["hari"]
        )
    }
}
