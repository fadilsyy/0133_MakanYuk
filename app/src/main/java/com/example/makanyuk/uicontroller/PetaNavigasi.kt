package com.example.makanyuk.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.makanyuk.modeldata.contohAdmin
import com.example.makanyuk.modeldata.contohAsisten
import com.example.makanyuk.modeldata.contohInstruktur
import com.example.makanyuk.modeldata.contohSuperAdmin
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
                namaAdmin = contohSuperAdmin.nama_admin,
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
                namaAdmin = contohAdmin.nama_admin,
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
                nama = contohAsisten.nama,
                isInstruktur = false,
                onLogout = keLogin,
                onPilihTab = pilihTabPengguna
            )
        }

        composable(DestinasiBerandaInstruktur.route) {
            BerandaPenggunaScreen(
                nama = contohInstruktur.nama,
                isInstruktur = true,
                onLogout = keLogin,
                onPilihTab = pilihTabPengguna
            )
        }

        composable(DestinasiInformasi.route) {
            val isInstruktur = routeBerandaAktif == DestinasiBerandaInstruktur.route
            InformasiScreen(
                nama = if (isInstruktur) contohInstruktur.nama else contohAsisten.nama,
                isInstruktur = isInstruktur,
                onLogout = keLogin,
                onPilihTab = pilihTabPengguna
            )
        }

        composable(DestinasiKelolaAdmin.route) {
            KelolaAdminScreen(
                onKembali = kembali,
                onTambah = { navController.navigate(DestinasiFormTambahAdmin.route) },
                onUbah = { navController.navigate(DestinasiFormUbahAdmin.route) }
            )
        }

        composable(DestinasiKelolaAsisten.route) {
            KelolaAsistenScreen(
                onKembali = kembali,
                onImporCsv = { navController.navigate(DestinasiImporCsv.route) },
                onTambah = { navController.navigate(DestinasiFormTambahAsisten.route) },
                onUbah = { navController.navigate(DestinasiFormUbahAsisten.route) }
            )
        }

        composable(DestinasiKelolaInstruktur.route) {
            KelolaInstrukturScreen(
                onKembali = kembali,
                onImporCsv = { navController.navigate(DestinasiImporCsv.route) },
                onTambah = { navController.navigate(DestinasiFormTambahInstruktur.route) },
                onUbah = { navController.navigate(DestinasiFormUbahInstruktur.route) }
            )
        }

        composable(DestinasiImporCsv.route) {
            ImporCsvScreen(onKembali = kembali)
        }

        composable(DestinasiKelolaJadwal.route) {
            KelolaJadwalScreen(
                onKembali = kembali,
                onTambah = { navController.navigate(DestinasiFormTambahJadwal.route) },
                onUbah = { navController.navigate(DestinasiFormUbahJadwal.route) }
            )
        }

        composable(DestinasiBroadcast.route) {
            BroadcastScreen(onKembali = kembali)
        }

        composable(DestinasiLogBroadcast.route) {
            LogBroadcastScreen(
                onKembali = kembali,
                onTambah = { navController.navigate(DestinasiFormTambahLog.route) },
                onUbah = { navController.navigate(DestinasiFormUbahLog.route) }
            )
        }

        composable(DestinasiFormTambahAdmin.route) {
            FormAdminScreen(
                judul = stringResource(DestinasiFormTambahAdmin.titleRes),
                isUbah = false,
                onKembali = kembali
            )
        }

        composable(DestinasiFormUbahAdmin.route) {
            FormAdminScreen(
                judul = stringResource(DestinasiFormUbahAdmin.titleRes),
                isUbah = true,
                onKembali = kembali
            )
        }

        composable(DestinasiFormTambahAsisten.route) {
            FormAsistenScreen(
                judul = stringResource(DestinasiFormTambahAsisten.titleRes),
                isUbah = false,
                onKembali = kembali
            )
        }

        composable(DestinasiFormUbahAsisten.route) {
            FormAsistenScreen(
                judul = stringResource(DestinasiFormUbahAsisten.titleRes),
                isUbah = true,
                onKembali = kembali
            )
        }

        composable(DestinasiFormTambahInstruktur.route) {
            FormInstrukturScreen(
                judul = stringResource(DestinasiFormTambahInstruktur.titleRes),
                isUbah = false,
                onKembali = kembali
            )
        }

        composable(DestinasiFormUbahInstruktur.route) {
            FormInstrukturScreen(
                judul = stringResource(DestinasiFormUbahInstruktur.titleRes),
                isUbah = true,
                onKembali = kembali
            )
        }

        composable(DestinasiFormTambahJadwal.route) {
            FormJadwalScreen(
                judul = stringResource(DestinasiFormTambahJadwal.titleRes),
                isUbah = false,
                onKembali = kembali
            )
        }

        composable(DestinasiFormUbahJadwal.route) {
            FormJadwalScreen(
                judul = stringResource(DestinasiFormUbahJadwal.titleRes),
                isUbah = true,
                onKembali = kembali
            )
        }

        composable(DestinasiFormTambahLog.route) {
            FormLogScreen(
                judul = stringResource(DestinasiFormTambahLog.titleRes),
                isUbah = false,
                onKembali = kembali
            )
        }

        composable(DestinasiFormUbahLog.route) {
            FormLogScreen(
                judul = stringResource(DestinasiFormUbahLog.titleRes),
                isUbah = true,
                onKembali = kembali
            )
        }
    }
}
