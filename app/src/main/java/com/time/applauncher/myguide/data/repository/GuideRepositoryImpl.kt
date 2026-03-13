package com.time.applauncher.myguide.data.repository

import com.time.applauncher.myguide.data.local.dao.GuideDao
import com.time.applauncher.myguide.data.mapper.toDomain
import com.time.applauncher.myguide.data.mapper.toEntity
import com.time.applauncher.myguide.data.remote.api.GuideApi
import com.time.applauncher.myguide.domain.model.Guide
import com.time.applauncher.myguide.domain.repository.GuideRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GuideRepositoryImpl @Inject constructor(
    private val api: GuideApi,
    private val dao: GuideDao
) : GuideRepository {

    override fun getGuides(): Flow<List<Guide>> {
        return dao.getAllGuides().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun refreshGuides() {
        val remote = api.getGuides()
        dao.clearAll()
        dao.insertAll(remote.map { it.toEntity() })
    }

    override suspend fun getGuideById(id: Int): Guide? {
        return dao.getGuideById(id)?.toDomain()
    }
}
