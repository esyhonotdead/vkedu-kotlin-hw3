package com.vasko.vastur.data.remote

import android.content.Context
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

class MockAssetSource(context: Context) {
    private val assets = context.applicationContext.assets
    private val gson = Gson()

    suspend fun <T> readList(path: String, type: Class<Array<T>>): List<T> {
        delay(RESPONSE_DELAY_MILLIS)
        return withContext(Dispatchers.IO) {
            assets.open(path).bufferedReader().use { reader ->
                gson.fromJson(reader, type)?.toList().orEmpty()
            }
        }
    }

    private companion object {
        const val RESPONSE_DELAY_MILLIS = 2_000L
    }
}
