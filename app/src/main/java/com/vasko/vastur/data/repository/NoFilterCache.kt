package com.vasko.vastur.data.repository

object NoFilterCache : FilterCache {
    override fun read(): CachedFilters? = null

    override fun write(value: CachedFilters) = Unit
}
