package com.vasko.vastur.presentation.veiwmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vasko.vastur.data.remote.RoutesClient
import com.vasko.vastur.data.repository.FiltersRepository
import com.vasko.vastur.data.repository.RoutesRepositoryImpl
import com.vasko.vastur.data.repository.SharedPreferencesFilterCache
import com.vasko.vastur.data.repository.SharedPreferencesRoutesCache

class ApiViewModelFactory(context: Context) : ViewModelProvider.Factory {
    private val appContext = context.applicationContext

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        RoutesViewModel::class.java -> RoutesViewModel(
            RoutesRepositoryImpl(
                RoutesClient.api,
                SharedPreferencesRoutesCache(appContext)
            )
        )

        FiltersViewModel::class.java -> FiltersViewModel(
            FiltersRepository(
                RoutesClient.api,
                SharedPreferencesFilterCache(appContext)
            )
        )

        else -> throw IllegalArgumentException("Unknown ViewModel: $modelClass")
    } as T
}