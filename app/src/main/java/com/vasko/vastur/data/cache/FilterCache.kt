package com.vasko.vastur.data.cache

import com.vasko.vastur.domain.model.RouteFilter

data class CachedFilters(val items: List<RouteFilter>, val savedAtMillis: Long)

interface FilterCache {
    fun read(): CachedFilters?
    fun write(value: CachedFilters)
}
