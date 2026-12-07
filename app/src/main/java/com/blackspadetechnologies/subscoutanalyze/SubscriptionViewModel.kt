package com.blackspadetechnologies.subscoutanalyze

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SubscriptionViewModel : ViewModel() {
    private val _subscriptions = MutableStateFlow(StubSubscriptionSource.getSubscriptions())
    val subscriptions: StateFlow<List<Subscription>> = _subscriptions.asStateFlow()

    private val _analysisText = MutableStateFlow("")
    val analysisText: StateFlow<String> = _analysisText.asStateFlow()



    fun onAnalyze() {
       _analysisText.value = ""
       val subs = _subscriptions.value

       val listText = subs.joinToString(separator = "\n") { sub ->
           "- ${sub.name}: \$${"%.2f".format(sub.monthlyPriceCents / 100.0)}/month"
       }

       val prompt = buildString {
           appendLine("say KEEP, CUT, or ASK with one reason")
           append(listText)
       }

       viewModelScope.launch {
           analyze(prompt){piece ->
               _analysisText.value += piece
           }

       }
    }
}
