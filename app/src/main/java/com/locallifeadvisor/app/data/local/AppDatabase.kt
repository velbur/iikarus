package com.locallifeadvisor.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.locallifeadvisor.app.data.local.dao.DailySummaryDao
import com.locallifeadvisor.app.data.local.dao.DeviceEventDao
import com.locallifeadvisor.app.data.local.dao.InsightDao
import com.locallifeadvisor.app.data.local.entity.DailySummaryEntity
import com.locallifeadvisor.app.data.local.entity.DeviceEventEntity
import com.locallifeadvisor.app.data.local.entity.InsightEntity

@Database(
    entities = [
        DeviceEventEntity::class,
        InsightEntity::class,
        DailySummaryEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deviceEventDao(): DeviceEventDao
    abstract fun insightDao(): InsightDao
    abstract fun dailySummaryDao(): DailySummaryDao
}
