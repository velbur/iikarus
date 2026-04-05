package com.locallifeadvisor.app.di

import android.content.Context
import androidx.room.Room
import com.locallifeadvisor.app.data.local.AppDatabase
import com.locallifeadvisor.app.data.local.dao.DailySummaryDao
import com.locallifeadvisor.app.data.local.dao.DeviceEventDao
import com.locallifeadvisor.app.data.local.dao.InsightDao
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
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "local_life_advisor.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideDeviceEventDao(db: AppDatabase): DeviceEventDao = db.deviceEventDao()

    @Provides
    fun provideInsightDao(db: AppDatabase): InsightDao = db.insightDao()

    @Provides
    fun provideDailySummaryDao(db: AppDatabase): DailySummaryDao = db.dailySummaryDao()
}
