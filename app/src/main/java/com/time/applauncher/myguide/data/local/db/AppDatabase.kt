package com.time.applauncher.myguide.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.time.applauncher.myguide.data.local.dao.GuideDao
import com.time.applauncher.myguide.data.local.entity.GuideEntity

@Database(
    entities = [GuideEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun guideDao(): GuideDao
}
