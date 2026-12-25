package com.blackspadetechnologies.subscoutanalyze

object StubSubscriptionSource {
    val monthlyIncomeCents: Int = 420_000

    fun getSubscriptions(): List<Subscription> = listOf(
        Subscription(name = "Netflix", amountCents = 1549, cadence = "monthly", monthsActive = 26, relatedActivity = "none"),
        Subscription(name = "Hulu", amountCents = 1799, cadence = "monthly", monthsActive = 14, relatedActivity = "none"),
        Subscription(name = "Max", amountCents = 1699, cadence = "monthly", monthsActive = 8, relatedActivity = "none"),
        Subscription(name = "Spotify", amountCents = 1199, cadence = "monthly", monthsActive = 41, relatedActivity = "none")
    )
}
