package com.d3ifcool.freelanceos.feature.auth.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.d3ifcool.freelanceos.feature.auth.presentation.screen.LoginScreen
import com.d3ifcool.freelanceos.feature.auth.presentation.screen.RegisterScreen
import com.d3ifcool.freelanceos.feature.auth.presentation.screen.SplashScreen
import com.d3ifcool.freelanceos.feature.auth.presentation.viewmodel.AuthViewModel

const val ROUTE_SPLASH = "splash"
const val ROUTE_LOGIN = "login"
const val ROUTE_REGISTER = "register"
const val ROUTE_PROFILE = "profile"

fun NavGraphBuilder.authGraph(
    navController: NavController,
    authViewModel: AuthViewModel,
    onAuthSuccess: () -> Unit
) {
    composable(ROUTE_SPLASH) {
        SplashScreen(
            onTimeout = {
                navController.navigate(ROUTE_LOGIN) {
                    popUpTo(ROUTE_SPLASH) { inclusive = true }
                }
            }
        )
    }

    composable(ROUTE_LOGIN) {
        LoginScreen(
            viewModel = authViewModel,
            onNavigateToRegister = {
                navController.navigate(ROUTE_REGISTER)
            },
            onLoginSuccess = onAuthSuccess
        )
    }

    composable(ROUTE_REGISTER) {
        RegisterScreen(
            viewModel = authViewModel,
            onNavigateToLogin = {
                navController.popBackStack()
            },
            onRegisterSuccess = onAuthSuccess
        )
    }

    composable(ROUTE_PROFILE) {
        com.d3ifcool.freelanceos.feature.auth.presentation.screen.ProfileScreen(
            viewModel = authViewModel,
            onNavigateBack = {
                navController.popBackStack()
            },
            onLogoutSuccess = {
                navController.navigate(ROUTE_LOGIN) {
                    popUpTo(0) { inclusive = true }
                }
            }
        )
    }
}
