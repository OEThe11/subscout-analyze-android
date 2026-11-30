package com.blackspadetechnologies.subscoutanalyze

object StubSubscriptionSource {
    fun getSubscriptions(): List<Subscription> = listOf(
        Subscription("Netflix", 1549, 2),
        Subscription("Spotify", 1099, 0),
        Subscription("Hulu", 999, 45),
        Subscription("Disney+", 1399, 90),
        Subscription("HBO Max", 1699, 30),
        Subscription("YouTube Premium", 1399, 1),
        Subscription("Adobe Creative Cloud", 5499, 120),
        Subscription("Planet Fitness", 1500, 60),
        Subscription("iCloud+", 299, 0),
        Subscription("New York Times", 1700, 200),
    )
}
