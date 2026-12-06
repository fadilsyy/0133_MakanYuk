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
    val navigateToHome: (String) -> Unit = { tujuan ->
        navController.navigate(tujuan) {
            popUpTo(DestinasiNavigasi.LOGIN) { inclusive = true }
            launchSingleTop = true
        }
    }

    val navigateToLogin: () -> Unit = {
        navController.navigate(DestinasiNavigasi.LOGIN) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = DestinasiNavigasi.LOGIN
    ) {
        composable(DestinasiNavigasi.LOGIN) {
            LoginScreen(
                onNavigateSuperAdmin = { navigateToHome(DestinasiNavigasi.HOME_SUPER_ADMIN) },
                onNavigateAdmin = { navigateToHome(DestinasiNavigasi.HOME_ADMIN) },
                onNavigateAsisten = { navigateToHome(DestinasiNavigasi.HOME_ASISTEN) }
            )
        }
        composable(DestinasiNavigasi.HOME_SUPER_ADMIN) {
            SuperAdminHomeScreen(
                onNavigateLogin = navigateToLogin
            )
        }
        composable(DestinasiNavigasi.HOME_ADMIN) {
            AdminHomeScreen(
                onNavigateLogin = navigateToLogin
            )
        }
        composable(DestinasiNavigasi.HOME_ASISTEN) {
            AsistenHomeScreen(
                onNavigateLogin = navigateToLogin
            )
        }
    }
}