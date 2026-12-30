package com.example.makanyuk.view

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.makanyuk.R
import com.example.makanyuk.ui.theme.LocalReducedMotion
import com.example.makanyuk.ui.theme.WarnaMakanYuk
import com.example.makanyuk.viewmodel.PenyediaViewModel
import com.example.makanyuk.viewmodel.ScanQrViewModel
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanQrScreen(
    onLogout: () -> Unit,
    onPilihTab: (Int) -> Unit,
    onKeBeranda: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ScanQrViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scrollState = rememberScrollState()
    val touchMin = dimensionResource(R.dimen.size_touch_min)
    val paddingMedium = dimensionResource(R.dimen.padding_medium)

    var tampilDialogLogout by rememberSaveable { mutableStateOf(false) }
    var pernahMintaIzin by rememberSaveable { mutableStateOf(false) }
    var izinKamera by remember {
        mutableStateOf(cekIzinKamera(context))
    }
    var gagalKamera by remember { mutableStateOf(false) }
    var percobaanKamera by remember { mutableIntStateOf(0) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var kameraAktif by remember { mutableStateOf<Camera?>(null) }
    val sedangSibukRef = remember { AtomicBoolean(false) }

    val launcherIzin = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        pernahMintaIzin = true
        izinKamera = diizinkan
    }

    LaunchedEffect(uiState.sedangMemproses, uiState.hasilScan) {
        sedangSibukRef.set(uiState.sedangMemproses || uiState.hasilScan != null)
    }

    LaunchedEffect(Unit) {
        if (!izinKamera && !pernahMintaIzin) {
            pernahMintaIzin = true
            launcherIzin.launch(Manifest.permission.CAMERA)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                izinKamera = cekIzinKamera(context)
            } else if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.ubahStatusSenter(false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(kameraAktif, uiState.senterAktif) {
        runCatching {
            kameraAktif?.cameraControl?.enableTorch(uiState.senterAktif)
        }
    }

    if (izinKamera && !gagalKamera) {
        val viewPreview = previewViewRef
        DisposableEffect(lifecycleOwner, viewPreview, percobaanKamera) {
            if (viewPreview == null) {
                return@DisposableEffect onDispose {}
            }

            val mainExecutor = ContextCompat.getMainExecutor(context)
            val executorAnalisis = Executors.newSingleThreadExecutor()
            val opsiScanner = BarcodeScannerOptions.Builder()
                .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                .build()
            val scanner = BarcodeScanning.getClient(opsiScanner)
            var providerAktif: ProcessCameraProvider? = null
            var sudahDilepas = false

            val providerFuture = ProcessCameraProvider.getInstance(context)
            providerFuture.addListener(
                {
                    if (sudahDilepas) return@addListener
                    try {
                        val provider = providerFuture.get()
                        providerAktif = provider
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(viewPreview.surfaceProvider)
                        }
                        val analisis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { analysisUseCase ->
                                analysisUseCase.setAnalyzer(executorAnalisis) { imageProxy ->
                                    if (sudahDilepas || sedangSibukRef.get()) {
                                        imageProxy.close()
                                        return@setAnalyzer
                                    }
                                    val mediaImage = imageProxy.image
                                    if (mediaImage == null) {
                                        imageProxy.close()
                                        return@setAnalyzer
                                    }
                                    val inputImage = InputImage.fromMediaImage(
                                        mediaImage,
                                        imageProxy.imageInfo.rotationDegrees
                                    )
                                    scanner.process(inputImage)
                                        .addOnSuccessListener { daftarBarcode ->
                                            val kode = daftarBarcode
                                                .firstOrNull { !it.rawValue.isNullOrBlank() }
                                                ?.rawValue
                                            if (
                                                !sudahDilepas &&
                                                !kode.isNullOrBlank() &&
                                                sedangSibukRef.compareAndSet(false, true)
                                            ) {
                                                mainExecutor.execute {
                                                    viewModel.prosesHasilQr(kode)
                                                }
                                            }
                                        }
                                        .addOnCompleteListener {
                                            imageProxy.close()
                                        }
                                }
                            }

                        provider.unbindAll()
                        val camera = provider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_BACK_CAMERA,
                            preview,
                            analisis
                        )
                        kameraAktif = camera
                        viewModel.aturKetersediaanSenter(camera.cameraInfo.hasFlashUnit())
                        gagalKamera = false
                    } catch (_: Exception) {
                        gagalKamera = true
                        viewModel.aturKetersediaanSenter(false)
                    }
                },
                mainExecutor
            )

            onDispose {
                sudahDilepas = true
                runCatching {
                    kameraAktif?.cameraControl?.enableTorch(false)
                }
                kameraAktif = null
                viewModel.ubahStatusSenter(false)
                runCatching {
                    providerAktif?.unbindAll()
                }
                scanner.close()
                executorAnalisis.shutdown()
            }
        }
    }

    val ditolakPermanen = !izinKamera && pernahMintaIzin && run {
        val activity = context.cariActivity()
        activity != null && !ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.CAMERA
        )
    }

    LatarKaca(modifier = modifier) {
        Scaffold(
            containerColor = WarnaMakanYuk.transparent,
            topBar = {
                AppBarKelola(
                    judul = stringResource(R.string.judul_scan_qr),
                    isScrolled = scrollState.canScrollBackward,
                    actions = {
                        IconButton(
                            onClick = { tampilDialogLogout = true },
                            modifier = Modifier.sizeIn(minWidth = touchMin, minHeight = touchMin)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                contentDescription = stringResource(R.string.cd_logout)
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigasiBawah(
                    tabAktif = 1,
                    onPilihTab = onPilihTab
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = if (izinKamera && !gagalKamera) {
                    Alignment.TopCenter
                } else {
                    Alignment.Center
                }
            ) {
                when {
                    !izinKamera -> {
                        StatusKosong(
                            ikon = Icons.Outlined.CameraAlt,
                            judul = stringResource(R.string.pesan_izin_kamera_judul),
                            keterangan = stringResource(
                                if (ditolakPermanen) {
                                    R.string.pesan_izin_kamera_ditolak_permanen
                                } else {
                                    R.string.pesan_izin_kamera_keterangan
                                }
                            ),
                            teksTombol = stringResource(
                                if (ditolakPermanen) {
                                    R.string.aksi_buka_pengaturan
                                } else {
                                    R.string.aksi_izinkan_kamera
                                }
                            ),
                            onTombolClick = {
                                if (ditolakPermanen) {
                                    bukaPengaturanAplikasi(context)
                                } else {
                                    pernahMintaIzin = true
                                    launcherIzin.launch(Manifest.permission.CAMERA)
                                }
                            }
                        )
                    }

                    gagalKamera -> {
                        StatusKosong(
                            ikon = Icons.Outlined.ErrorOutline,
                            judul = stringResource(R.string.pesan_kamera_gagal_judul),
                            keterangan = stringResource(R.string.pesan_kamera_gagal_keterangan),
                            teksTombol = stringResource(R.string.aksi_coba_lagi),
                            onTombolClick = {
                                gagalKamera = false
                                percobaanKamera++
                            }
                        )
                    }

                    else -> {
                        val shapeKartu = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
                        Column(
                            modifier = Modifier
                                .widthIn(max = dimensionResource(R.dimen.width_content_max))
                                .fillMaxWidth()
                                .verticalScroll(scrollState)
                                .padding(
                                    horizontal = dimensionResource(R.dimen.padding_screen),
                                    vertical = paddingMedium
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(paddingMedium)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.height_scanner_box)),
                                shape = shapeKartu,
                                color = MaterialTheme.colorScheme.inverseSurface,
                                border = BorderStroke(
                                    dimensionResource(R.dimen.border_width),
                                    MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AndroidView(
                                        factory = { ctx ->
                                            PreviewView(ctx).apply {
                                                scaleType = PreviewView.ScaleType.FILL_CENTER
                                                previewViewRef = this
                                            }
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    val ukuranFrame = dimensionResource(R.dimen.size_scan_frame)
                                    val kurangiAnimasi = LocalReducedMotion.current
                                    val scanOffsetMaxPx = with(LocalDensity.current) {
                                        (ukuranFrame - dimensionResource(R.dimen.padding_large)).toPx()
                                    }
                                    val scanProgress by if (kurangiAnimasi) {
                                        remember { mutableStateOf(0.5f) }
                                    } else {
                                        rememberInfiniteTransition(label = "scan_line")
                                            .animateFloat(
                                                initialValue = 0f,
                                                targetValue = 1f,
                                                animationSpec = infiniteRepeatable(
                                                    animation = tween(2200, easing = LinearEasing),
                                                    repeatMode = RepeatMode.Reverse
                                                ),
                                                label = "scan_line_y"
                                            )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(ukuranFrame)
                                            .border(
                                                width = dimensionResource(R.dimen.border_width_scan),
                                                color = WarnaMakanYuk.pandanBrand,
                                                shape = shapeKartu
                                            ),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    horizontal = dimensionResource(R.dimen.padding_medium),
                                                    vertical = dimensionResource(R.dimen.padding_small)
                                                )
                                                .height(dimensionResource(R.dimen.size_scan_line))
                                                .graphicsLayer {
                                                    translationY = scanProgress * scanOffsetMaxPx
                                                }
                                                .background(
                                                    color = WarnaMakanYuk.pandanBrand,
                                                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_pill))
                                                )
                                        )
                                    }
                                    if (uiState.sedangMemproses) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(colorResource(R.color.scrim)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(
                                                    dimensionResource(R.dimen.padding_small)
                                                )
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(
                                                        dimensionResource(R.dimen.size_progress)
                                                    ),
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    strokeWidth = dimensionResource(
                                                        R.dimen.stroke_progress
                                                    )
                                                )
                                                Text(
                                                    text = stringResource(R.string.scan_memproses),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (uiState.adaSenter) {
                                TombolSekunder(
                                    teks = stringResource(
                                        if (uiState.senterAktif) {
                                            R.string.aksi_matikan_senter
                                        } else {
                                            R.string.aksi_nyalakan_senter
                                        }
                                    ),
                                    onClick = { viewModel.ubahStatusSenter(!uiState.senterAktif) },
                                    modifier = Modifier.fillMaxWidth(),
                                    ikon = if (uiState.senterAktif) {
                                        Icons.Outlined.FlashOff
                                    } else {
                                        Icons.Outlined.FlashOn
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.hasilScan?.let { hasil ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val containerIkon = if (hasil.berhasil) {
            WarnaMakanYuk.statusSuccessContainer
        } else {
            MaterialTheme.colorScheme.errorContainer
        }
        val tintIkon = if (hasil.berhasil) {
            WarnaMakanYuk.statusSuccess
        } else {
            WarnaMakanYuk.errorText
        }
        val ikonHasil = if (hasil.berhasil) {
            Icons.Filled.CheckCircle
        } else {
            Icons.Outlined.ErrorOutline
        }

        ModalBottomSheet(
            onDismissRequest = {
                viewModel.resetScan()
                if (hasil.berhasil) onKeBeranda()
            },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            shape = RoundedCornerShape(
                topStart = dimensionResource(R.dimen.radius_extra_large),
                topEnd = dimensionResource(R.dimen.radius_extra_large)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        start = dimensionResource(R.dimen.padding_large),
                        end = dimensionResource(R.dimen.padding_large),
                        bottom = dimensionResource(R.dimen.padding_large)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                Box(
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.size_avatar_profile))
                        .background(
                            color = containerIkon,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.radius_card))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ikonHasil,
                        contentDescription = null,
                        tint = tintIkon,
                        modifier = Modifier.size(dimensionResource(R.dimen.size_icon))
                    )
                }
                Text(
                    text = stringResource(
                        if (hasil.berhasil) {
                            R.string.dialog_scan_berhasil_judul
                        } else {
                            R.string.dialog_scan_gagal_judul
                        }
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = hasil.pesan,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                TombolUtama(
                    teks = stringResource(
                        if (hasil.berhasil) R.string.aksi_ke_beranda else R.string.aksi_scan_ulang
                    ),
                    onClick = {
                        viewModel.resetScan()
                        if (hasil.berhasil) onKeBeranda()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (tampilDialogLogout) {
        DialogKonfirmasi(
            judul = stringResource(R.string.dialog_logout_judul),
            pesan = stringResource(R.string.dialog_logout_pesan),
            teksKonfirmasi = stringResource(R.string.aksi_keluar),
            onKonfirmasi = {
                tampilDialogLogout = false
                onLogout()
            },
            onBatal = { tampilDialogLogout = false }
        )
    }
}

private fun cekIzinKamera(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

private fun bukaPengaturanAplikasi(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

private tailrec fun Context.cariActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.cariActivity()
    else -> null
}
