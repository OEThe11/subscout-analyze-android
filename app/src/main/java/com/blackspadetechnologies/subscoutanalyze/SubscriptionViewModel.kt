package com.blackspadetechnologies.subscoutanalyze

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SubscriptionViewModel : ViewModel() {
    private val _subscriptions =
        MutableStateFlow(StubSubscriptionSource.getSubscriptions())
    val subscriptions: StateFlow<List<Subscription>> = _subscriptions.asStateFlow()

    fun onAnalyze() {
       viewModelScope.launch {
           analyze("For each of Netflix, Spotify, and Hulu say KEEP, CUT, or ASK with one reason")
       }
    }
}
