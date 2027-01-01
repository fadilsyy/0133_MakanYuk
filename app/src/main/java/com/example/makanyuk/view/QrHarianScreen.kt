package com.example.makanyuk.view

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloseFullscreen
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.OpenInFull
import androidx.compose.material.icons.outlined.QrCode2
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.modeldata.QrHarianModel
import com.example.makanyuk.ui.theme.LocalReducedMotion
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.PenyediaViewModel
import com.example.makanyuk.viewmodel.QrHarianViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class StatusTampilanQrHarian {
    MEMUAT,
    TIDAK_TERSEDIA,
    GAGAL,
    SIAP
}

private sealed interface StatusBitmapQr {
    data object Memuat : StatusBitmapQr
    data class Siap(val bitmap: ImageBitmap) : StatusBitmapQr
    data object Gagal : StatusBitmapQr
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrHarianScreen(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QrHarianViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val paddingMedium = dimensionResource(R.dimen.padding_medium)
    val paddingSmall = dimensionResource(R.dimen.padding_small)
    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val ukuranQrDp = dimensionResource(R.dimen.size_qr_display)
    val ukuranQrPenuhDp = dimensionResource(R.dimen.size_qr_fullscreen)
    val ukuranRenderPx = with(LocalDensity.current) { ukuranQrPenuhDp.roundToPx() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var tampilPenuh by rememberSaveable { mutableStateOf(false) }
    var tampilKonfirmasiUnduh by rememberSaveable { mutableStateOf(false) }
    var sedangMenyimpanQr by remember { mutableStateOf(false) }
    var qrTertundaSimpan by remember { mutableStateOf<QrHarianModel?>(null) }

    val launcherSimpanQr = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        val target = qrTertundaSimpan
        qrTertundaSimpan = null
        if (uri == null || target == null) return@rememberLauncherForActivityResult
        scope.launch {
            sedangMenyimpanQr = true
            val berhasil = try {
                val judul = context.getString(R.string.app_name)
                val subjudul = context.getString(R.string.judul_qr_harian)
                val infoTanggal = listOf(target.hari, formatTanggalIndonesia(target.tanggal))
                    .filter { it.isNotBlank() }
                    .joinToString(", ")
                val infoBerlaku = if (target.berlaku_hingga.isNotBlank()) {
                    "${context.getString(R.string.label_berlaku_hingga)}: " +
                        context.getString(R.string.format_waktu_wib, target.berlaku_hingga)
                } else {
                    ""
                }
                val bytes = buatPngQrHarian(
                    isiQr = target.kode_qr,
                    judul = judul,
                    subjudul = subjudul,
                    infoTanggal = infoTanggal,
                    infoBerlaku = infoBerlaku
                )
                if (bytes == null) {
                    false
                } else {
                    withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(bytes)
                            } != null
                        }.getOrDefault(false)
                    }
                }
            } finally {
                sedangMenyimpanQr = false
            }
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                context.getString(
                    if (berhasil) R.string.pesan_qr_tersimpan else R.string.pesan_qr_gagal_simpan
                )
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.muatQrHarian()
    }

    DisposableEffect(lifecycleOwner, context) {
        val window = context.cariActivityQr()?.window
        val kecerahanAwal = window?.attributes?.screenBrightness
            ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE

        fun aturKecerahan(nilai: Float) {
            val w = window ?: return
            val params = w.attributes
            params.screenBrightness = nilai
            w.attributes = params
        }

        aturKecerahan(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL)

        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    aturKecerahan(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL)
                }

                Lifecycle.Event.ON_PAUSE -> {
                    aturKecerahan(kecerahanAwal)
                }

                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            aturKecerahan(kecerahanAwal)
        }
    }

    val statusTampilan = when {
        uiState.sedangMemuat && uiState.qrHarian == null -> StatusTampilanQrHarian.MEMUAT
        uiState.tidakTersedia -> StatusTampilanQrHarian.TIDAK_TERSEDIA
        uiState.pesanGagalMuat != null && uiState.qrHarian == null -> StatusTampilanQrHarian.GAGAL
        else -> StatusTampilanQrHarian.SIAP
    }

    val qrAktif = uiState.qrHarian
    val statusBitmap by produceState<StatusBitmapQr>(
        initialValue = StatusBitmapQr.Memuat,
        key1 = qrAktif?.kode_qr,
        key2 = ukuranRenderPx
    ) {
        val isi = qrAktif?.kode_qr.orEmpty()
        if (isi.isBlank()) {
            value = StatusBitmapQr.Memuat
            return@produceState
        }
        value = StatusBitmapQr.Memuat
        val bitmap = buatBitmapQr(isi, ukuranRenderPx)
        value = if (bitmap != null) {
            StatusBitmapQr.Siap(bitmap)
        } else {
            StatusBitmapQr.Gagal
        }
    }

    LaunchedEffect(statusTampilan, statusBitmap) {
        if (statusTampilan != StatusTampilanQrHarian.SIAP || statusBitmap !is StatusBitmapQr.Siap) {
            tampilPenuh = false
            tampilKonfirmasiUnduh = false
        }
    }

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_qr_harian),
                    onKembali = onKembali
                )
            },
            snackbarHost = {
                PesanHost(hostState = snackbarHostState)
            }
        ) { innerPadding ->
            WadahTarikSegar(
                isRefreshing = uiState.sedangMemuat && uiState.qrHarian != null,
                onRefresh = viewModel::muatQrHarian,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val kurangiAnimasi = LocalReducedMotion.current
                    AnimatedContent(
                        targetState = statusTampilan,
                        transitionSpec = { transisiStatusKonten(kurangiAnimasi) },
                        label = "qr_harian_state"
                    ) { status ->
                        when (status) {
                            StatusTampilanQrHarian.MEMUAT -> {
                                Column(
                                    modifier = Modifier
                                        .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = dimensionResource(R.dimen.padding_screen),
                                            vertical = paddingMedium
                                        ),
                                    verticalArrangement = Arrangement.spacedBy(paddingMedium)
                                ) {
                                    KotakSkeleton(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(dimensionResource(R.dimen.height_skeleton_qr)),
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
                                    )
                                    KotakSkeleton(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(dimensionResource(R.dimen.height_skeleton_tile)),
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
                                    )
                                }
                            }

                            StatusTampilanQrHarian.TIDAK_TERSEDIA -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    StatusKosong(
                                        ikon = Icons.Outlined.QrCode2,
                                        judul = stringResource(R.string.pesan_qr_tidak_tersedia_judul),
                                        keterangan = stringResource(R.string.pesan_qr_tidak_tersedia_keterangan),
                                        teksTombol = stringResource(R.string.aksi_muat_ulang),
                                        onTombolClick = viewModel::muatQrHarian
                                    )
                                }
                            }

                            StatusTampilanQrHarian.GAGAL -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    StatusKosong(
                                        ikon = Icons.Outlined.ErrorOutline,
                                        judul = stringResource(R.string.pesan_gagal_memuat_judul),
                                        keterangan = uiState.pesanGagalMuat.orEmpty(),
                                        teksTombol = stringResource(R.string.aksi_coba_lagi),
                                        onTombolClick = viewModel::muatQrHarian
                                    )
                                }
                            }

                            StatusTampilanQrHarian.SIAP -> {
                                val qr = uiState.qrHarian
                                val qrSiap = statusBitmap is StatusBitmapQr.Siap
                                val labelPerbesar = stringResource(R.string.cd_perbesar_qr)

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
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card)),
                                        color = WarnaMakanYuk.qrPureWhite,
                                        border = BorderStroke(
                                            dimensionResource(R.dimen.border_width),
                                            MaterialTheme.colorScheme.outlineVariant
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(paddingMedium),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(paddingMedium)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .padding(end = paddingSmall),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(
                                                        paddingSmall
                                                    )
                                                ) {
                                                    ChipStatus(
                                                        teks = qr?.hari.orEmpty(),
                                                        varian = VarianStatusChip.INFO
                                                    )
                                                    Text(
                                                        text = formatTanggalIndonesia(qr?.tanggal.orEmpty()),
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            fontFeatureSettings = "tnum"
                                                        ),
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(
                                                        dimensionResource(R.dimen.padding_extra_small)
                                                    )
                                                ) {
                                                    IconButton(
                                                        onClick = { tampilKonfirmasiUnduh = true },
                                                        enabled = qrSiap && !sedangMenyimpanQr,
                                                        modifier = Modifier.sizeIn(
                                                            minWidth = touchMin,
                                                            minHeight = touchMin
                                                        )
                                                    ) {
                                                        Surface(
                                                            modifier = Modifier.size(
                                                                dimensionResource(R.dimen.size_avatar_list)
                                                            ),
                                                            shape = RoundedCornerShape(
                                                                dimensionResource(R.dimen.radius_small)
                                                            ),
                                                            color = MaterialTheme.colorScheme.primaryContainer
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.Download,
                                                                    contentDescription = stringResource(
                                                                        R.string.cd_unduh_qr
                                                                    ),
                                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                    modifier = Modifier.size(
                                                                        dimensionResource(
                                                                            R.dimen.size_icon_small
                                                                        )
                                                                    )
                                                                )
                                                            }
                                                        }
                                                    }
                                                    IconButton(
                                                        onClick = { tampilPenuh = true },
                                                        enabled = qrSiap,
                                                        modifier = Modifier.sizeIn(
                                                            minWidth = touchMin,
                                                            minHeight = touchMin
                                                        )
                                                    ) {
                                                        Surface(
                                                            modifier = Modifier.size(
                                                                dimensionResource(R.dimen.size_avatar_list)
                                                            ),
                                                            shape = RoundedCornerShape(
                                                                dimensionResource(R.dimen.radius_small)
                                                            ),
                                                            color = MaterialTheme.colorScheme.primaryContainer
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.OpenInFull,
                                                                    contentDescription = labelPerbesar,
                                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                                    modifier = Modifier.size(
                                                                        dimensionResource(
                                                                            R.dimen.size_icon_small
                                                                        )
                                                                    )
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .size(ukuranQrDp)
                                                    .clickable(
                                                        enabled = qrSiap,
                                                        onClickLabel = labelPerbesar,
                                                        role = Role.Button
                                                    ) {
                                                        tampilPenuh = true
                                                    }
                                                    .padding(dimensionResource(R.dimen.padding_extra_small)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                when (val hasil = statusBitmap) {
                                                    StatusBitmapQr.Memuat -> {
                                                        KotakSkeleton(
                                                            modifier = Modifier.fillMaxSize(),
                                                            shape = RoundedCornerShape(
                                                                dimensionResource(R.dimen.radius_small)
                                                            )
                                                        )
                                                    }

                                                    is StatusBitmapQr.Siap -> {
                                                        Image(
                                                            bitmap = hasil.bitmap,
                                                            contentDescription = stringResource(
                                                                R.string.cd_gambar_qr_harian
                                                            ),
                                                            filterQuality = FilterQuality.None,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                    }

                                                    StatusBitmapQr.Gagal -> {
                                                        Text(
                                                            text = stringResource(
                                                                R.string.pesan_qr_gagal_render
                                                            ),
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = WarnaMakanYuk.errorText,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    WadahDaftarGrup {
                                        BarisMetaQr(
                                            label = stringResource(R.string.label_berlaku_hingga),
                                            nilai = stringResource(
                                                R.string.format_waktu_wib,
                                                qr?.berlaku_hingga.orEmpty()
                                            )
                                        )
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = paddingMedium),
                                            thickness = dimensionResource(R.dimen.border_width),
                                            color = WarnaMakanYuk.divider
                                        )
                                        BarisMetaQr(
                                            label = stringResource(R.string.label_jumlah_makan_siang),
                                            nilai = stringResource(
                                                R.string.format_jumlah_porsi,
                                                qr?.jumlah_makan_siang ?: 0
                                            )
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

    if (tampilKonfirmasiUnduh && qrAktif != null) {
        DialogKonfirmasi(
            pesan = stringResource(R.string.dialog_unduh_qr_pesan),
            teksKonfirmasi = stringResource(R.string.aksi_unduh),
            onKonfirmasi = {
                val tanggalBersih = qrAktif.tanggal.trim().replace(Regex("[^A-Za-z0-9_-]"), "")
                val namaBerkas = if (tanggalBersih.isNotBlank()) {
                    "qr_harian_$tanggalBersih.png"
                } else {
                    "qr_harian.png"
                }
                qrTertundaSimpan = qrAktif
                tampilKonfirmasiUnduh = false
                launcherSimpanQr.launch(namaBerkas)
            },
            onBatal = { tampilKonfirmasiUnduh = false }
        )
    }

    val hasilSiap = statusBitmap as? StatusBitmapQr.Siap
    if (tampilPenuh && hasilSiap != null) {
        Dialog(
            onDismissRequest = { tampilPenuh = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = WarnaMakanYuk.qrPureWhite
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    IconButton(
                        onClick = { tampilPenuh = false },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(paddingMedium)
                            .sizeIn(minWidth = touchMin, minHeight = touchMin)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloseFullscreen,
                            contentDescription = stringResource(R.string.cd_tutup_perbesar_qr),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Image(
                        bitmap = hasilSiap.bitmap,
                        contentDescription = stringResource(R.string.cd_gambar_qr_harian),
                        filterQuality = FilterQuality.None,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(dimensionResource(R.dimen.padding_large))
                            .widthIn(max = ukuranQrPenuhDp)
                            .aspectRatio(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BarisMetaQr(
    label: String,
    nilai: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = dimensionResource(R.dimen.padding_row_vertical)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .weight(1f)
                .padding(end = dimensionResource(R.dimen.padding_small))
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End
        )
    }
}

private tailrec fun Context.cariActivityQr(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.cariActivityQr()
    else -> null
}
