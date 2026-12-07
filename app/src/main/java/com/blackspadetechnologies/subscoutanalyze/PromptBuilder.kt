package com.blackspadetechnologies.subscoutanalyze

import androidx.compose.material3.OutlinedIconButton
import org.json.JSONArray
import org.json.JSONObject

fun buildPrompt(subscriptions: List<Subscription>, monthlyIncomeCents: Int): String{

    val array = JSONArray()
    for (sub in subscriptions){
        val obj = JSONObject()
        obj.put("name", sub.name)
        obj.put("amount", sub.amountCents / 100.0)
        obj.put("cadence", sub.cadence)
        obj.put("months_active", sub.monthsActive)
        obj.put("related_activity", sub.relatedActivity)
        array.put(obj)
    }

    val subscriptionsJson = array.toString(2)

    val incomeDollars = monthlyIncomeCents / 100

    return """You are analyzing someone's recurring subscriptions from their bank transaction data.

You have: the charge amount, billing cadence, how long they have been paying, and any
related transaction activity that might indicate whether the subscription is being used.
You do NOT have direct usage data. Do not pretend to know how often something is used.

Their monthly income is approximately ${'$'}$incomeDollars.

Subscriptions:
$subscriptionsJson

For each subscription, decide KEEP, CUT, or ASK using these rules:

CUT — the evidence is clear: obvious redundancy with another service on this list, OR
related activity indicates it is not being used, OR the cost is disproportionate to
their income with nothing indicating value.

KEEP — the evidence is clear the other way: related activity supports usage, OR long
tenure at a low cost, OR no redundancy and a reasonable cost relative to income.

ASK — use this ONLY when BOTH are true: the cost is significant enough to matter, AND
the transaction data genuinely points neither way. Do not use ASK to avoid a decision
on cheap subscriptions.

IMPORTANT — absence of related activity is NOT always evidence of non-use. Some
subscription categories produce no transactions when used at all: learning and skill
development (courses, language apps, tutorials), meditation and wellness apps, online
gaming access services, and streaming. For these, no related spend is uninformative
rather than negative. If such a subscription costs enough to matter and there is no
signal in either direction, that is exactly the ASK case — ask the user whether they
are still using it, rather than concluding they are not.

SEASONAL USE — some subscriptions are used in cycles rather than continuously. A dormant
period is not evidence of abandonment when the related activity shows a repeating seasonal
pattern (winter sports, a sport's season, annual tax filing, holiday-specific services).
Before treating inactivity as non-use, check whether the activity clusters in a recurring
window. If it does, that is seasonal use, not abandonment.

Do not use ASK for an entire group of redundant services. If you identify redundancy,
you must decide which specific ones to CUT. Use tenure, cost, and recency as tiebreakers.

Respond with ONLY valid JSON in this exact format:
{
  "recommendations": [
      {"name": "...", "decision": "KEEP" or "CUT" or "ASK", "reason": "one sentence"}
  ]
}"""

}