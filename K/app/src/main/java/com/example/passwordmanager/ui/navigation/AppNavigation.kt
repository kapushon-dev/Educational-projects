package com.example.passwordmanager.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.passwordmanager.app.di.AppContainer
import com.example.passwordmanager.core.security.crypto.VaultAccessMode
import com.example.passwordmanager.ui.generator.GeneratorRoute
import com.example.passwordmanager.ui.rotation.RotationRoute
import com.example.passwordmanager.ui.security.SettingsRoute
import com.example.passwordmanager.ui.secondary.SecondaryCodeRoute
import com.example.passwordmanager.ui.security.VaultAccessRoute
import com.example.passwordmanager.ui.vault.add.AddPasswordRoute
import com.example.passwordmanager.ui.vault.details.PasswordDetailsRoute
import com.example.passwordmanager.ui.vault.list.PasswordListRoute

@Composable
fun AppNavigation(container: AppContainer) {
    val navController = rememberNavController()
    val isUnlocked by container.vaultSession.isUnlocked.collectAsState()
    val accessMode by container.vaultSession.accessMode.collectAsState()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    LaunchedEffect(isUnlocked, currentRoute) {
        if (!isUnlocked && currentRoute != AppDestinations.VAULT_ACCESS) {
            navController.navigate(AppDestinations.VAULT_ACCESS) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = AppDestinations.VAULT_ACCESS,
            modifier = Modifier.weight(1f)
        ) {
        composable(AppDestinations.VAULT_ACCESS) {
            VaultAccessRoute(
                repository = container.vaultAccessRepository,
                onUnlocked = {
                    navController.navigate(AppDestinations.PASSWORD_LIST) {
                        popUpTo(AppDestinations.VAULT_ACCESS) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(AppDestinations.PASSWORD_LIST) {
            PasswordListRoute(
                onPasswordClick = { id ->
                    navController.navigate(AppDestinations.passwordDetails(id))
                },
                onAddClick = { navController.navigate(AppDestinations.ADD_PASSWORD) },
                onSettingsClick = { navController.navigate(AppDestinations.SETTINGS) }
            )
        }
        composable(
            route = AppDestinations.PASSWORD_DETAILS,
            arguments = listOf(
                navArgument(AppDestinations.PASSWORD_ID_ARGUMENT) {
                    type = NavType.IntType
                }
            )
        ) {
            PasswordDetailsRoute(onNavigateBack = { navController.popBackStack() })
        }
        composable(AppDestinations.ADD_PASSWORD) {
            AddPasswordRoute(
                onSaved = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(AppDestinations.SETTINGS) {
            SettingsRoute(
                repository = container.vaultAccessRepository,
                isOwnerSession = accessMode == VaultAccessMode.OWNER,
                onGeneratorClick = { navController.navigate(AppDestinations.GENERATOR) },
                onRotationClick = { navController.navigate(AppDestinations.ROTATION) },
                onSecondaryCodeClick = {
                    navController.navigate(AppDestinations.SECONDARY_CODE)
                },
                onLockClick = { container.lockVault() },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(AppDestinations.GENERATOR) {
            GeneratorRoute(onNavigateBack = { navController.popBackStack() })
        }
        composable(AppDestinations.ROTATION) {
            RotationRoute(onNavigateBack = { navController.popBackStack() })
        }
        composable(AppDestinations.SECONDARY_CODE) {
            SecondaryCodeRoute(
                repository = container.secondaryCodeRepository,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
    }
}
