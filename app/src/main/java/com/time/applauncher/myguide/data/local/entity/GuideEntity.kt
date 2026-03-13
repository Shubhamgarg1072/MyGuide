package com.time.applauncher.myguide.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "guides")
data class GuideEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val imageUrl: String
)
