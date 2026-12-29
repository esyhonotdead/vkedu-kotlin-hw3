package com.vasko.vastur.domain.repository

import com.vasko.vastur.domain.model.Walk

interface WalksRepository {
    suspend fun getWalks(): List<Walk>
}
