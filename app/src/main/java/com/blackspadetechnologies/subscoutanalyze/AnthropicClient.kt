package com.blackspadetechnologies.subscoutanalyze

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

suspend fun analyze(prompt: String): String = withContext(Dispatchers.IO){
    val conn = URL("https://api.anthropic.com/v1/messages")
        .openConnection() as HttpURLConnection

    conn.requestMethod = "POST"
    conn.setRequestProperty("x-api-key", BuildConfig.ANTHROPIC_API_KEY)
    conn.setRequestProperty("anthropic-version", "2023-06-01")
    conn.setRequestProperty("content-type", "application/json")
    conn.doOutput = true

    val body = """
        {
        "model": "claude-haiku-5-5",
        "max_tokens": 500,
        "messages": [
            {"role": "user", "content": "$prompt"}
            ]
        }
     """.trimIndent()

    conn.getOutputStream().use { it.write(body.toByteArray()) }

    val code = conn.responseCode
    val stream = if (code == 200) conn.inputStream else conn.errorStream
    val text = stream.bufferedReader().use { it.readText() }

    Log.d("Analyze", "code=$code body=$text")
    text
}
