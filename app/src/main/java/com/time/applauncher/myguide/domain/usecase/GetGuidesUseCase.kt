package com.time.applauncher.myguide.domain.usecase

import com.time.applauncher.myguide.domain.model.Guide
import com.time.applauncher.myguide.domain.repository.GuideRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetGuidesUseCase @Inject constructor(
    private val repository: GuideRepository
) {
    operator fun invoke(): Flow<List<Guide>> = repository.getGuides()
}
