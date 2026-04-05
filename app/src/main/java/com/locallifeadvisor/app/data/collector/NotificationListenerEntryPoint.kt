package com.locallifeadvisor.app.data.collector

import com.locallifeadvisor.app.di.ApplicationScope
import com.locallifeadvisor.app.domain.repository.EventRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope

@EntryPoint
@InstallIn(SingletonComponent::class)
interface NotificationListenerEntryPoint {
    fun eventRepository(): EventRepository

    @ApplicationScope
    fun applicationScope(): CoroutineScope
}
