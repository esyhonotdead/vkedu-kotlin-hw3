package com.vasko.vastur.data.repository

import com.vasko.vastur.data.remote.MockAssetSource
import com.vasko.vastur.domain.model.Walk
import com.vasko.vastur.domain.repository.WalksRepository

class MockWalksRepository(private val source: MockAssetSource) : WalksRepository {
    override suspend fun getWalks(): List<Walk> =
        source.readList(WALKS_PATH, Array<Walk>::class.java)

    private companion object {
        const val WALKS_PATH = "mock/walks.json"
    }
}
