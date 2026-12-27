
package com.vasko.vastur.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vasko.vastur.presentation.screens.AuthWelcomeScreen
import com.vasko.vastur.presentation.screens.HomeScreen
import com.vasko.vastur.presentation.screens.LoginScreen
import com.vasko.vastur.presentation.screens.RegisterScreen

object AppRoutes {
    const val AUTH_WELCOME = "auth_welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val ROUTES = "routes"
    const val FILTERS = "filters"
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.AUTH_WELCOME
    ) {
        composable(AppRoutes.AUTH_WELCOME) {
            AuthWelcomeScreen(navController)
        }

        composable(AppRoutes.LOGIN) {
            LoginScreen(navController)
        }

        composable(AppRoutes.REGISTER) {
            RegisterScreen(navController)
        }

        composable(AppRoutes.HOME) {
            HomeScreen()
        }
    }
}
