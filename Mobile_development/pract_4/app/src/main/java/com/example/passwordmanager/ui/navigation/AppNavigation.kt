package com.example.passwordmanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.passwordmanager.data.findItemById
import com.example.passwordmanager.data.sampleItems
import com.example.passwordmanager.ui.screens.ItemDetailsScreen
import com.example.passwordmanager.ui.screens.LoginScreen
import com.example.passwordmanager.ui.screens.MainScreen
import com.example.passwordmanager.ui.screens.SettingsScreen

@Composable
fun AppNovigation(){
    val navController = rememberNavController();
    NavHost(
        navController,
        startDestination = "main"
    ){
        composable("login"){
            LoginScreen()
        }
        composable("main"){
            MainScreen(
                allItems = sampleItems,
                onItemClick = { id -> navController.navigate("details/$id") },
                onSettingsClick = { navController.navigate("settings") }
            )
        }
        composable(
            "details/{id}",
            arguments = listOf(
                navArgument("id"){
                type = NavType.IntType
                }
            )
        ){
            backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: -1
            ItemDetailsScreen(
                item = findItemById(id),
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("settings") {
            SettingsScreen()
        }

        composable("userData") {

        }
        composable("hairData") {

        }
    }
}