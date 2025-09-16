package com.example.culturespot.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.culturespot.ui.signin.SignInScreen
import com.example.culturespot.ui.signup.SignUpScreen
import com.example.culturespot.ui.map.MapScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = "signin"
    ) {
        composable("signin") {
            SignInScreen(
                navController = navController
            )
        }

        composable("signup") {
            SignUpScreen(
                navController = navController,
            )
        }

        composable("map") {
            MapScreen()
        }
    }
}
