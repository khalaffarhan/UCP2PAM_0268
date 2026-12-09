package com.example.ucp2pam.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2pam.ui.screen.auth.LoginScreen
import com.example.ucp2pam.ui.screen.auth.RegisterScreen
import com.example.ucp2pam.ui.screen.detail.DetailScreen
import com.example.ucp2pam.ui.screen.form.FormHewanScreen
import com.example.ucp2pam.ui.screen.home.HomeScreen
import com.example.ucp2pam.ui.viewmodel.AuthViewModel
import com.example.ucp2pam.ui.viewmodel.HewanViewModel

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsStateWithLifecycle()

    when (isLoggedIn) {
        null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        else -> {
            // Titik awal ditentukan SEKALI saat pertama kali status login diketahui
            val startDestination = remember {
                if (isLoggedIn == true) Routes.HOME else Routes.LOGIN
            }
            AppNavGraph(
                startDestination = startDestination,
                isLoggedIn = isLoggedIn == true,
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel
            )
        }
    }
}

@Composable
private fun AppNavGraph(
    startDestination: String,
    isLoggedIn: Boolean,
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val navController = rememberNavController()

    // Logout manual atau token ditolak server -> kembali ke Login, hapus backstack
    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn) {
            val current = navController.currentDestination?.route
            if (current != null && current != Routes.LOGIN && current != Routes.REGISTER) {
                navController.navigate(Routes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) },
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                hewanViewModel = hewanViewModel,
                authViewModel = authViewModel,
                onAddClick = { navController.navigate(Routes.form()) },
                onItemClick = { id -> navController.navigate(Routes.detail(id)) },
                onEditClick = { id -> navController.navigate(Routes.form(id)) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: -1
            DetailScreen(
                id = id,
                hewanViewModel = hewanViewModel,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.form(id)) }
            )
        }

        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: -1
            FormHewanScreen(
                id = if (id == -1) null else id,
                hewanViewModel = hewanViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}