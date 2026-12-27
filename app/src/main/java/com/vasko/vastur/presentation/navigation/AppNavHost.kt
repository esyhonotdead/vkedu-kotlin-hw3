package com.vasko.vastur.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vasko.vastur.R
import com.vasko.vastur.presentation.screens.HomeScreen
import com.vasko.vastur.presentation.ui.components.BottomNavBar
import com.vasko.vastur.presentation.ui.components.BottomNavItem
import com.vasko.vastur.presentation.ui.theme.Dimens

object AppRoutes {
    const val HOME = "home"
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    Scaffold(
        containerColor = colorResource(
            R.color.home_screen_background
        ),
        bottomBar = {
            BottomNavBar(
                selectedItem = BottomNavItem.HOME,
                enabledItems = setOf(BottomNavItem.HOME),
                onItemSelected = { item ->
                    if (item == BottomNavItem.HOME) {
                        navController.navigate(AppRoutes.HOME) {
                            launchSingleTop = true
                        }
                    }
                },
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(
                        horizontal = Dimens.SpacingMedium,
                        vertical = Dimens.SpacingVerySmall
                    )
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            composable(AppRoutes.HOME) {
                HomeScreen()
            }
        }
    }
}