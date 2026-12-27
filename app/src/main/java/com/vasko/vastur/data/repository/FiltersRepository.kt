package com.vasko.vastur.data.repository

import android.content.Context
import com.google.gson.Gson
import com.vasko.vastur.data.remote.RoutesApi
import com.vasko.vastur.domain.model.RouteFilter
import retrofit2.HttpException
import java.io.IOException

data class CachedFilters(val items: List<RouteFilter>, val savedAtMillis: Long)
data class FilterResult(val filters: List<RouteFilter>, val isStale: Boolean)

interface FilterCache {
    fun read(): CachedFilters?;
    fun write(value: CachedFilters)
}

class SharedPreferencesFilterCache(context: Context) : FilterCache {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    override fun read(): CachedFilters? = prefs.getString(KEY_FILTERS, null)
        ?.let { runCatching { gson.fromJson(it, CachedFilters::class.java) }.getOrNull() }

    override fun write(value: CachedFilters) {
        prefs.edit().putString(KEY_FILTERS, gson.toJson(value)).apply()
    }

    private companion object {
        const val PREFERENCE_NAME = "route_filters"
        const val KEY_FILTERS = "data"
    }
}

class FiltersRepository(
    private val api: RoutesApi,
    private val cache: FilterCache,
    private val now: () -> Long = System::currentTimeMillis
) {
    private companion object {
        const val FILTER_CACHE_TTL_MILLIS = 86_400_000L
    }

    suspend fun getFilters(forceRefresh: Boolean = false): FilterResult {
        val cached = cache.read()
        val age = cached?.let { now() - it.savedAtMillis }
        if (!forceRefresh && cached != null && age != null && age in 0 until FILTER_CACHE_TTL_MILLIS) return FilterResult(
            cached.items,
            false
        )
        return try {
            val fresh = api.getFilters()
            cache.write(CachedFilters(fresh, now()))
            FilterResult(fresh, false)
        } catch (e: IOException) {
            if (cached != null) FilterResult(cached.items, true) else throw e
        } catch (e: HttpException) {
            if (cached != null) FilterResult(cached.items, true) else throw e

        }
    }
}
