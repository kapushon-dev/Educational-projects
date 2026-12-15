package com.example.passwordmanager.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.passwordmanager.presentation.add.AddPasswordRoute
import com.example.passwordmanager.presentation.details.PasswordDetailsRoute
import com.example.passwordmanager.presentation.login.LoginScreen
import com.example.passwordmanager.presentation.list.PasswordListRoute
import com.example.passwordmanager.presentation.settings.SettingsScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "main"
    ) {
        composable("login") {
            LoginScreen()
        }
        composable("main") {
            PasswordListRoute(
                onPasswordClick = { id -> navController.navigate("details/$id") },
                onAddClick = { navController.navigate("add") },
                onSettingsClick = { navController.navigate("settings") }
            )
        }
        composable(
            route = "details/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) {
            PasswordDetailsRoute(onNavigateBack = { navController.popBackStack() })
        }

        composable("settings") {
            SettingsScreen()
        }

        composable("add") {
            AddPasswordRoute(
                onSaved = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}