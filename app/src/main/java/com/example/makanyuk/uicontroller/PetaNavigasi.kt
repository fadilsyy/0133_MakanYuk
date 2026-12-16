package com.example.makanyuk.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.makanyuk.uicontroller.route.DestinasiBerandaAdmin
import com.example.makanyuk.uicontroller.route.DestinasiBerandaAsisten
import com.example.makanyuk.uicontroller.route.DestinasiBerandaInstruktur
import com.example.makanyuk.uicontroller.route.DestinasiBerandaSuperAdmin
import com.example.makanyuk.uicontroller.route.DestinasiBroadcast
import com.example.makanyuk.uicontroller.route.DestinasiFormTambahAdmin
import com.example.makanyuk.uicontroller.route.DestinasiFormTambahAsisten
import com.example.makanyuk.uicontroller.route.DestinasiFormTambahInstruktur
import com.example.makanyuk.uicontroller.route.DestinasiFormTambahJadwal
import com.example.makanyuk.uicontroller.route.DestinasiFormTambahLog
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahAdmin
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahAsisten
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahInstruktur
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahJadwal
import com.example.makanyuk.uicontroller.route.DestinasiFormUbahLog
import com.example.makanyuk.uicontroller.route.DestinasiImporCsv
import com.example.makanyuk.uicontroller.route.DestinasiInformasi
import com.example.makanyuk.uicontroller.route.DestinasiKelolaAdmin
import com.example.makanyuk.uicontroller.route.DestinasiKelolaAsisten
import com.example.makanyuk.uicontroller.route.DestinasiKelolaInstruktur
import com.example.makanyuk.uicontroller.route.DestinasiKelolaJadwal
import com.example.makanyuk.uicontroller.route.DestinasiLogBroadcast
import com.example.makanyuk.uicontroller.route.DestinasiLogin
import com.example.makanyuk.view.BerandaAdminScreen
import com.example.makanyuk.view.BerandaPenggunaScreen
import com.example.makanyuk.view.BroadcastScreen
import com.example.makanyuk.view.FormAdminScreen
import com.example.makanyuk.view.FormAsistenScreen
import com.example.makanyuk.view.FormInstrukturScreen
import com.example.makanyuk.view.FormJadwalScreen
import com.example.makanyuk.view.FormLogScreen
import com.example.makanyuk.view.ImporCsvScreen
import com.example.makanyuk.view.InformasiScreen
import com.example.makanyuk.view.KelolaAdminScreen
import com.example.makanyuk.view.KelolaAsistenScreen
import com.example.makanyuk.view.KelolaInstrukturScreen
import com.example.makanyuk.view.KelolaJadwalScreen
import com.example.makanyuk.view.LogBroadcastScreen
import com.example.makanyuk.view.LoginScreen

private const val KUNCI_PESAN_SUKSES = "pesan_sukses"

