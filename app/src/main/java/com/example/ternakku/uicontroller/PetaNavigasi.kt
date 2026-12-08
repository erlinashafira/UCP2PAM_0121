package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.uicontroller.route.DestinasiLogin
import com.example.ternakku.uicontroller.route.DestinasiRegister
import com.example.ternakku.view.HalamanDetail
import com.example.ternakku.view.HalamanEdit
import com.example.ternakku.view.HalamanEntry
import com.example.ternakku.view.HalamanHome
import com.example.ternakku.view.HalamanLogin
import com.example.ternakku.view.HalamanRegister
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

@Composable
fun PetaNavigasi(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory),
    hewanViewModel: HewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val token by authViewModel.tokenState.collectAsState()

    LaunchedEffect(token) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (!token.isNullOrBlank()) {
            if (currentRoute == DestinasiLogin.route || currentRoute == DestinasiRegister.route) {
                navController.navigate(DestinasiHome.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else {
            if (currentRoute != null &&
                currentRoute != DestinasiLogin.route &&
                currentRoute != DestinasiRegister.route
            ) {
                navController.navigate(DestinasiLogin.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                viewModel = authViewModel,
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            HalamanRegister(
                viewModel = authViewModel,
                onNavigateBackToLogin = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiHome.route) {
            HalamanHome(
                hewanViewModel = hewanViewModel,
                authViewModel = authViewModel,
                onNavigateToEntry = {
                    hewanViewModel.clearMessages()
                    navController.navigate(DestinasiEntry.route)
                },
                onNavigateToDetail = { id ->
                    hewanViewModel.clearMessages()
                    navController.navigate("${DestinasiDetail.route}/$id")
                }
            )
        }

        composable(DestinasiEntry.route) {
            HalamanEntry(
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.hewanIdArg) { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(DestinasiDetail.hewanIdArg) ?: 0
            HalamanDetail(
                hewanId = hewanId,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { id ->
                    hewanViewModel.clearMessages()
                    navController.navigate("${DestinasiEdit.route}/$id")
                }
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.hewanIdArg) { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(DestinasiEdit.hewanIdArg) ?: 0
            HalamanEdit(
                hewanId = hewanId,
                viewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}