package com.vasko.vastur.presentation.navigation

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vasko.vastur.R
import com.vasko.vastur.domain.model.FilterResult
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteCriteria
import com.vasko.vastur.domain.model.RouteMetrics
import com.vasko.vastur.domain.model.search
import com.vasko.vastur.domain.repository.FiltersRepository
import com.vasko.vastur.domain.repository.RoutesRepository
import com.vasko.vastur.presentation.ui.theme.AppTheme
import com.vasko.vastur.presentation.viewmodel.AppViewModelFactory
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
        val featuredId = context.resources.getInteger(R.integer.home_featured_route_id)
        val factory = AppViewModelFactory(
            NavigationRoutes(featuredId),
            object : FiltersRepository {
                override suspend fun getFilters(forceRefresh: Boolean) =
                    FilterResult(emptyList(), false)
            }
        )
        compose.setContent {
            AppTheme {
                navController = rememberNavController()
                AppNavHost(navController, factory)
            }
        }
    }

    @Test
    fun welcome_loginAndRegistrationReturnToCaller() {
        assertRoute(AppRoutes.AUTH_WELCOME)
        tab(R.string.tab_home).assertDoesNotExist()
        text(R.string.auth_login).performScrollTo().performClick()
        assertRoute(AppRoutes.LOGIN)
        text(R.string.auth_register_action).performScrollTo().performClick()
        assertRoute(AppRoutes.REGISTER)
        text(R.string.auth_back_with_arrow).performClick()
        assertRoute(AppRoutes.LOGIN)
        text(R.string.auth_back_with_arrow).performClick()
        assertRoute(AppRoutes.AUTH_WELCOME)
        text(R.string.auth_register).performScrollTo().performClick()
        assertRoute(AppRoutes.REGISTER)
    }

    @Test
    fun guest_tabsKeepSearchAndDoNotDuplicateDestinations() {
        enterHome()
        tab(R.string.tab_home).assertIsSelected()
        tab(R.string.tab_create).assertIsNotEnabled()
        tab(R.string.tab_saved).assertIsNotEnabled()
        tab(R.string.tab_profile).assertIsNotEnabled()
        tab(R.string.tab_routes).performClick()
        assertRoute(AppRoutes.ROUTES)
        tab(R.string.tab_routes).assertIsSelected().performClick()
        compose.onNode(hasSetTextAction()).performTextInput("центр")
        tab(R.string.tab_home).performClick()
        assertRoute(AppRoutes.HOME)
        tab(R.string.tab_routes).performClick()
        compose.onNode(hasSetTextAction()).assertTextContains("центр")
        compose.runOnIdle { navController.popBackStack() }
        assertRoute(AppRoutes.HOME)
    }

    @Test
    fun filters_discardDraftOnBackAndKeepAppliedCityOnReturn() {
        enterHome()
        tab(R.string.tab_routes).performClick()
        text(R.string.filters_title).performClick()
        assertRoute(AppRoutes.FILTERS)
        tab(R.string.tab_routes).assertDoesNotExist()
        compose.onNode(hasSetTextAction()).performTextInput("Казань")
        back()
        assertRoute(AppRoutes.ROUTES)
        compose.onNodeWithText("Казань").assertDoesNotExist()
        text(R.string.filters_title).performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Москва")
        text(R.string.filters_apply).performClick()
        assertRoute(AppRoutes.ROUTES)
        compose.onNodeWithText("Москва").assertExists()
        text(R.string.filters_title).performClick()
        compose.onNode(hasSetTextAction()).assertTextContains("Москва")
        text(R.string.filters_reset).performClick()
        text(R.string.filters_apply).performClick()
        compose.onNodeWithText("Москва").assertDoesNotExist()
    }

    @Test
    fun catalog_opensSelectedRouteAndPreservesQueryOnBack() {
        enterHome()
        tab(R.string.tab_routes).performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Сердце Петербурга")
        waitForText(R.string.action_open_route)
        text(R.string.walk_badge).assertDoesNotExist()
        text(R.string.action_open_route).performClick()
        assertDetails(4)
        waitForText(R.string.route_start)
        compose.onNodeWithText("Сердце Петербурга").assertExists()
        back()
        assertRoute(AppRoutes.ROUTES)
        compose.onNode(hasSetTextAction()).assertTextContains("Сердце Петербурга")
    }

    @Test
    fun activeWalk_returnsToDetailsAndCanResume() {
        enterHome()
        tab(R.string.tab_routes).performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Сердце Петербурга")
        waitForText(R.string.action_open_route)
        text(R.string.action_open_route).performClick()
        waitForText(R.string.route_start)
        text(R.string.route_start).performClick()
        waitForText(R.string.walk_title)
        assertRoute(AppRoutes.ACTIVE_WALK)
        tab(R.string.tab_routes).assertDoesNotExist()
        back()
        text(R.string.walk_continue).performClick()
        waitForText(R.string.walk_title)
        text(R.string.walk_finish).performClick()
        text(R.string.walk_confirm).assertExists()
        text(R.string.walk_continue).performClick()
        assertRoute(AppRoutes.ACTIVE_WALK)
    }

    @Test
    fun completedWalk_showsRouteNameAndReturnsHome() {
        enterHome()
        compose.runOnIdle { navController.navigate(AppRoutes.routeDetails(4)) }
        waitForText(R.string.route_start)
        compose.runOnIdle { navController.navigate(AppRoutes.completedWalk(4)) }
        waitForText(R.string.walk_completed)
        compose.onNodeWithText(context.getString(R.string.walk_completed_name, "Сердце Петербурга"))
            .assertExists()
        tab(R.string.tab_routes).assertIsSelected()
        text(R.string.walk_return_home).performClick()
        assertRoute(AppRoutes.HOME)
    }

    @Test
    fun map_opensFromDetailsWithSameIdAndReturns() {
        enterHome()
        tab(R.string.tab_routes).performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Сердце Петербурга")
        waitForText(R.string.action_open_route)
        text(R.string.action_open_route).performClick()
        waitForText(R.string.route_open_map)
        text(R.string.route_open_map).performClick()
        assertRoute(AppRoutes.ROUTE_MAP)
        compose.runOnIdle {
            assertEquals(4, navController.currentBackStackEntry?.arguments?.getInt(AppRoutes.ROUTE_ID))
        }
        text(R.string.map_title).assertExists()
        tab(R.string.tab_routes).assertIsSelected()
        back()
        assertDetails(4)
    }

    @Test
    fun home_routePostOpensDetailsAndReturnsToFeed() {
        enterHome()
        compose.onAllNodes(hasScrollToIndexAction())[0]
            .performScrollToNode(hasText(context.getString(R.string.home_open_route)))
        text(R.string.home_open_route).performClick()
        assertDetails(context.resources.getInteger(R.integer.home_featured_route_id))
        back()
        assertRoute(AppRoutes.HOME)
        tab(R.string.tab_home).assertIsSelected()
    }

    private fun enterHome() {
        text(R.string.auth_continue_guest).performScrollTo().performClick()
        assertRoute(AppRoutes.HOME)
    }

    private fun text(id: Int) = compose.onNodeWithText(context.getString(id))

    private fun tab(id: Int) = compose.onNodeWithContentDescription(context.getString(id))

    private fun back() {
        compose.onNodeWithContentDescription(context.getString(R.string.action_back)).performClick()
    }

    private fun waitForText(id: Int) {
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithText(context.getString(id)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun assertDetails(id: Int) {
        assertRoute(AppRoutes.ROUTE_DETAILS)
        tab(R.string.tab_routes).assertDoesNotExist()
        compose.runOnIdle {
            assertEquals(
                id,
                navController.currentBackStackEntry?.arguments?.getInt(AppRoutes.ROUTE_ID)
            )
        }
    }

    private fun assertRoute(expected: String) {
        compose.runOnIdle {
            assertEquals(expected, navController.currentDestination?.route)
        }
    }
}

private class NavigationRoutes(featuredId: Int) : RoutesRepository {
    private val featured = Route(
        id = featuredId,
        name = "Центр Москвы",
        city = "Москва",
        imageUrl = "",
        description = "",
        categoryIds = emptyList(),
        transportTypeId = 6,
        metrics = RouteMetrics(45, 2400),
        highlights = emptyList(),
        stops = emptyList()
    )

    override suspend fun getRoutes() = listOf(
        featured,
        featured.copy(id = 4, name = "Сердце Петербурга", city = "Санкт-Петербург")
    )

    override suspend fun getActiveRoute(): Route? = null
    override suspend fun currentStopId(): Int? = null
    override suspend fun saveStopId(id: Int) = Unit
    override suspend fun setActiveRoute(route: Route?) = Unit
    override suspend fun getRoutesByCity(city: String) = getRoutes().search(RouteCriteria(city))
    override suspend fun getRoutesByFilter(city: String?, name: String?, tag: List<String>?) =
        getRoutes().search(RouteCriteria(city.orEmpty()), name.orEmpty())
}
