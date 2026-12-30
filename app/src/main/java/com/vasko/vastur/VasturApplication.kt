package com.vasko.vastur

import android.app.Application
import com.yandex.mapkit.MapKitFactory

class VasturApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.MAPKIT_API_KEY.isNotBlank()) {
            MapKitFactory.setApiKey(BuildConfig.MAPKIT_API_KEY)
            MapKitFactory.setLocale("ru_RU")
            MapKitFactory.initialize(this)
        }
    }
}

// savedStateHandle: SavedStateHandle - для чего используется
// установка точек на карте
// починить лэндскейпы на экранах маршрута и звершения маршрута