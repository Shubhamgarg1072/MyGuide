package com.time.applauncher.myguide.data.mapper

import com.time.applauncher.myguide.data.local.entity.GuideEntity
import com.time.applauncher.myguide.data.remote.dto.GuideDto
import com.time.applauncher.myguide.domain.model.Guide

fun GuideDto.toEntity(): GuideEntity = GuideEntity(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl
)

fun GuideEntity.toDomain(): Guide = Guide(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl
)

fun GuideDto.toDomain(): Guide = Guide(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl
)
