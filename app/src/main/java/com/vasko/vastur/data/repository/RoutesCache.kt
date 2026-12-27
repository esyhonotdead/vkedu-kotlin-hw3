package com.vasko.vastur.data.repository

import android.content.Context
import com.google.gson.Gson
import com.vasko.vastur.domain.model.Route
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface RoutesCache {
    suspend fun readRoutes(): List<Route>?
    suspend fun writeRoutes(routes: List<Route>): Boolean
    suspend fun readActiveRoute(): Route?
    suspend fun writeActiveRoute(route: Route?): Boolean
}

class SharedPreferencesRoutesCache(context: Context, preferenceName: String = DEFAULT_PREFERENCE_NAME) :
    RoutesCache {
    private val prefs =
        context.applicationContext.getSharedPreferences(preferenceName, Context.MODE_PRIVATE)
    private val gson = Gson()
    override suspend fun readRoutes(): List<Route>? = withContext(Dispatchers.IO) {
        val json = prefs.getString(KEY_ROUTES, null) ?: return@withContext null
        try {
            gson.fromJson(json, Array<Route>::class.java)?.toList()
        } catch (_: RuntimeException) {
            null
        }
    }

    override suspend fun writeRoutes(routes: List<Route>): Boolean = withContext(Dispatchers.IO) {
        prefs.edit().putString(KEY_ROUTES, gson.toJson(routes)).commit()
    }

    override suspend fun readActiveRoute(): Route? = withContext(Dispatchers.IO) {
        val json = prefs.getString(KEY_ACTIVE_ROUTE, null) ?: return@withContext null
        try {
            gson.fromJson(json, Route::class.java)
        } catch (_: RuntimeException) {
            null
        }
    }

    override suspend fun writeActiveRoute(route: Route?): Boolean = withContext(Dispatchers.IO) {
        val editor = prefs.edit()
        if (route == null) editor.remove(KEY_ACTIVE_ROUTE) else editor.putString(
            KEY_ACTIVE_ROUTE,
            gson.toJson(route)
        )
        editor.commit()
    }

    private companion object {
        const val DEFAULT_PREFERENCE_NAME = "routes_cache"
        const val KEY_ROUTES = "routes"
        const val KEY_ACTIVE_ROUTE = "active_route"
    }
}
