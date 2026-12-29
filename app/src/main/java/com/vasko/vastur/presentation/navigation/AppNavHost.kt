package com.vasko.vastur.presentation.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.vasko.vastur.R
import com.vasko.vastur.presentation.screens.ActiveWalkRoute
import com.vasko.vastur.presentation.screens.AuthWelcomeScreen
import com.vasko.vastur.presentation.screens.FiltersRoute
import com.vasko.vastur.presentation.screens.HomeRoute
import com.vasko.vastur.presentation.screens.LoginScreen
import com.vasko.vastur.presentation.screens.RegisterScreen
import com.vasko.vastur.presentation.screens.RouteDetailsRoute
import com.vasko.vastur.presentation.screens.RouteMapRoute
import com.vasko.vastur.presentation.screens.RoutesRoute
import com.vasko.vastur.presentation.screens.WalkCompletedRoute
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
    const val ACTIVE_WALK = "routes/{$ROUTE_ID}/walk"
    const val COMPLETED_WALK = "routes/{$ROUTE_ID}/completed"

    fun completedWalk(id: Int): String = "routes/$id/completed"
    fun activeWalk(id: Int): String = "routes/$id/walk"
    fun routeMap(id: Int): String = "routes/$id/map"
    fun routeDetails(id: Int): String = "routes/$id"
}

private const val SCREEN_DURATION_MS = 240
private const val FADE_DURATION_MS = 160
private const val SLIDE_FRACTION = 0.1f

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean {
    val from = initialState.destination.route
    val to = targetState.destination.route
    return (from == AppRoutes.HOME && to == AppRoutes.ROUTES) ||
        (from == AppRoutes.ROUTES && to == AppRoutes.HOME)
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

    val showRouteTabs = currentRoute == AppRoutes.ROUTE_MAP || currentRoute == AppRoutes.COMPLETED_WALK
    val showBottomBar = currentRoute == AppRoutes.HOME || currentRoute == AppRoutes.ROUTES || showRouteTabs
    val goBack: () -> Unit = { navController.popBackStack() }
    val openDetails: (Int) -> Unit = { id ->
        navController.navigate(AppRoutes.routeDetails(id)) { launchSingleTop = true }
    }

    val openWalk: (Int) -> Unit = { id ->
        navController.navigate(AppRoutes.activeWalk(id)) { launchSingleTop = true }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            val bottomInset = WindowInsets.navigationBars.getBottom(LocalDensity.current)
            AnimatedVisibility(
                visible = showBottomBar,
                enter = expandVertically(tween(SCREEN_DURATION_MS), expandFrom = Alignment.Top) {
                    bottomInset
                } + fadeIn(tween(FADE_DURATION_MS)),
                exit = shrinkVertically(tween(SCREEN_DURATION_MS), shrinkTowards = Alignment.Top) {
                    bottomInset
                } + fadeOut(tween(FADE_DURATION_MS))
            ) {
                AppBottomBar(
                    currentRoute = if (showRouteTabs) AppRoutes.ROUTES else currentRoute,
                    onTabClick = { route ->
                        if (showBottomBar && route != currentRoute) {
                            navController.navigate(route) {
                                popUpTo(AppRoutes.HOME) { saveState = !showRouteTabs }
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
                .consumeWindowInsets(padding),
            enterTransition = {
                val fade = fadeIn(tween(FADE_DURATION_MS))
                when {
                    isTabSwitch() -> fade
                    targetState.destination.route == AppRoutes.COMPLETED_WALK ->
                        fade + scaleIn(tween(SCREEN_DURATION_MS), initialScale = 0.96f)
                    else -> fade + slideInHorizontally(tween(SCREEN_DURATION_MS)) {
                        (it * SLIDE_FRACTION).toInt()
                    }
                }
            },
            exitTransition = { fadeOut(tween(FADE_DURATION_MS)) },
            popEnterTransition = { fadeIn(tween(FADE_DURATION_MS)) },
            popExitTransition = {
                val fade = fadeOut(tween(FADE_DURATION_MS))
                if (isTabSwitch()) fade else fade + slideOutHorizontally(tween(SCREEN_DURATION_MS)) {
                    (it * SLIDE_FRACTION).toInt()
                }
            }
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
                        onStarted = { if (navController.currentBackStackEntry == destination) openWalk(id) },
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
                        onStarted = { if (navController.currentBackStackEntry == destination) openWalk(id) },
                        factory = factory,
                        detailsViewModel = viewModel(details) {
                            factory.createRouteDetailsViewModel(id)
                        },
                        onBack = goBack
                    )
                }
                composable(
                    route = AppRoutes.ACTIVE_WALK,
                    arguments = listOf(navArgument(AppRoutes.ROUTE_ID) { type = NavType.IntType })
                ) { destination ->
                    val id = requireNotNull(destination.arguments).getInt(AppRoutes.ROUTE_ID)
                    val details = remember(destination) {
                        navController.getBackStackEntry(AppRoutes.routeDetails(id))
                    }
                    ActiveWalkRoute(
                        model = viewModel(factory = factory),
                        details = viewModel(details) { factory.createRouteDetailsViewModel(id) },
                        onBack = goBack,
                        onFinish = { navController.popBackStack(AppRoutes.routeDetails(id), false) },
                        onComplete = {
                            if (navController.currentBackStackEntry == destination) {
                                navController.navigate(AppRoutes.completedWalk(id)) {
                                    popUpTo(AppRoutes.routeDetails(id)) { inclusive = false }
                                }
                            }
                        }
                    )
                }
                composable(
                    route = AppRoutes.COMPLETED_WALK,
                    arguments = listOf(navArgument(AppRoutes.ROUTE_ID) { type = NavType.IntType })
                ) { destination ->
                    val id = requireNotNull(destination.arguments).getInt(AppRoutes.ROUTE_ID)
                    val details = remember(destination) {
                        navController.getBackStackEntry(AppRoutes.routeDetails(id))
                    }
                    WalkCompletedRoute(
                        details = viewModel(details) { factory.createRouteDetailsViewModel(id) },
                        onHome = { navController.popBackStack(AppRoutes.HOME, false) }
                    )
                }
            }
        }
    }
}
