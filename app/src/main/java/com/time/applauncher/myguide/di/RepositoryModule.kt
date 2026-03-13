package com.time.applauncher.myguide.di

import com.time.applauncher.myguide.data.repository.GuideRepositoryImpl
import com.time.applauncher.myguide.domain.repository.GuideRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindGuideRepository(impl: GuideRepositoryImpl): GuideRepository
}
