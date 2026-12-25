package com.blackspadetechnologies.subscoutanalyze

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SubscriptionViewModel : ViewModel() {
    private val _subscriptions = MutableStateFlow(StubSubscriptionSource.getSubscriptions())
    val subscriptions: StateFlow<List<Subscription>> = _subscriptions.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    // Keyed by subscription name so each card can look up its own verdict.
    private val _recommendations = MutableStateFlow<Map<String, Recommendation>>(emptyMap())
    val recommendations: StateFlow<Map<String, Recommendation>> = _recommendations.asStateFlow()

    private val _errorText = MutableStateFlow("")
    val errorText: StateFlow<String> = _errorText.asStateFlow()

    fun onAnalyze() {
        _isAnalyzing.value = true
        _recommendations.value = emptyMap()
        _errorText.value = ""
        val subs = _subscriptions.value

        val prompt = buildPrompt(
            subs,
            StubSubscriptionSource.monthlyIncomeCents
        )

        viewModelScope.launch {
            try {
                // Cards are filled from the complete answer, so streamed pieces are not shown.
                val result = analyze(prompt) {}

                val recs = parseRecommendations(result.text)
                Log.d("Analyze", "parsed=${recs.size} $recs")

                if (result.stopReason != "end_turn") {
                    _errorText.value = "Analysis failed: ${result.stopReason}"
                } else if (recs.isEmpty()) {
                    _errorText.value = "Analysis failed: could not read the response"
                } else {
                    _recommendations.value = recs.associateBy { it.name }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Log.d("Analyze", "network error", e)
                _errorText.value = "Analysis failed: no connection"
            } finally {
                _isAnalyzing.value = false
            }
        }
    }
}
