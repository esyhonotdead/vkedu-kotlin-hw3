package com.vasko.vastur.data.cache

import android.content.Context
import androidx.core.content.edit
import com.google.gson.Gson

class SharedPreferencesFilterCache(context: Context) : FilterCache {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    override fun read(): CachedFilters? = prefs.getString(KEY_FILTERS, null)
        ?.let { runCatching { gson.fromJson(it, CachedFilters::class.java) }.getOrNull() }

    override fun write(value: CachedFilters) {
        prefs.edit { putString(KEY_FILTERS, gson.toJson(value)) }
    }

    private companion object {
        const val PREFERENCE_NAME = "route_filters"
        const val KEY_FILTERS = "data"
    }
}
