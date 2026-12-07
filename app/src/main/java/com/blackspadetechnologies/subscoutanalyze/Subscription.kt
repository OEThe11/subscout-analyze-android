package com.blackspadetechnologies.subscoutanalyze

data class Subscription(
    val name: String,
    val amountCents: Int,
    val cadence: String,
    val monthsActive: Int,
    val relatedActivity: String
)
