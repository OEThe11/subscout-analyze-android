package com.blackspadetechnologies.subscoutanalyze

import org.junit.Assert.assertEquals
import org.junit.Test

class RecommendationParserTest {
    @Test
    fun validJson_returnsList() {
        val raw =
            """{"recommendations": [{"name": "Netflix", "decision": "CUT", "reason": "unused"}]}"""
        val expected = listOf(Recommendation("Netflix", "CUT", "unused"))
        assertEquals(expected, parseRecommendations(raw))
    }

    @Test
    fun brokenJson_returnEmpty(){
        val raw = """{"recommendations": [{"name": "Netflix", "decision": "CUT, "reason": "unused"}]}"""
        val expected = emptyList<Recommendation>()
        assertEquals(expected, parseRecommendations(raw))
    }

    @Test
    fun missingKey_returnEmpty(){
        val raw = """{"subscriptions": []}"""
        val expected = emptyList<Recommendation>()
        assertEquals(expected, parseRecommendations(raw))
    }

    @Test
    fun fencedJson_returnsList(){
        val raw = """```json
            {"recommendations": [{"name": "Netflix", "decision": "CUT", "reason": "unused"}]}
            ```"""
        val expected = listOf(Recommendation("Netflix", "CUT", "unused"))
        assertEquals(expected, parseRecommendations(raw))
    }

}