package com.locallifeadvisor.app.presentation.navigation

object Routes {
    const val Onboarding = "onboarding"
    const val Permissions = "permissions"
    const val Home = "home"
    const val InsightDetail = "insight/{id}"
    const val Timeline = "timeline"
    const val Settings = "settings"
    const val Privacy = "privacy"

    fun insightDetail(id: Long) = "insight/$id"
}
