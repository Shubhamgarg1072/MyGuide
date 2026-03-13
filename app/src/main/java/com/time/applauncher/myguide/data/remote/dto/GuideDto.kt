package com.time.applauncher.myguide.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GuideDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("image_url") val imageUrl: String
)
