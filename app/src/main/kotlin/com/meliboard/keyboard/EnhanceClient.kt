package com.meliboard.keyboard

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Talks to the Meliboard FastAPI backend (see /backend in the repo root).
 * Backend URL and optional auth token are read from MeliboardPrefs so they
 * can be changed from SettingsActivity without a rebuild.
 */
object EnhanceClient {

    suspend fun enhance(context: Context, text: String, mode: String): String =
        withContext(Dispatchers.IO) {
            val baseUrl = MeliboardPrefs.getBackendUrl(context).trimEnd('/')
            val token = MeliboardPrefs.getApiToken(context)

            val connection = URL("$baseUrl/enhance").openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.connectTimeout = 10_000
                connection.readTimeout = 20_000
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                if (token.isNotBlank()) {
                    connection.setRequestProperty("Authorization", "Bearer $token")
                }

                val body = JSONObject().apply {
                    put("text", text)
                    put("mode", mode)
                }
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val responseBody = stream?.bufferedReader()?.use { it.readText() } ?: ""

                if (code !in 200..299) {
                    val detail = runCatching { JSONObject(responseBody).optString("detail") }.getOrNull()
                    throw IOException("Server returned $code${if (!detail.isNullOrBlank()) ": $detail" else ""}")
                }

                JSONObject(responseBody).getString("result")
            } finally {
                connection.disconnect()
            }
        }
}
