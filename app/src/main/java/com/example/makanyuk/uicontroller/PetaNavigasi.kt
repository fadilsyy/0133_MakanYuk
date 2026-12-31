package com.example.makanyuk.uicontroller

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.makanyuk.uicontroller.route.DestinasiBerandaAdmin
import com.example.makanyuk.uicontroller.route.DestinasiBerandaAsisten
import com.example.makanyuk.uicontroller.route.DestinasiBerandaInstruktur
import com.example.makanyuk.uicontroller.route.DestinasiBerandaSuperAdmin
import com.example.makanyuk.uicontroller.route.DestinasiBroadcast
import com.example.makanyuk.uicontroller.route.DestinasiDetailAdmin
import com.example.makanyuk.uicontroller.route.DestinasiDetailJadwal
import com.example.makanyuk.uicontroller.route.DestinasiFormTambahAdmin
import com.example.makanyuk.uicontroller.route.DestinasiFormTambahAsisten
import com.example.makanyuk.uicontroller.route.DestinasiFormTambahInstruktur
import com.example.makanyuk.uicontroller.route.DestinasiFormTambahJadwal
import com.example.makanyuk.uicontroller.route.DestinasiFormTambahMatakuliah
import com.example.makanyuk.uicontroller.route.DestinasiFormTambahPeriode
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahAdmin
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahAsisten
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahInstruktur
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahJadwal
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahMatakuliah
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahPeriode
import com.example.makanyuk.uicontroller.route.DestinasiImporCsv
import com.example.makanyuk.uicontroller.route.DestinasiImporCsvJadwal
import com.example.makanyuk.uicontroller.route.DestinasiInformasi
import com.example.makanyuk.uicontroller.route.DestinasiKelolaAdmin
import com.example.makanyuk.uicontroller.route.DestinasiKelolaAsisten
import com.example.makanyuk.uicontroller.route.DestinasiKelolaInstruktur
import com.example.makanyuk.uicontroller.route.DestinasiKelolaJadwal
import com.example.makanyuk.uicontroller.route.DestinasiKelolaMatakuliah
import com.example.makanyuk.uicontroller.route.DestinasiKelolaPeriode
import com.example.makanyuk.uicontroller.route.DestinasiLogBroadcast
import com.example.makanyuk.uicontroller.route.DestinasiLogin
import com.example.makanyuk.uicontroller.route.DestinasiPengambilanHariIni
import com.example.makanyuk.uicontroller.route.DestinasiQrHarian
import com.example.makanyuk.uicontroller.route.DestinasiScanQr
import com.example.makanyuk.ui.theme.LocalReducedMotion
import com.example.makanyuk.view.AturIkonStatusBar
import com.example.makanyuk.view.BerandaAdminScreen
import com.example.makanyuk.view.DURASI_KELUAR_MS
import com.example.makanyuk.view.DURASI_MASUK_MS
import com.example.makanyuk.view.BerandaPenggunaScreen
import com.example.makanyuk.view.BroadcastScreen
import com.example.makanyuk.view.DetailAdminScreen
import com.example.makanyuk.view.DetailJadwalScreen
import com.example.makanyuk.view.FormAdminScreen
import com.example.makanyuk.view.FormAsistenScreen
import com.example.makanyuk.view.FormInstrukturScreen
import com.example.makanyuk.view.FormJadwalScreen
import com.example.makanyuk.view.FormMatakuliahScreen
import com.example.makanyuk.view.FormPeriodeScreen
import com.example.makanyuk.view.ImporCsvJadwalScreen
import com.example.makanyuk.view.ImporCsvScreen
import com.example.makanyuk.view.IndikatorMuat
import com.example.makanyuk.view.InformasiScreen
import com.example.makanyuk.view.KelolaAdminScreen
import com.example.makanyuk.view.KelolaAsistenScreen
import com.example.makanyuk.view.KelolaInstrukturScreen
import com.example.makanyuk.view.KelolaJadwalScreen
import com.example.makanyuk.view.KelolaMatakuliahScreen
import com.example.makanyuk.view.KelolaPeriodeScreen
import com.example.makanyuk.view.LatarKaca
import com.example.makanyuk.view.LogBroadcastScreen
import com.example.makanyuk.view.LoginScreen
import com.example.makanyuk.view.PengambilanHariIniScreen
import com.example.makanyuk.view.QrHarianScreen
import com.example.makanyuk.view.ScanQrScreen
import com.example.makanyuk.viewmodel.PenyediaViewModel
import com.example.makanyuk.viewmodel.SesiViewModel
import com.example.makanyuk.viewmodel.StatusSesi

