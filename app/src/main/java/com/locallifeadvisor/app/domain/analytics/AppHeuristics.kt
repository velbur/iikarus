package com.locallifeadvisor.app.domain.analytics

object AppHeuristics {
    val socialPackages = setOf(
        "com.instagram.android",
        "com.zhiliaoapp.musically", // TikTok
        "com.twitter.android",
        "com.facebook.katana",
        "com.facebook.orca",
        "com.snapchat.android",
        "com.reddit.frontpage",
        "org.telegram.messenger",
        "com.whatsapp",
        "com.google.android.apps.messaging",
    )

    val messengerPackages = setOf(
        "com.whatsapp",
        "org.telegram.messenger",
        "com.facebook.orca",
        "com.google.android.apps.messaging",
        "com.discord",
        "com.Slack",
        "ru.ok.android",
        "com.vkontakte.android",
    )
}
