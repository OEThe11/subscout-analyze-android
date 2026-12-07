package com.blackspadetechnologies.subscoutanalyze

import android.util.Log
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

        val prompt = buildPrompt(
            subs,
            StubSubscriptionSource.monthlyIncomeCents
        )

       viewModelScope.launch {
           val result = analyze(prompt){piece ->
               _analysisText.value += piece
           }

           val recs = parseRecommendations(result.text)
           Log.d("Analyze", "parsed=${recs.size} $recs")

           if (result.stopReason != "end_turn"){
               _analysisText.value = "\n\nAnalysis failed: ${result.stopReason}"
           }

       }
    }
}
