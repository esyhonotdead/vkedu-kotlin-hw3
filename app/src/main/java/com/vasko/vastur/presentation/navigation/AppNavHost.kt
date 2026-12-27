package com.vasko.vastur.presentation.navigation

import android.os.Bundle
import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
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
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vasko.vastur.presentation.screens.FiltersRoute
import com.vasko.vastur.presentation.screens.HomeScreen
import com.vasko.vastur.presentation.screens.RoutesRoute
import com.vasko.vastur.presentation.veiwmodel.ApiViewModelFactory

object AppRoutes {
    const val HOME = "home"
    const val ROUTES = "routes"
    const val FILTERS = "filters"
}

private const val KEY_ROUTE_CRITERIA = "route_criteria"

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val factory = remember(context) { ApiViewModelFactory(context) }
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            AnimatedVisibility(
                visible = AppTab.entries.any { it.route != null && it.route == currentRoute },
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onTabClick = navController::navigateToTab
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.HOME,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable(AppRoutes.HOME) {
                HomeScreen()
            }
            composable(AppRoutes.ROUTES) { entry ->
                val criteriaFlow = remember(entry) {
                    entry.savedStateHandle.getStateFlow(KEY_ROUTE_CRITERIA, Bundle.EMPTY)
                }
                val criteriaBundle by criteriaFlow.collectAsStateWithLifecycle()
                RoutesRoute(
                    criteria = remember(criteriaBundle) { criteriaBundle.toRouteCriteria() },
                    routesViewModel = viewModel(factory = factory),
                    filtersViewModel = viewModel(factory = factory),
                    walksViewModel = viewModel(factory = factory),
                    onFiltersClick = {
                        navController.navigate(AppRoutes.FILTERS) { launchSingleTop = true }
                    },
                    onRouteClick = {}
                )
            }
            composable(
                route = AppRoutes.FILTERS,
                enterTransition = { slideIntoContainer(SlideDirection.Start) },
                popExitTransition = { slideOutOfContainer(SlideDirection.End) }
            ) { entry ->
                val routesEntry = remember(entry) {
                    navController.getBackStackEntry(AppRoutes.ROUTES)
                }
                val closeFilters = {
                    navController.popBackStack(AppRoutes.FILTERS, inclusive = true)
                    Unit
                }
                FiltersRoute(
                    initialCriteria = remember(routesEntry) {
                        routesEntry.savedStateHandle
                            .get<Bundle>(KEY_ROUTE_CRITERIA)
                            ?.toRouteCriteria()
                    },
                    filtersViewModel = viewModel(factory = factory),
                    routesViewModel = viewModel(
                        viewModelStoreOwner = routesEntry,
                        factory = factory
                    ),
                    onBackClick = closeFilters,
                    onApply = { criteria ->
                        routesEntry.savedStateHandle[KEY_ROUTE_CRITERIA] = criteria.toBundle()
                        closeFilters()
                    }
                )
            }
        }
    }
}

private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
