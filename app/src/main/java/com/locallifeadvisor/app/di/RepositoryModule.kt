package com.locallifeadvisor.app.di

import com.locallifeadvisor.app.data.repository.EventRepositoryImpl
import com.locallifeadvisor.app.data.repository.InsightRepositoryImpl
import com.locallifeadvisor.app.data.repository.PermissionRepositoryImpl
import com.locallifeadvisor.app.data.repository.SummaryRepositoryImpl
import com.locallifeadvisor.app.data.repository.UserPreferencesRepositoryImpl
import com.locallifeadvisor.app.domain.repository.EventRepository
import com.locallifeadvisor.app.domain.repository.InsightRepository
import com.locallifeadvisor.app.domain.repository.PermissionRepository
import com.locallifeadvisor.app.domain.repository.SummaryRepository
import com.locallifeadvisor.app.domain.repository.UserPreferencesRepository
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
    abstract fun bindEventRepository(impl: EventRepositoryImpl): EventRepository

    @Binds
    @Singleton
    abstract fun bindInsightRepository(impl: InsightRepositoryImpl): InsightRepository

    @Binds
    @Singleton
    abstract fun bindSummaryRepository(impl: SummaryRepositoryImpl): SummaryRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(impl: UserPreferencesRepositoryImpl): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindPermissionRepository(impl: PermissionRepositoryImpl): PermissionRepository
}
