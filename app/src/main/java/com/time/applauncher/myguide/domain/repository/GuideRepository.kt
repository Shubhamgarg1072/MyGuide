package com.time.applauncher.myguide.domain.repository

import com.time.applauncher.myguide.domain.model.Guide
import kotlinx.coroutines.flow.Flow

interface GuideRepository {
    fun getGuides(): Flow<List<Guide>>
    suspend fun refreshGuides()
    suspend fun getGuideById(id: Int): Guide?
}