@Composable
fun PetaNavigasi(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    var routeBerandaAktif by rememberSaveable {
        mutableStateOf(DestinasiBerandaSuperAdmin.route)
    }

    val keLogin: () -> Unit = {
        navController.navigate(DestinasiLogin.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    val kembali: () -> Unit = {
        navController.popBackStack()
    }

    val kembaliDenganPesan: (String) -> Unit = { pesan ->
        navController.previousBackStackEntry?.savedStateHandle?.set(KUNCI_PESAN_SUKSES, pesan)
        navController.popBackStack()
    }

    val pilihTabPengguna: (Int) -> Unit = { tab ->
        val tujuan = if (tab == 0) routeBerandaAktif else DestinasiInformasi.route
        navController.navigate(tujuan) {
            popUpTo(routeBerandaAktif) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLogin = { routeBeranda ->
                    routeBerandaAktif = routeBeranda
                    navController.navigate(routeBeranda) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(DestinasiBerandaSuperAdmin.route) {
            BerandaAdminScreen(
                judul = stringResource(DestinasiBerandaSuperAdmin.titleRes),
                namaAdmin = "",
                isSuperAdmin = true,
                onLogout = keLogin,
                onKelolaAdmin = { navController.navigate(DestinasiKelolaAdmin.route) },
                onKelolaAsisten = { navController.navigate(DestinasiKelolaAsisten.route) },
                onKelolaInstruktur = { navController.navigate(DestinasiKelolaInstruktur.route) },
                onKelolaJadwal = { navController.navigate(DestinasiKelolaJadwal.route) },
                onBroadcast = { navController.navigate(DestinasiBroadcast.route) },
                onLogBroadcast = { navController.navigate(DestinasiLogBroadcast.route) }
            )
        }

        composable(DestinasiBerandaAdmin.route) {
            BerandaAdminScreen(
                judul = stringResource(DestinasiBerandaAdmin.titleRes),
                namaAdmin = "",
                isSuperAdmin = false,
                onLogout = keLogin,
                onKelolaAdmin = {},
                onKelolaAsisten = { navController.navigate(DestinasiKelolaAsisten.route) },
                onKelolaInstruktur = { navController.navigate(DestinasiKelolaInstruktur.route) },
                onKelolaJadwal = { navController.navigate(DestinasiKelolaJadwal.route) },
                onBroadcast = { navController.navigate(DestinasiBroadcast.route) },
                onLogBroadcast = { navController.navigate(DestinasiLogBroadcast.route) }
            )
        }

        composable(DestinasiBerandaAsisten.route) {
            BerandaPenggunaScreen(
                nama = "",
                isInstruktur = false,
                onLogout = keLogin,
                onPilihTab = pilihTabPengguna
            )
        }

        composable(DestinasiBerandaInstruktur.route) {
            BerandaPenggunaScreen(
                nama = "",
                isInstruktur = true,
                onLogout = keLogin,
                onPilihTab = pilihTabPengguna
            )
        }

        composable(DestinasiInformasi.route) {
            val isInstruktur = routeBerandaAktif == DestinasiBerandaInstruktur.route
            InformasiScreen(
                nama = "",
                isInstruktur = isInstruktur,
                onLogout = keLogin,
                onPilihTab = pilihTabPengguna
            )
        }

        composable(DestinasiKelolaAdmin.route) { entry ->
            val pesanSukses by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_SUKSES, null)
                .collectAsState()
            KelolaAdminScreen(
                onKembali = kembali,
                onTambah = { navController.navigate(DestinasiFormTambahAdmin.route) },
                onUbah = { uname -> navController.navigate(DestinasiFormUbahAdmin.buatRoute(uname)) },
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

        composable(DestinasiKelolaJadwal.route) { entry ->
            val pesanSukses by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_SUKSES, null)
                .collectAsState()
            KelolaJadwalScreen(
                onKembali = kembali,
                onTambah = { navController.navigate(DestinasiFormTambahJadwal.route) },
                onUbah = { uname, hari ->
                    navController.navigate(DestinasiFormUbahJadwal.buatRoute(uname, hari))
                },
                pesanSukses = pesanSukses,
                onPesanSuksesDikonsumsi = {
                    entry.savedStateHandle.remove<String>(KUNCI_PESAN_SUKSES)
                }
            )
        }

        composable(DestinasiBroadcast.route) {
            BroadcastScreen(onKembali = kembali)
        }

        composable(DestinasiLogBroadcast.route) { entry ->
            val pesanSukses by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_SUKSES, null)
                .collectAsState()
            LogBroadcastScreen(
                onKembali = kembali,
                onTambah = { navController.navigate(DestinasiFormTambahLog.route) },
                onUbah = { idLog -> navController.navigate(DestinasiFormUbahLog.buatRoute(idLog)) },
                pesanSukses = pesanSukses,
                onPesanSuksesDikonsumsi = {
                    entry.savedStateHandle.remove<String>(KUNCI_PESAN_SUKSES)
                }
            )
        }

        composable(DestinasiFormTambahAdmin.route) {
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
                navArgument(DestinasiFormUbahJadwal.ARG_HARI) { type = NavType.StringType }
            )
        ) {
            FormJadwalScreen(
                judul = stringResource(DestinasiFormUbahJadwal.titleRes),
                isUbah = true,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(DestinasiFormTambahLog.route) {
            FormLogScreen(
                judul = stringResource(DestinasiFormTambahLog.titleRes),
                isUbah = false,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }

        composable(
            route = DestinasiFormUbahLog.routeDenganArgumen,
            arguments = listOf(
                navArgument(DestinasiFormUbahLog.ARG_ID_LOG) { type = NavType.IntType }
            )
        ) {
            FormLogScreen(
                judul = stringResource(DestinasiFormUbahLog.titleRes),
                isUbah = true,
                onKembali = kembali,
                onBerhasil = kembaliDenganPesan
            )
        }
    }
}
