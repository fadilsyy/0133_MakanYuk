package com.example.makanyuk.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Campaign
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
fun BroadcastScreen(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val pesanBelumTersedia = stringResource(R.string.pesan_belum_tersedia)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)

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
                    judul = stringResource(R.string.judul_broadcast),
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
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(
                            horizontal = dimensionResource(R.dimen.padding_screen),
                            vertical = paddingMedium
                        ),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
                ) {
                    KartuKaca {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(paddingMedium)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(dimensionResource(R.dimen.size_icon_container))
                                    .background(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(
                                            dimensionResource(R.dimen.radius_icon_box)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Campaign,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(dimensionResource(R.dimen.size_icon))
                                )
                            }
                            Text(
                                text = stringResource(R.string.broadcast_penjelasan),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    TombolUtama(
                        teks = stringResource(R.string.aksi_kirim_broadcast),
                        onClick = tampilkanBelumTersedia,
                        modifier = Modifier.fillMaxWidth(),
                        ikon = Icons.AutoMirrored.Outlined.Send
                    )
                }
            }
        }
    }
}
