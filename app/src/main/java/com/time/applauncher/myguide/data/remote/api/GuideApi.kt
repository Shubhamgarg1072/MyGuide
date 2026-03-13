package com.time.applauncher.myguide.data.remote.api

import com.time.applauncher.myguide.data.remote.dto.GuideDto
import retrofit2.http.GET
import retrofit2.http.Path

interface GuideApi {

    @GET("guides")
    suspend fun getGuides(): List<GuideDto>

    @GET("guides/{id}")
    suspend fun getGuideById(@Path("id") id: Int): GuideDto
}
