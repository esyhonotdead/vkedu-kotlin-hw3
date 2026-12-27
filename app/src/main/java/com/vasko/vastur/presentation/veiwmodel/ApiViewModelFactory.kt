package com.vasko.vastur.presentation.veiwmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vasko.vastur.data.remote.DataSourceConfig
import com.vasko.vastur.data.remote.MockAssetSource
import com.vasko.vastur.data.remote.MockRoutesApi
import com.vasko.vastur.data.remote.RoutesClient
import com.vasko.vastur.data.repository.FiltersRepository
import com.vasko.vastur.data.repository.MockWalksRepository
import com.vasko.vastur.data.repository.NoFilterCache
import com.vasko.vastur.data.repository.RoutesRepositoryImpl
import com.vasko.vastur.data.repository.SharedPreferencesFilterCache
import com.vasko.vastur.data.repository.SharedPreferencesRoutesCache

class ApiViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext
    private val mockSource = MockAssetSource(appContext)

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        RoutesViewModel::class.java -> RoutesViewModel(createRoutesRepository())
        FiltersViewModel::class.java -> FiltersViewModel(createFiltersRepository())
        WalksViewModel::class.java -> WalksViewModel(MockWalksRepository(mockSource))
        else -> throw IllegalArgumentException("Unknown ViewModel: $modelClass")
    } as T

    private fun createRoutesRepository(): RoutesRepositoryImpl =
        if (DataSourceConfig.USE_MOCKS) {
            RoutesRepositoryImpl(
                MockRoutesApi(mockSource),
                SharedPreferencesRoutesCache(appContext, MOCK_ROUTES_CACHE)
            )
        } else {
            RoutesRepositoryImpl(RoutesClient.api, SharedPreferencesRoutesCache(appContext))
        }

    private fun createFiltersRepository(): FiltersRepository =
        if (DataSourceConfig.USE_MOCKS) {
            FiltersRepository(MockRoutesApi(mockSource), NoFilterCache)
        } else {
            FiltersRepository(RoutesClient.api, SharedPreferencesFilterCache(appContext))
        }

    private companion object {
        const val MOCK_ROUTES_CACHE = "routes_cache_mock"
    }
}
