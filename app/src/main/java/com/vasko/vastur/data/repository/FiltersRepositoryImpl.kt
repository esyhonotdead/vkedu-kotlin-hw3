package com.vasko.vastur.data.repository

import com.vasko.vastur.data.cache.CachedFilters
import com.vasko.vastur.data.cache.FilterCache
import com.vasko.vastur.data.remote.RoutesApi
import com.vasko.vastur.domain.model.FilterResult
import com.vasko.vastur.domain.repository.FiltersRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class FiltersRepositoryImpl(
    private val api: RoutesApi,
    private val cache: FilterCache,
    private val now: () -> Long = System::currentTimeMillis
) : FiltersRepository {
    private companion object {
        const val FILTER_CACHE_TTL_MILLIS = 86_400_000L
    }

    override suspend fun getFilters(forceRefresh: Boolean): FilterResult {
        val cached = try {
            cache.read()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        val age = cached?.let { now() - it.savedAtMillis }
        if (!forceRefresh && cached != null && age != null && age in 0 until FILTER_CACHE_TTL_MILLIS) {
            return FilterResult(cached.items, false)
        }
        return try {
            val fresh = api.getFilters()
            try {
                cache.write(CachedFilters(fresh, now()))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // A failed cache write must not discard the fresh filters.
            }
            FilterResult(fresh, false)
        } catch (e: IOException) {
            if (cached != null) FilterResult(cached.items, true) else throw e
        } catch (e: HttpException) {
            if (cached != null) FilterResult(cached.items, true) else throw e
        }
    }
}
