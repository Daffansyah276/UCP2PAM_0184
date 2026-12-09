package com.example.ucp2pam.uicontroller.route

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.repositori.AplikasiTernak
import com.example.ucp2pam.uicontroller.view.*

@Composable
fun TernakApp(navController: NavHostController = rememberNavController(), modifier: Modifier = Modifier) {
    HostNavigasi(navController = navController, modifier = modifier)
}

@Composable
fun HostNavigasi(navController: NavHostController, modifier: Modifier = Modifier) {
    val app = LocalContext.current.applicationContext as AplikasiTernak
    val startDest = if (app.container.sessionManager.isLoggedIn()) DestinasiHome.route else DestinasiLogin.route

    NavHost(navController = navController, startDestination = startDest, modifier = modifier) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = { navController.navigate(DestinasiHome.route) { popUpTo(DestinasiLogin.route) { inclusive = true } } },
                navigateToRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }
        composable(DestinasiRegister.route) {
            RegisterScreen(onRegisterSuccess = { navController.popBackStack() }, navigateBack = { navController.popBackStack() })
        }
        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntry.route) },
                navigateToItemUpdate = { navController.navigate("${DestinasiDetail.route}/$it") },
                onLogout = { navController.navigate(DestinasiLogin.route) { popUpTo(0) { inclusive = true } } }
            )
        }
        composable(DestinasiEntry.route) {
            EntryHewanScreen(navigateBack = { navController.popBackStack() })
        }
        composable(
            DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) { type = NavType.IntType })
        ) {
            DetailsHewanScreen(
                navigateToEditItem = { navController.navigate("${DestinasiEdit.route}/$it") },
                navigateBack = { navController.popBackStack() }
            )
        }
        composable(
            DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) { type = NavType.IntType })
        ) {
            EditHewanScreen(
                navigateBack = { navController.navigate(DestinasiHome.route) { popUpTo(DestinasiHome.route) { inclusive = true } } },
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
