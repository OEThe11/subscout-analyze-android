package com.blackspadetechnologies.subscoutanalyze

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

data class AnalyzeResult(val text: String, val stopReason: String)

suspend fun analyze(prompt: String, onPiece: (String) -> Unit): AnalyzeResult = withContext(Dispatchers.IO){
    val conn = URL("https://subscout-proxy.upa-worker.workers.dev/")
        .openConnection() as HttpURLConnection

    conn.requestMethod = "POST"
    conn.setRequestProperty("content-type", "application/json")
    conn.doOutput = true
    conn.connectTimeout = 10_000
    conn.readTimeout = 60_000


    val request = JSONObject()
    request.put("prompt", prompt)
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
