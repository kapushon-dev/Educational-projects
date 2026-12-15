package com.example.passwordmanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.passwordmanager.ui.screens.DatailsScreen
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
                onSettingsClick = {navController.navigate("settings")},
                onDatailScreen = {navController.navigate("datails/1")}
            )
        }
        composable(
            "datails/{id}",
            arguments = listOf(
                navArgument("id"){
                type = NavType.IntType
                }
            )
        ){
            backStackEntry ->
            val passwordId = backStackEntry.arguments?.getInt("id");
            DatailsScreen(passwordId)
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