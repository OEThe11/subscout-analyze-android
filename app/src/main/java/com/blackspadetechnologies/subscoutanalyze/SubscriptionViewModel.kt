package com.blackspadetechnologies.subscoutanalyze

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SubscriptionViewModel : ViewModel() {
    private val _subscriptions =
        MutableStateFlow(StubSubscriptionSource.getSubscriptions())
    val subscriptions: StateFlow<List<Subscription>> = _subscriptions.asStateFlow()

    fun onAnalyze() {
        // TODO: call analyze() and surface results
    }
}
