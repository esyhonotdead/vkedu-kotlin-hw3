package com.vasko.vastur.domain.repository

import com.vasko.vastur.domain.model.FilterResult

interface FiltersRepository {
    suspend fun getFilters(forceRefresh: Boolean = false): FilterResult
}
