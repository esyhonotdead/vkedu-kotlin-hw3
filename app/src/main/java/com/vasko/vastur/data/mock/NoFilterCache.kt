package com.vasko.vastur.data.mock

import com.vasko.vastur.data.repository.CachedFilters
import com.vasko.vastur.data.repository.FilterCache

object NoFilterCache : FilterCache {
    override fun read(): CachedFilters? = null

    override fun write(value: CachedFilters) = Unit
}
