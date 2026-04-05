package com.locallifeadvisor.app.data.work

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.locallifeadvisor.app.data.collector.BatteryCollector
import com.locallifeadvisor.app.data.collector.UsageStatsCollector
import com.locallifeadvisor.app.data.summary.DailySummaryBuilder
import com.locallifeadvisor.app.domain.analytics.InsightEngine
import com.locallifeadvisor.app.domain.repository.EventRepository
import com.locallifeadvisor.app.domain.repository.UserPreferencesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

@HiltWorker
class AdvisorWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val usageStatsCollector: UsageStatsCollector,
    private val batteryCollector: BatteryCollector,
    private val eventRepository: EventRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val dailySummaryBuilder: DailySummaryBuilder,
    private val insightEngine: InsightEngine,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val last = userPreferencesRepository.lastCollectedEpochMs.first()
            val now = System.currentTimeMillis()
            val from = if (last <= 0L) {
                now - 24L * 60 * 60 * 1000
            } else {
                last
            }

            if (userPreferencesRepository.usageCollectionEnabled() &&
                usageStatsCollector.isPermissionGranted()
            ) {
                eventRepository.insertEvents(usageStatsCollector.collect(from, now))
            }
            if (userPreferencesRepository.batteryCollectionEnabled()) {
                eventRepository.insertEvents(batteryCollector.collect(from, now))
            }

            dailySummaryBuilder.rebuildForLocalDay()
            insightEngine.runEvaluation()
            userPreferencesRepository.setLastCollectedEpochMs(now)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
