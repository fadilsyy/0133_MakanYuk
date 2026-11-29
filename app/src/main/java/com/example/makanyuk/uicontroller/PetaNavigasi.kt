package com.example.makanyuk.uicontroller

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.makanyuk.uicontroller.route.DestinasiNavigasi
import com.example.makanyuk.view.AdminHomeScreen
import com.example.makanyuk.view.LoginScreen
import com.example.makanyuk.view.PendampingHomeScreen
import com.example.makanyuk.view.RegisterScreen

@Composable
fun PetaNavigasi(navController: NavHostController = rememberNavController()) {
    NavHost(
        navController = navController,
        startDestination = DestinasiNavigasi.LOGIN
    ) {
        composable(DestinasiNavigasi.LOGIN) {
            LoginScreen(
                onNavigateRegister = { navController.navigate(DestinasiNavigasi.REGISTER) },
                onNavigateAdmin = { navController.navigate(DestinasiNavigasi.HOME_ADMIN) },
                onNavigatePendamping = { navController.navigate(DestinasiNavigasi.HOME_PENDAMPING) }
            )
        }
        composable(DestinasiNavigasi.REGISTER) {
            RegisterScreen(
                onNavigateLogin = { navController.navigate(DestinasiNavigasi.LOGIN) }
            )
        }
        composable(DestinasiNavigasi.HOME_ADMIN) {
            AdminHomeScreen(
                onNavigateLogin = { navController.navigate(DestinasiNavigasi.LOGIN) }
            )
        }
        composable(DestinasiNavigasi.HOME_PENDAMPING) {
            PendampingHomeScreen(
                onNavigateLogin = { navController.navigate(DestinasiNavigasi.LOGIN) }
            )
        }
    }
}