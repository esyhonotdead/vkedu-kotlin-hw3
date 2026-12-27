package com.vasko.vastur.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RoutesClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8080/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: RoutesApi = retrofit.create(RoutesApi::class.java)
}