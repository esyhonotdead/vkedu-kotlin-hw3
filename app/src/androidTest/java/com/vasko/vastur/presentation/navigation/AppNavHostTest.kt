package com.vasko.vastur.presentation.navigation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vasko.vastur.R
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppNavHostTest {
    @get:Rule
    val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var navController: NavHostController

    @Before
    fun setUp() {
        compose.setContent {
            navController = rememberNavController()
            AppNavHost(navController)
        }
    }

    @Test
    fun startsAtHome() {
        assertRoute(AppRoutes.HOME)
    }

    @Test
    fun opensFiltersFromRoutesAndReturns() {
        compose.onNodeWithContentDescription(context.getString(R.string.nav_catalog)).performClick()
        assertRoute(AppRoutes.ROUTES)
        compose.onNodeWithText(context.getString(R.string.filters_title)).performClick()
        assertRoute(AppRoutes.FILTERS)
        compose.onNodeWithContentDescription(context.getString(R.string.action_back)).performClick()
        assertRoute(AppRoutes.ROUTES)
    }

    private fun assertRoute(expected: String) {
        compose.runOnIdle {
            assertEquals(expected, navController.currentDestination?.route)
        }
    }
}
