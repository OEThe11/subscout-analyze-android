package com.blackspadetechnologies.subscoutanalyze

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

data class AnalyzeResult(val text: String, val stopReason: String)

suspend fun analyze(prompt: String, onPiece: (String) -> Unit): AnalyzeResult = withContext(Dispatchers.IO){
    val conn = URL("https://api.anthropic.com/v1/messages")
        .openConnection() as HttpURLConnection

    conn.requestMethod = "POST"
    conn.setRequestProperty("x-api-key", BuildConfig.ANTHROPIC_API_KEY)
    conn.setRequestProperty("anthropic-version", "2023-06-01")
    conn.setRequestProperty("content-type", "application/json")
    conn.doOutput = true

    val message = JSONObject()
    message.put("role", "user")
    message.put("content", prompt)

    val messages = JSONArray()
    messages.put(message)

    val request = JSONObject()
    request.put("model", "claude-haiku-5-5")
    request.put("max_tokens", 2000)
    request.put("stream", true)
    request.put("messages", messages)

    val body = request.toString()

    conn.getOutputStream().use { it.write(body.toByteArray()) }

    val code = conn.responseCode
    if(code != 200){
        val error = conn.errorStream.bufferedReader().use { it.readText() }
        Log.d("Analyze", "code=$code error=$error")
        return@withContext AnalyzeResult("", "error")
    }

    val answer = StringBuilder()

    var stopReason = ""

    conn.getInputStream().bufferedReader().useLines { lines ->
        lines.forEach { line ->
            if (line.startsWith("data: ")){
                val event = JSONObject(line.removePrefix("data: "))
                if (event.getString("type") == "content_block_delta"){
                    val delta = event.getJSONObject("delta")
                    if (delta.getString("type") == "text_delta"){
                        val piece = delta.getString("text")
                        answer.append(piece)
                        onPiece(piece)
                        Log.d("Analyze", "piece=$piece")
                    }
                }
                else if (event.getString("type") == "message_delta") {
                   stopReason = event.getJSONObject("delta").getString("stop_reason")
                    Log.d("Analyze", "stop=$stopReason")
                }
            }
        }
    }

    Log.d("Analyze", "full=$answer")
    AnalyzeResult(answer.toString(), stopReason)
}
