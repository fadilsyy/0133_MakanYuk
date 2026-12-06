package com.example.makanyuk.uicontroller

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.makanyuk.uicontroller.route.DestinasiNavigasi
import com.example.makanyuk.view.AdminHomeScreen
import com.example.makanyuk.view.AsistenHomeScreen
import com.example.makanyuk.view.LoginScreen
import com.example.makanyuk.view.SuperAdminHomeScreen

@Composable
fun PetaNavigasi(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = DestinasiNavigasi.LOGIN
    ) {
        composable(DestinasiNavigasi.LOGIN) {
            LoginScreen(
                onNavigateSuperAdmin = { navController.navigate(DestinasiNavigasi.HOME_SUPER_ADMIN) },
                onNavigateAdmin = { navController.navigate(DestinasiNavigasi.HOME_ADMIN) },
                onNavigateAsisten = { navController.navigate(DestinasiNavigasi.HOME_ASISTEN) }
            )
        }
        composable(DestinasiNavigasi.HOME_SUPER_ADMIN) {
            SuperAdminHomeScreen(
                onNavigateLogin = { navController.navigate(DestinasiNavigasi.LOGIN) }
            )
        }
        composable(DestinasiNavigasi.HOME_ADMIN) {
            AdminHomeScreen(
                onNavigateLogin = { navController.navigate(DestinasiNavigasi.LOGIN) }
            )
        }
        composable(DestinasiNavigasi.HOME_ASISTEN) {
            AsistenHomeScreen(
                onNavigateLogin = { navController.navigate(DestinasiNavigasi.LOGIN) }
            )
        }
    }
}