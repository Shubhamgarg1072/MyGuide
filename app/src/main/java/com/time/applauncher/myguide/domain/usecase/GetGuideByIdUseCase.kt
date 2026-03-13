package com.time.applauncher.myguide.domain.usecase

import com.time.applauncher.myguide.domain.model.Guide
import com.time.applauncher.myguide.domain.repository.GuideRepository
import javax.inject.Inject

class GetGuideByIdUseCase @Inject constructor(
    private val repository: GuideRepository
) {
    suspend operator fun invoke(id: Int): Guide? = repository.getGuideById(id)
}
