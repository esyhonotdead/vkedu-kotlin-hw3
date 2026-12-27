package com.vasko.vastur.presentation.navigation

import android.os.Bundle
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vasko.vastur.presentation.screens.FiltersScreen
import com.vasko.vastur.presentation.screens.HomeScreen
import com.vasko.vastur.presentation.screens.RoutesScreen
import com.vasko.vastur.presentation.ui.components.BottomNavBar
import com.vasko.vastur.presentation.ui.components.BottomNavItem
import com.vasko.vastur.presentation.ui.theme.Dimens
import com.vasko.vastur.presentation.veiwmodel.ApiViewModelFactory

object AppRoutes {
    const val HOME = "home"
    const val ROUTES = "routes"
    const val FILTERS = "filters"
}

private const val KEY_ROUTE_CRITERIA = "route_criteria"

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val factory = remember { ApiViewModelFactory(context) }
    val currentEntry by navController.currentBackStackEntryAsState()

    val selectedTab = when (currentEntry?.destination?.route) {
        AppRoutes.HOME -> BottomNavItem.HOME
        AppRoutes.ROUTES -> BottomNavItem.CATALOG
        else -> null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            AnimatedVisibility(
                visible = selectedTab != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                BottomNavBar(
                    selectedItem = selectedTab ?: BottomNavItem.CATALOG,
                    onItemSelected = { item ->
                        when (item) {
                            BottomNavItem.HOME -> openTab(navController, AppRoutes.HOME)
                            BottomNavItem.CATALOG -> openTab(navController, AppRoutes.ROUTES)
                            else -> Unit
                        }
                    },
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(
                            horizontal = Dimens.SpacingMedium,
                            vertical = Dimens.SpacingVerySmall
                        ),
                    enabledItems = setOf(BottomNavItem.HOME, BottomNavItem.CATALOG)
                )
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .padding(innerPadding)
            .consumeWindowInsets(innerPadding)

        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable(AppRoutes.HOME) {
                Box(modifier = contentModifier) {
                    HomeScreen()
                }
            }

            composable(AppRoutes.ROUTES) { entry ->
                val criteriaBundle by entry.savedStateHandle
                    .getStateFlow(KEY_ROUTE_CRITERIA, Bundle.EMPTY)
                    .collectAsStateWithLifecycle()

                Box(modifier = contentModifier) {
                    RoutesScreen(
                        criteria = criteriaFromBundle(criteriaBundle),
                        routesViewModel = viewModel(factory = factory),
                        filtersViewModel = viewModel(factory = factory),
                        onFiltersClick = {
                            navController.navigate(AppRoutes.FILTERS) { launchSingleTop = true }
                        },
                        onRouteClick = {}
                    )
                }
            }

            composable(
                route = AppRoutes.FILTERS,
                enterTransition = { slideIntoContainer(SlideDirection.Start) },
                popExitTransition = { slideOutOfContainer(SlideDirection.End) }
            ) {
                val routesEntry = remember { navController.previousBackStackEntry }
                val savedState = routesEntry?.savedStateHandle

                Box(modifier = contentModifier) {
                    FiltersScreen(
                        initialCriteria = criteriaFromBundle(savedState?.get(KEY_ROUTE_CRITERIA)),
                        filtersViewModel = viewModel(factory = factory),
                        routesViewModel = viewModel(factory = factory),
                        onBackClick = { closeFilters(navController) },
                        onApplyClick = { criteria ->
                            savedState?.set(KEY_ROUTE_CRITERIA, criteriaToBundle(criteria))
                            closeFilters(navController)
                        }
                    )
                }
            }
        }
    }
}

private fun closeFilters(navController: NavHostController) {
    navController.popBackStack(AppRoutes.FILTERS, inclusive = true)
}

private fun openTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(AppRoutes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
