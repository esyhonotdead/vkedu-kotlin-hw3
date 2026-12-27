package com.vasko.vastur.presentation.navigation
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
@RunWith(AndroidJUnit4::class)
class AppNavHostTest {
    @get:Rule val compose = createComposeRule()
    @Test fun startsAtHome() {
        lateinit var navController: NavHostController
        compose.setContent {
            navController = rememberNavController()
            AppNavHost(navController)
        }
        compose.runOnIdle {
            assertEquals(AppRoutes.HOME, navController.currentDestination?.route)
        }
    }
}
