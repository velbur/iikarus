package com.locallifeadvisor.app.di

import com.locallifeadvisor.app.domain.analytics.InsightRule
import com.locallifeadvisor.app.domain.analytics.rules.BatteryDrainRule
import com.locallifeadvisor.app.domain.analytics.rules.LateNightSocialRule
import com.locallifeadvisor.app.domain.analytics.rules.MessengerSwitchingRule
import com.locallifeadvisor.app.domain.analytics.rules.NightScreenTimeRule
import com.locallifeadvisor.app.domain.analytics.rules.NoisyNotificationAppRule
import com.locallifeadvisor.app.domain.analytics.rules.ThermalStressRule
import com.locallifeadvisor.app.domain.analytics.rules.TopHeavyUsageRule
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AnalyticsModule {
    @Provides
    @Singleton
    fun provideInsightRules(
        lateNightSocialRule: LateNightSocialRule,
        messengerSwitchingRule: MessengerSwitchingRule,
        noisyNotificationAppRule: NoisyNotificationAppRule,
        topHeavyUsageRule: TopHeavyUsageRule,
        nightScreenTimeRule: NightScreenTimeRule,
        batteryDrainRule: BatteryDrainRule,
        thermalStressRule: ThermalStressRule,
    ): Set<InsightRule> = setOf(
        lateNightSocialRule,
        messengerSwitchingRule,
        noisyNotificationAppRule,
        topHeavyUsageRule,
        nightScreenTimeRule,
        batteryDrainRule,
        thermalStressRule,
    )
}
