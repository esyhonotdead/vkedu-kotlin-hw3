package com.vasko.vastur.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.vasko.vastur.data.cache.SharedPreferencesFilterCache
import com.vasko.vastur.data.cache.SharedPreferencesRoutesCache
import com.vasko.vastur.data.map.YandexWalkingRouter
import com.vasko.vastur.data.remote.RoutesClient
import com.vasko.vastur.data.repository.FiltersRepositoryImpl
import com.vasko.vastur.data.repository.RoutesRepositoryImpl
import com.vasko.vastur.domain.model.Stops
import com.vasko.vastur.domain.repository.FiltersRepository
import com.vasko.vastur.domain.repository.RoutesRepository

class AppViewModelFactory(
    private val routesRepository: RoutesRepository,
    private val filtersRepository: FiltersRepository
) : ViewModelProvider.Factory {
    constructor(context: Context) : this(
        RoutesRepositoryImpl(RoutesClient.api, SharedPreferencesRoutesCache(context)),
        FiltersRepositoryImpl(RoutesClient.api, SharedPreferencesFilterCache(context))
    )

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T =
        when (modelClass) {
            ActiveWalkViewModel::class.java -> ActiveWalkViewModel(YandexWalkingRouter())
            RoutesViewModel::class.java -> RoutesViewModel(
                routesRepository,
                extras.createSavedStateHandle()
            )

            FiltersViewModel::class.java -> FiltersViewModel(filtersRepository)
            else -> throw IllegalArgumentException("Unknown ViewModel: $modelClass")
        } as T

    fun createRouteMapViewModel(stops: List<Stops>) = RouteMapViewModel(stops, YandexWalkingRouter())

    fun createRouteDetailsViewModel(routeId: Int) = RouteDetailsViewModel(
        routeId = routeId,
        routesRepository = routesRepository,
        filtersRepository = filtersRepository
    )
}
