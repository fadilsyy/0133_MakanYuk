package com.example.makanyuk.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.LoginViewModel
import com.example.makanyuk.viewmodel.PenyediaViewModel

@Composable
fun LoginScreen(
    onLogin: (String) -> Unit,
    modifier: Modifier = Modifier,
    sesiBerakhir: Boolean = false,
    onSesiBerakhirDikonsumsi: () -> Unit = {},
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pesan by viewModel.pesan.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val teksSesiBerakhir = stringResource(R.string.pesan_sesi_berakhir)

    LaunchedEffect(uiState.peranBerhasil) {
        val peran = uiState.peranBerhasil
        if (peran != null) {
            onLogin(peran)
            viewModel.resetNavigasi()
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

    LaunchedEffect(sesiBerakhir) {
        if (sesiBerakhir) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(teksSesiBerakhir)
            onSesiBerakhirDikonsumsi()
        }
    }

    val paddingScreen = dimensionResource(R.dimen.padding_screen)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingLarge = dimensionResource(R.dimen.padding_large)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val radiusHero = dimensionResource(R.dimen.radius_hero_bottom)
    val pesanBanner = if (!uiState.alamatServerValid) {
        stringResource(R.string.pesan_alamat_server_belum_diisi)
    } else {
        uiState.pesanErrorLogin
    }

    LatarKaca(modifier = modifier) {
        AturIkonStatusBar(ikonTerang = true)
        KonfirmasiKeluarAplikasi(aktif = true)
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                PesanHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Full-Bleed Espresso menyatu ke status bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = WarnaMakanYuk.heroSurface)
                        .statusBarsPadding()
                        .padding(
                            start = paddingLarge,
                            end = paddingLarge,
                            top = paddingLarge,
                            bottom = paddingLarge
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = dimensionResource(R.dimen.width_content_max))
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(paddingSmall)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_logo_makanyuk),
                            contentDescription = null,
                            modifier = Modifier.size(dimensionResource(R.dimen.size_fab))
                        )
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarnaMakanYuk.heroOnSurface
                        )
                    }
                }

                // Overlap aman via Box (tanpa negative offset): latar Espresso di belakang kartu form
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.padding_extra_large) + paddingMedium)
                            .background(
                                color = WarnaMakanYuk.heroSurface,
                                shape = RoundedCornerShape(
                                    bottomStart = radiusHero,
                                    bottomEnd = radiusHero
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .widthIn(max = dimensionResource(R.dimen.width_content_max))
                            .fillMaxWidth()
                            .padding(
                                start = paddingScreen,
                                end = paddingScreen,
                                bottom = paddingLarge
                            ),
                        verticalArrangement = Arrangement.spacedBy(paddingMedium)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            shadowElevation = dimensionResource(R.dimen.elevation_login_card)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(paddingMedium),
                                verticalArrangement = Arrangement.spacedBy(paddingMedium)
                            ) {
                                KolomTeks(
                                    nilai = uiState.uname,
                                    onNilaiBerubah = viewModel::ubahUname,
                                    label = stringResource(R.string.label_uname),
                                    enabled = !uiState.sedangMemuat,
                                    pesanError = uiState.kesalahanField["uname"]
                                )
                                KolomPassword(
                                    nilai = uiState.password,
                                    onNilaiBerubah = viewModel::ubahPassword,
                                    label = stringResource(R.string.label_password),
                                    enabled = !uiState.sedangMemuat,
                                    pesanError = uiState.kesalahanField["password"]
                                )
                                if (!pesanBanner.isNullOrBlank()) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_medium)),
                                        color = MaterialTheme.colorScheme.errorContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(paddingMedium),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(paddingSmall)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ErrorOutline,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                                modifier = Modifier.size(dimensionResource(R.dimen.size_icon_small))
                                            )
                                            Text(
                                                text = pesanBanner,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        TombolUtama(
                            teks = stringResource(R.string.aksi_login),
                            onClick = viewModel::login,
                            modifier = Modifier.fillMaxWidth(),
                            sedangMemuat = uiState.sedangMemuat
                        )
                    }
                }
            }
        }
    }
}
