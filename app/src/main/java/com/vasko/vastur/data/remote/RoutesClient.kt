package com.vasko.vastur.data.remote

import com.vasko.vastur.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RoutesClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: RoutesApi = retrofit.create(RoutesApi::class.java)
}