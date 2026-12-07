package com.blackspadetechnologies.subscoutanalyze

import org.json.JSONException
import org.json.JSONObject


data class Recommendation(val name: String, val decision: String, val reason: String)

fun parseRecommendations(raw: String): List<Recommendation>{

    val start = raw.indexOf('{')
    val end = raw.lastIndexOf('}')
    if (start == -1 || end <= start) return emptyList()
    val json = raw.substring(start, end + 1)

    return try {
        val obj = JSONObject(json)
        val array = obj.getJSONArray("recommendations")
        val result = mutableListOf<Recommendation>()
        for (i in 0 until array.length()){
            val item = array.getJSONObject(i)
            result.add(
                Recommendation(
                    name = item.getString("name"),
                    decision = item.getString("decision"),
                    reason = item.getString("reason")
                )
            )
        }
        result
    } catch (e: JSONException){
        emptyList()
    }

}