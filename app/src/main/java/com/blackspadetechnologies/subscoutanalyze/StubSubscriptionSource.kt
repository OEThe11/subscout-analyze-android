package com.blackspadetechnologies.subscoutanalyze

object StubSubscriptionSource {
    val monthlyIncomeCents: Int = 280_000

    fun getSubscriptions(): List<Subscription> = listOf(
        Subscription(name = "Equinox", amountCents = 21500, cadence = "monthly", monthsActive = 22, relatedActivity = "athletic apparel and supplement purchases 2-3x monthly; recurring parking charges near the gym location on weekday mornings"),
        Subscription(name = "Spotify", amountCents = 1199, cadence = "monthly", monthsActive = 38, relatedActivity = "none"),
        Subscription(name = "Netflix", amountCents = 1549, cadence = "monthly", monthsActive = 29, relatedActivity = "none")

    )
}