private const val KUNCI_PESAN_SUKSES = "pesan_sukses"

private fun routeBerandaDariPeran(peran: String): String = when (peran) {
    "Super Admin" -> DestinasiBerandaSuperAdmin.route
    "Admin" -> DestinasiBerandaAdmin.route
    "Asisten" -> DestinasiBerandaAsisten.route
    "Instruktur" -> DestinasiBerandaInstruktur.route
    else -> DestinasiLogin.route
}

@Composable
fun PetaNavigasi(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    sesiViewModel: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusSesi by sesiViewModel.statusSesi.collectAsState()
    val sesiBerakhir by sesiViewModel.sesiBerakhir.collectAsState()
    val reducedMotion by sesiViewModel.reducedMotion.collectAsState()
    val kurangiAnimasi = LocalReducedMotion.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                sesiViewModel.periksaKedaluwarsaSesi()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (statusSesi is StatusSesi.Memuat) {
        LatarKaca(modifier = modifier) {
            IndikatorMuat()
        }
        return
    }

    val startDestination = remember {
        when (val awal = statusSesi) {
            is StatusSesi.SudahMasuk -> routeBerandaDariPeran(awal.sesi.peran)
            else -> DestinasiLogin.route
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val routeSekarang = backStackEntry?.destination?.route
    val routeHero = remember {
        setOf(
            DestinasiLogin.route,
            DestinasiBerandaSuperAdmin.route,
            DestinasiBerandaAdmin.route,
            DestinasiBerandaAsisten.route,
            DestinasiBerandaInstruktur.route
        )
    }
    if (routeSekarang != null && routeSekarang !in routeHero) {
        AturIkonStatusBar(ikonTerang = false)
    }

    LaunchedEffect(statusSesi, routeSekarang) {
        if (
            statusSesi is StatusSesi.BelumMasuk &&
            routeSekarang != null &&
            routeSekarang != DestinasiLogin.route
        ) {
            navController.navigate(DestinasiLogin.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val sesiAktif = (statusSesi as? StatusSesi.SudahMasuk)?.sesi
    val routeBerandaAktif = sesiAktif?.let { routeBerandaDariPeran(it.peran) }
        ?: DestinasiBerandaSuperAdmin.route
    val namaPengguna = sesiAktif?.nama.orEmpty()
    val unamePengguna = sesiAktif?.uname.orEmpty()

    val logout: () -> Unit = {
        sesiViewModel.logout()
    }

    val kembali: () -> Unit = {
        navController.popBackStack()
    }

    val kembaliDenganPesan: (String) -> Unit = { pesan ->
        navController.previousBackStackEntry?.savedStateHandle?.set(KUNCI_PESAN_SUKSES, pesan)
        navController.popBackStack()
    }

    val pilihTabPengguna: (Int) -> Unit = { tab ->
        val beranda = sesiAktif?.let { routeBerandaDariPeran(it.peran) }
        if (beranda != null) {
            val tujuan = when (tab) {
                0 -> beranda
                1 -> DestinasiScanQr.route
                else -> DestinasiInformasi.route
            }
            navController.navigate(tujuan) {
                popUpTo(beranda) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            if (kurangiAnimasi) {
                fadeIn(tween(DURASI_KELUAR_MS))
            } else {
                fadeIn(tween(DURASI_MASUK_MS, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(tween(DURASI_MASUK_MS, easing = FastOutSlowInEasing)) { it / 16 }
            }
        },
        exitTransition = {
            fadeOut(tween(DURASI_KELUAR_MS, easing = FastOutSlowInEasing))
        },
        popEnterTransition = {
            if (kurangiAnimasi) {
                fadeIn(tween(DURASI_KELUAR_MS))
            } else {
                fadeIn(tween(DURASI_MASUK_MS, easing = FastOutSlowInEasing)) +
                    slideInHorizontally(tween(DURASI_MASUK_MS, easing = FastOutSlowInEasing)) { -it / 16 }
            }
        },
        popExitTransition = {
            if (kurangiAnimasi) {
                fadeOut(tween(DURASI_KELUAR_MS))
            } else {
                fadeOut(tween(DURASI_KELUAR_MS, easing = FastOutSlowInEasing)) +
                    slideOutHorizontally(tween(DURASI_KELUAR_MS, easing = FastOutSlowInEasing)) { it / 16 }
            }
        }
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLogin = { peran ->
                    val routeBeranda = routeBerandaDariPeran(peran)
                    navController.navigate(routeBeranda) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                sesiBerakhir = sesiBerakhir,
                onSesiBerakhirDikonsumsi = sesiViewModel::konsumsiSesiBerakhir
            )
        }

        composable(DestinasiBerandaSuperAdmin.route) {
            BerandaAdminScreen(
                judul = stringResource(DestinasiBerandaSuperAdmin.titleRes),
                namaAdmin = namaPengguna,
                isSuperAdmin = true,
                onLogout = logout,
                onKelolaAdmin = { navController.navigate(DestinasiKelolaAdmin.route) },
                onKelolaAsisten = { navController.navigate(DestinasiKelolaAsisten.route) },
                onKelolaInstruktur = { navController.navigate(DestinasiKelolaInstruktur.route) },
                onKelolaJadwal = { navController.navigate(DestinasiKelolaJadwal.route) },
                onPengambilanHariIni = { navController.navigate(DestinasiPengambilanHariIni.route) },
                onKelolaMatakuliah = { navController.navigate(DestinasiKelolaMatakuliah.route) },
                onKelolaPeriode = { navController.navigate(DestinasiKelolaPeriode.route) },
                onQrHarian = { navController.navigate(DestinasiQrHarian.route) },
                onBroadcast = { navController.navigate(DestinasiBroadcast.route) },
                onLogBroadcast = { navController.navigate(DestinasiLogBroadcast.route) },
                unameAdmin = unamePengguna,
                reducedMotion = reducedMotion,
                onUbahReducedMotion = sesiViewModel::ubahReducedMotion
            )
        }

        composable(DestinasiBerandaAdmin.route) {
            BerandaAdminScreen(
                judul = stringResource(DestinasiBerandaAdmin.titleRes),
                namaAdmin = namaPengguna,
                isSuperAdmin = false,
                onLogout = logout,
                onKelolaAdmin = {},
                onKelolaAsisten = { navController.navigate(DestinasiKelolaAsisten.route) },
                onKelolaInstruktur = { navController.navigate(DestinasiKelolaInstruktur.route) },
                onKelolaJadwal = { navController.navigate(DestinasiKelolaJadwal.route) },
                onPengambilanHariIni = { navController.navigate(DestinasiPengambilanHariIni.route) },
                onKelolaMatakuliah = { navController.navigate(DestinasiKelolaMatakuliah.route) },
                onKelolaPeriode = { navController.navigate(DestinasiKelolaPeriode.route) },
                onQrHarian = { navController.navigate(DestinasiQrHarian.route) },
                onBroadcast = { navController.navigate(DestinasiBroadcast.route) },
                onLogBroadcast = { navController.navigate(DestinasiLogBroadcast.route) },
                unameAdmin = unamePengguna,
                reducedMotion = reducedMotion,
                onUbahReducedMotion = sesiViewModel::ubahReducedMotion
            )
        }

        composable(DestinasiBerandaAsisten.route) {
            BerandaPenggunaScreen(
                nama = namaPengguna,
                isInstruktur = false,
                onPilihTab = pilihTabPengguna
            )
        }

        composable(DestinasiBerandaInstruktur.route) {
            BerandaPenggunaScreen(
                nama = namaPengguna,
                isInstruktur = true,
                onPilihTab = pilihTabPengguna
            )
        }

        composable(DestinasiScanQr.route) {
            ScanQrScreen(
                onPilihTab = pilihTabPengguna,
                onKeBeranda = { pilihTabPengguna(0) }
            )
        }

        composable(DestinasiInformasi.route) {
            val isInstruktur = routeBerandaAktif == DestinasiBerandaInstruktur.route
            InformasiScreen(
                nama = namaPengguna,
                isInstruktur = isInstruktur,
                onLogout = logout,
                onPilihTab = pilihTabPengguna,
                reducedMotion = reducedMotion,
                onUbahReducedMotion = sesiViewModel::ubahReducedMotion
            )
        }

        composable(DestinasiKelolaAdmin.route) { entry ->
            if (sesiAktif?.peran != "Super Admin") {
                LaunchedEffect(Unit) { kembali() }
                return@composable
            }
            val pesanSukses by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_SUKSES, null)
                .collectAsState()
            KelolaAdminScreen(
                onKembali = kembali,
                onTambah = { navController.navigate(DestinasiFormTambahAdmin.route) },
                onDetail = { uname ->
                    navController.navigate(DestinasiDetailAdmin.buatRoute(uname))
                },
                onUbah = { uname -> navController.navigate(DestinasiFormUbahAdmin.buatRoute(uname)) },
                pesanSukses = pesanSukses,
                onPesanSuksesDikonsumsi = {
                    entry.savedStateHandle.remove<String>(KUNCI_PESAN_SUKSES)
                }
            )
        }

        composable(
            route = DestinasiDetailAdmin.routeDenganArgumen,
            arguments = listOf(
                navArgument(DestinasiDetailAdmin.ARG_UNAME) { type = NavType.StringType }
            )
        ) { entry ->
            if (sesiAktif?.peran != "Super Admin") {
                LaunchedEffect(Unit) { kembali() }
                return@composable
            }
            val pesanSukses by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_SUKSES, null)
                .collectAsState()
            DetailAdminScreen(
                onKembali = kembali,
                onUbah = { uname -> navController.navigate(DestinasiFormUbahAdmin.buatRoute(uname)) },
                onBerhasilHapus = kembaliDenganPesan,
                pesanSukses = pesanSukses,
                onPesanSuksesDikonsumsi = {
                    entry.savedStateHandle.remove<String>(KUNCI_PESAN_SUKSES)
                }
            )
        }

        composable(DestinasiKelolaAsisten.route) { entry ->
            val pesanSukses by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_SUKSES, null)
                .collectAsState()
            KelolaAsistenScreen(
                onKembali = kembali,
                onImporCsv = { navController.navigate(DestinasiImporCsv.route) },
                onTambah = { navController.navigate(DestinasiFormTambahAsisten.route) },
                onUbah = { uname -> navController.navigate(DestinasiFormUbahAsisten.buatRoute(uname)) },
                pesanSukses = pesanSukses,
                onPesanSuksesDikonsumsi = {
                    entry.savedStateHandle.remove<String>(KUNCI_PESAN_SUKSES)
                }
            )
        }

        composable(DestinasiKelolaInstruktur.route) { entry ->
            val pesanSukses by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_SUKSES, null)
                .collectAsState()
            KelolaInstrukturScreen(
                onKembali = kembali,
                onImporCsv = { navController.navigate(DestinasiImporCsv.route) },
                onTambah = { navController.navigate(DestinasiFormTambahInstruktur.route) },
                onUbah = { uname ->
                    navController.navigate(DestinasiFormUbahInstruktur.buatRoute(uname))
                },
                pesanSukses = pesanSukses,
                onPesanSuksesDikonsumsi = {
                    entry.savedStateHandle.remove<String>(KUNCI_PESAN_SUKSES)
                }
            )
        }

        composable(DestinasiImporCsv.route) {
            ImporCsvScreen(onKembali = kembali)
        }

        composable(
            route = DestinasiImporCsvJadwal.routeDenganArgumen,
            arguments = listOf(
                navArgument(DestinasiImporCsvJadwal.ARG_PERIODE_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            ImporCsvJadwalScreen(onKembali = kembali)
        }

        composable(DestinasiPengambilanHariIni.route) {
            PengambilanHariIniScreen(onKembali = kembali)
        }

        composable(DestinasiKelolaJadwal.route) { entry ->
            val pesanSukses by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_SUKSES, null)
                .collectAsState()
            KelolaJadwalScreen(
                onKembali = kembali,
                onImporCsv = { periodeId ->
                    navController.navigate(DestinasiImporCsvJadwal.buatRoute(periodeId))
                },
                onTambah = { navController.navigate(DestinasiFormTambahJadwal.route) },
                onDetail = { uname, periodeId ->
                    navController.navigate(DestinasiDetailJadwal.buatRoute(uname, periodeId))
                },
                onUbah = { uname, periodeId ->
                    navController.navigate(DestinasiFormUbahJadwal.buatRoute(uname, periodeId))
                },
                pesanSukses = pesanSukses,
                onPesanSuksesDikonsumsi = {
                    entry.savedStateHandle.remove<String>(KUNCI_PESAN_SUKSES)
                }
            )
        }

        composable(
            route = DestinasiDetailJadwal.routeDenganArgumen,
            arguments = listOf(
                navArgument(DestinasiDetailJadwal.ARG_UNAME) { type = NavType.StringType },
                navArgument(DestinasiDetailJadwal.ARG_PERIODE_ID) { type = NavType.StringType }
            )
        ) { entry ->
            val pesanSukses by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_SUKSES, null)
                .collectAsState()
            DetailJadwalScreen(
                onKembali = kembali,
                onUbah = { uname, periodeId ->
                    navController.navigate(DestinasiFormUbahJadwal.buatRoute(uname, periodeId))
                },
                onBerhasilHapus = kembaliDenganPesan,
                pesanSukses = pesanSukses,
                onPesanSuksesDikonsumsi = {
                    entry.savedStateHandle.remove<String>(KUNCI_PESAN_SUKSES)
                }
            )
        }

        composable(DestinasiBroadcast.route) {
            BroadcastScreen(onKembali = kembali)
        }

        composable(DestinasiQrHarian.route) {
            QrHarianScreen(onKembali = kembali)
        }

        composable(DestinasiKelolaMatakuliah.route) { entry ->
            val pesanSukses by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_SUKSES, null)
                .collectAsState()
            KelolaMatakuliahScreen(
                onKembali = kembali,
                onTambah = { navController.navigate(DestinasiFormTambahMatakuliah.route) },
                onUbah = { kodeMk ->
                    navController.navigate(DestinasiFormUbahMatakuliah.buatRoute(kodeMk))
                },
                pesanSukses = pesanSukses,
                onPesanSuksesDikonsumsi = {
                    entry.savedStateHandle.remove<String>(KUNCI_PESAN_SUKSES)
                }
            )
        }

        composable(DestinasiFormTambahMatakuliah.route) {
            FormMatakuliahScreen(
                judul = stringResource(DestinasiFormTambahMatakuliah.titleRes),
                isUbah = false,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(
            route = DestinasiFormUbahMatakuliah.routeDenganArgumen,
            arguments = listOf(
                navArgument(DestinasiFormUbahMatakuliah.ARG_KODE_MK) { type = NavType.StringType }
            )
        ) {
            FormMatakuliahScreen(
                judul = stringResource(DestinasiFormUbahMatakuliah.titleRes),
                isUbah = true,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(DestinasiKelolaPeriode.route) { entry ->
            val pesanSukses by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_SUKSES, null)
                .collectAsState()
            KelolaPeriodeScreen(
                onKembali = kembali,
                onTambah = { navController.navigate(DestinasiFormTambahPeriode.route) },
                onUbah = { periodeId ->
                    navController.navigate(DestinasiFormUbahPeriode.buatRoute(periodeId))
                },
                pesanSukses = pesanSukses,
                onPesanSuksesDikonsumsi = {
                    entry.savedStateHandle.remove<String>(KUNCI_PESAN_SUKSES)
                }
            )
        }

        composable(DestinasiFormTambahPeriode.route) {
            FormPeriodeScreen(
                judul = stringResource(DestinasiFormTambahPeriode.titleRes),
                isUbah = false,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(
            route = DestinasiFormUbahPeriode.routeDenganArgumen,
            arguments = listOf(
                navArgument(DestinasiFormUbahPeriode.ARG_PERIODE_ID) { type = NavType.StringType }
            )
        ) {
            FormPeriodeScreen(
                judul = stringResource(DestinasiFormUbahPeriode.titleRes),
                isUbah = true,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(DestinasiLogBroadcast.route) {
            LogBroadcastScreen(onKembali = kembali)
        }

        composable(DestinasiFormTambahAdmin.route) {
            if (sesiAktif?.peran != "Super Admin") {
                LaunchedEffect(Unit) { kembali() }
                return@composable
            }
            FormAdminScreen(
                judul = stringResource(DestinasiFormTambahAdmin.titleRes),
                isUbah = false,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(
            route = DestinasiFormUbahAdmin.routeDenganArgumen,
            arguments = listOf(
                navArgument(DestinasiFormUbahAdmin.ARG_UNAME) { type = NavType.StringType }
            )
        ) {
            if (sesiAktif?.peran != "Super Admin") {
                LaunchedEffect(Unit) { kembali() }
                return@composable
            }
            FormAdminScreen(
                judul = stringResource(DestinasiFormUbahAdmin.titleRes),
                isUbah = true,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(DestinasiFormTambahAsisten.route) {
            FormAsistenScreen(
                judul = stringResource(DestinasiFormTambahAsisten.titleRes),
                isUbah = false,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(
            route = DestinasiFormUbahAsisten.routeDenganArgumen,
            arguments = listOf(
                navArgument(DestinasiFormUbahAsisten.ARG_UNAME) { type = NavType.StringType }
            )
        ) {
            FormAsistenScreen(
                judul = stringResource(DestinasiFormUbahAsisten.titleRes),
                isUbah = true,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(DestinasiFormTambahInstruktur.route) {
            FormInstrukturScreen(
                judul = stringResource(DestinasiFormTambahInstruktur.titleRes),
                isUbah = false,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(
            route = DestinasiFormUbahInstruktur.routeDenganArgumen,
            arguments = listOf(
                navArgument(DestinasiFormUbahInstruktur.ARG_UNAME) { type = NavType.StringType }
            )
        ) {
            FormInstrukturScreen(
                judul = stringResource(DestinasiFormUbahInstruktur.titleRes),
                isUbah = true,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(DestinasiFormTambahJadwal.route) {
            FormJadwalScreen(
                judul = stringResource(DestinasiFormTambahJadwal.titleRes),
                isUbah = false,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(
            route = DestinasiFormUbahJadwal.routeDenganArgumen,
            arguments = listOf(
                navArgument(DestinasiFormUbahJadwal.ARG_UNAME) { type = NavType.StringType },
                navArgument(DestinasiFormUbahJadwal.ARG_PERIODE_ID) { type = NavType.StringType }
            )
        ) {
            FormJadwalScreen(
                judul = stringResource(DestinasiFormUbahJadwal.titleRes),
                isUbah = true,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }
    }
}
