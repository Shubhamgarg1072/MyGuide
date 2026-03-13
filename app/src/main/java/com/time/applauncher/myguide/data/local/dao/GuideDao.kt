package com.time.applauncher.myguide.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.time.applauncher.myguide.data.local.entity.GuideEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GuideDao {

    @Query("SELECT * FROM guides")
    fun getAllGuides(): Flow<List<GuideEntity>>

    @Query("SELECT * FROM guides WHERE id = :id")
    suspend fun getGuideById(id: Int): GuideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(guides: List<GuideEntity>)

    @Query("DELETE FROM guides")
    suspend fun clearAll()
}
