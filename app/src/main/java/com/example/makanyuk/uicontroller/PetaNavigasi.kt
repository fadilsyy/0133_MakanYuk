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
import com.example.makanyuk.uicontroller.route.DestinasiInformasi
import com.example.makanyuk.uicontroller.route.DestinasiLogin
import com.example.makanyuk.view.BerandaAdminScreen
import com.example.makanyuk.view.BerandaPenggunaScreen
import com.example.makanyuk.view.InformasiScreen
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
                onKelolaAdmin = {},
                onKelolaAsisten = {},
                onKelolaInstruktur = {},
                onKelolaJadwal = {},
                onBroadcast = {},
                onLogBroadcast = {}
            )
        }

        composable(DestinasiBerandaAdmin.route) {
            BerandaAdminScreen(
                judul = stringResource(DestinasiBerandaAdmin.titleRes),
                namaAdmin = contohAdmin.nama_admin,
                isSuperAdmin = false,
                onLogout = keLogin,
                onKelolaAdmin = {},
                onKelolaAsisten = {},
                onKelolaInstruktur = {},
                onKelolaJadwal = {},
                onBroadcast = {},
                onLogBroadcast = {}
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
    }
}
