package com.vasko.vastur.data.cache

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vasko.vastur.domain.model.Route
import com.vasko.vastur.domain.model.RouteMetrics
import com.vasko.vastur.domain.model.Stops
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPreferencesRoutesCacheTest {
    @Test
    fun listAndActiveRouteSurviveNewCacheInstances() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext
        val prefs = context.getSharedPreferences("routes_cache_test", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        try {
            val route = Route(
                1,
                "Route",
                "City",
                "image",
                "description",
                listOf(2),
                3,
                RouteMetrics(30, 1500),
                listOf("highlight"),
                listOf(Stops(10, "Stop", "park", "description", "image", 55.75, 37.62))
            )
            val first = SharedPreferencesRoutesCache(context, "routes_cache_test")
            assertTrue(first.writeRoutes(listOf(route)))
            assertTrue(first.writeActiveRoute(route))
            first.saveStopId(10)
            val second = SharedPreferencesRoutesCache(context, "routes_cache_test")
            assertEquals(listOf(route), second.readRoutes())
            assertEquals(route, second.readActiveRoute())
            assertEquals(10, second.currentStopId())
            assertTrue(second.writeActiveRoute(null))
            val third = SharedPreferencesRoutesCache(context, "routes_cache_test")
            assertNull(third.readActiveRoute())
            assertNull(third.currentStopId())
            assertEquals(listOf(route), third.readRoutes())
        } finally {
            prefs.edit().clear().commit()
        }
    }
}
