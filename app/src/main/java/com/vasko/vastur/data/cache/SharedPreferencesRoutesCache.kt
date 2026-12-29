package com.vasko.vastur.data.cache

import android.content.Context
import com.google.gson.Gson
import com.vasko.vastur.domain.model.Route
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SharedPreferencesRoutesCache(
    context: Context,
    preferenceName: String = DEFAULT_PREFERENCE_NAME
) :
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

    override suspend fun currentStopId(): Int? = prefs.getString(KEY_STOP, null)?.toIntOrNull()

    override suspend fun saveStopId(id: Int) = withContext(Dispatchers.IO) {
        check(prefs.edit().putString(KEY_STOP, id.toString()).commit())
    }

    override suspend fun writeActiveRoute(route: Route?): Boolean = withContext(Dispatchers.IO) {
        val editor = prefs.edit().remove(KEY_STOP)
        if (route == null) editor.remove(KEY_ACTIVE_ROUTE) else editor.putString(
            KEY_ACTIVE_ROUTE,
            gson.toJson(route)
        )
        editor.commit()
    }

    private companion object {
        const val DEFAULT_PREFERENCE_NAME = "routes_cache"
        const val KEY_ROUTES = "routes"
        const val KEY_STOP = "active_stop_id"
        const val KEY_ACTIVE_ROUTE = "active_route"
    }
}
