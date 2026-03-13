package com.time.applauncher.myguide.di

import android.content.Context
import androidx.room.Room
import com.time.applauncher.myguide.data.local.dao.GuideDao
import com.time.applauncher.myguide.data.local.db.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "myguide.db"
        ).build()
    }

    @Provides
    fun provideGuideDao(database: AppDatabase): GuideDao {
        return database.guideDao()
    }
}
