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
import com.example.makanyuk.viewmodel.FormLogViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormLogScreen(
    judul: String,
    isUbah: Boolean,
    onKembali: () -> Unit,
    onBerhasil: (String) -> Unit = { onKembali() },
    viewModel: FormLogViewModel = viewModel(factory = PenyediaViewModel.Factory)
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

    val adaAnggota = isUbah || uiState.daftarOpsi.isNotEmpty()

    KerangkaForm(
        judul = judul,
        onKembali = onKembali,
        onSimpan = viewModel::simpan,
        simpanAktif = !uiState.sedangMenyimpan && adaAnggota,
        sedangMemuat = uiState.sedangMenyimpan,
        snackbarHostState = snackbarHostState
    ) {
        if (isUbah) {
            KolomBacaSaja(
                nilai = uiState.penerimaBacaSaja,
                label = stringResource(R.string.label_penerima)
            )
            KolomBacaSaja(
                nilai = uiState.waktuKirim,
                label = stringResource(R.string.label_waktu_kirim)
            )
        } else {
            DropdownPilihan(
                label = stringResource(R.string.label_penerima),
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
            KolomTeks(
                nilai = uiState.waktuKirim,
                onNilaiBerubah = viewModel::ubahWaktuKirim,
                label = stringResource(R.string.label_waktu_kirim),
                enabled = !uiState.sedangMenyimpan,
                pesanError = uiState.kesalahanField["waktu_kirim"]
            )
        }
        KolomTeks(
            nilai = uiState.keterangan,
            onNilaiBerubah = viewModel::ubahKeterangan,
            label = stringResource(R.string.label_keterangan),
            enabled = !uiState.sedangMenyimpan,
            singleLine = false,
            minLines = 3,
            pesanError = uiState.kesalahanField["keterangan"]
        )
    }
}
