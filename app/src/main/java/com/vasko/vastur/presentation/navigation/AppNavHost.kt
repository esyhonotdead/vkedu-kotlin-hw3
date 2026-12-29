package com.vasko.vastur.presentation.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.vasko.vastur.R
import com.vasko.vastur.presentation.screens.AuthWelcomeScreen
import com.vasko.vastur.presentation.screens.FiltersRoute
import com.vasko.vastur.presentation.screens.HomeRoute
import com.vasko.vastur.presentation.screens.LoginScreen
import com.vasko.vastur.presentation.screens.RegisterScreen
import com.vasko.vastur.presentation.screens.RouteDetailsRoute
import com.vasko.vastur.presentation.screens.RouteMapRoute
import com.vasko.vastur.presentation.screens.RoutesRoute
import com.vasko.vastur.presentation.viewmodel.AppViewModelFactory

object AppRoutes {
    const val AUTH_WELCOME = "auth_welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAIN = "main"
    const val HOME = "home"
    const val ROUTES = "routes"
    const val FILTERS = "filters"
    const val ROUTE_ID = "routeId"
    const val ROUTE_DETAILS = "routes/{$ROUTE_ID}"
    const val ROUTE_MAP = "routes/{$ROUTE_ID}/map"

    fun routeMap(id: Int): String = "routes/$id/map"
    fun routeDetails(id: Int): String = "routes/$id"
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val factory = remember(context) { AppViewModelFactory(context) }
    val enterMain = { navController.navigate(AppRoutes.MAIN) }
    val requestNetwork = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            Toast.makeText(context, R.string.local_network_denied, Toast.LENGTH_LONG).show()
        }
        enterMain()
    }
    AppNavHost(navController, factory) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CINNAMON_BUN &&
            context.checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestNetwork.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
        } else {
            enterMain()
        }
    }
}

@Composable
internal fun AppNavHost(
    navController: NavHostController,
    factory: AppViewModelFactory,
    onContinueAsGuest: () -> Unit = { navController.navigate(AppRoutes.MAIN) }
) {
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route

    val onMap = currentRoute == AppRoutes.ROUTE_MAP
    val goBack: () -> Unit = { navController.popBackStack() }
    val openDetails: (Int) -> Unit = { id ->
        navController.navigate(AppRoutes.routeDetails(id)) { launchSingleTop = true }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (currentRoute == AppRoutes.HOME || currentRoute == AppRoutes.ROUTES || onMap) {
                AppBottomBar(
                    currentRoute = if (onMap) AppRoutes.ROUTES else currentRoute,
                    onTabClick = { route ->
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                popUpTo(AppRoutes.HOME) { saveState = !onMap }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = AppRoutes.AUTH_WELCOME,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {
            composable(AppRoutes.AUTH_WELCOME) {
                AuthWelcomeScreen(
                    onLogin = { navController.navigate(AppRoutes.LOGIN) },
                    onRegister = { navController.navigate(AppRoutes.REGISTER) },
                    onContinueAsGuest = onContinueAsGuest
                )
            }
            composable(AppRoutes.LOGIN) {
                LoginScreen(
                    onBack = goBack,
                    onRegister = { navController.navigate(AppRoutes.REGISTER) }
                )
            }
            composable(AppRoutes.REGISTER) {
                RegisterScreen(onBack = goBack)
            }

            navigation(startDestination = AppRoutes.HOME, route = AppRoutes.MAIN) {
                composable(AppRoutes.HOME) { destination ->
                    val owner =
                        remember(destination) { navController.getBackStackEntry(AppRoutes.MAIN) }
                    HomeRoute(
                        routesViewModel = viewModel(owner, factory = factory),
                        onRouteClick = openDetails
                    )
                }
                composable(AppRoutes.ROUTES) { destination ->
                    val owner =
                        remember(destination) { navController.getBackStackEntry(AppRoutes.MAIN) }
                    RoutesRoute(
                        routesViewModel = viewModel(owner, factory = factory),
                        filtersViewModel = viewModel(owner, factory = factory),
                        onFiltersClick = { navController.navigate(AppRoutes.FILTERS) },
                        onRouteClick = openDetails
                    )
                }
                composable(AppRoutes.FILTERS) { destination ->
                    val owner =
                        remember(destination) { navController.getBackStackEntry(AppRoutes.MAIN) }
                    FiltersRoute(
                        filtersViewModel = viewModel(owner, factory = factory),
                        routesViewModel = viewModel(owner, factory = factory),
                        onBackClick = goBack,
                        onApply = goBack
                    )
                }
                composable(
                    route = AppRoutes.ROUTE_DETAILS,
                    arguments = listOf(navArgument(AppRoutes.ROUTE_ID) { type = NavType.IntType })
                ) { destination ->
                    val id = requireNotNull(destination.arguments).getInt(AppRoutes.ROUTE_ID)
                    RouteDetailsRoute(
                        detailsViewModel = viewModel(destination) { factory.createRouteDetailsViewModel(id) },
                        onBack = goBack,
                        onOpenMap = {
                            navController.navigate(AppRoutes.routeMap(id)) { launchSingleTop = true }
                        }
                    )
                }
                composable(
                    route = AppRoutes.ROUTE_MAP,
                    arguments = listOf(navArgument(AppRoutes.ROUTE_ID) { type = NavType.IntType })
                ) { destination ->
                    val id = requireNotNull(destination.arguments).getInt(AppRoutes.ROUTE_ID)
                    val details = remember(destination) {
                        navController.getBackStackEntry(AppRoutes.routeDetails(id))
                    }
                    RouteMapRoute(
                        factory = factory,
                        detailsViewModel = viewModel(details) {
                            factory.createRouteDetailsViewModel(id)
                        },
                        onBack = goBack
                    )
                }
            }
        }
    }
}
