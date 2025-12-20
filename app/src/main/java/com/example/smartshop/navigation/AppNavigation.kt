package com.example.smartshop.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.smartshop.auth.LoginScreen
import com.example.smartshop.ui.HomeScreen
import com.example.smartshop.ui.screens.AddProductScreen
import com.example.smartshop.ui.screens.EditProductScreen
import com.example.smartshop.ui.screens.ProductListScreen
import com.example.smartshop.ui.screens.StatsScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(onLoginSuccess = {
                navController.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        composable("home") {
            HomeScreen(navController = navController)
        }
        composable("product_list") {
            ProductListScreen(navController = navController)
        }
        composable("add_product") {
            AddProductScreen(navController = navController)
        }
        composable(
            route = "edit_product/{productId}",
            arguments = listOf(
                navArgument("productId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 0
            EditProductScreen(
                navController = navController,
                productId = productId
            )
        }
        composable("stats") {
            StatsScreen(navController = navController)
        }
    }
}
