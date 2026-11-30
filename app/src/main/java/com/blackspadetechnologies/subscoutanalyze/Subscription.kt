package com.blackspadetechnologies.subscoutanalyze

data class Subscription(
    val name: String,
    val monthlyPriceCents: Int,
    val daysSinceLastUsed: Int,
)
