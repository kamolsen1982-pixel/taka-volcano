package com.example.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class SupabaseException(
    message: String,
    val httpCode: Int = 0,
    val errorCode: String = ""
) : Exception(message)

class SessionExpiredException(message: String) : Exception(message)

/**
 * Lightweight PostgREST RPC client for Supabase using built-in Android HttpURLConnection + org.json.
 * Uses the Supabase publishable key strictly via the `apikey` header (never as a Bearer JWT).
 */
class SupabaseClient(
    rawUrl: String = BuildConfig.SUPABASE_URL,
    private val publishableKey: String = BuildConfig.SUPABASE_PUBLISHABLE_KEY
) {
    private val baseUrl: String = rawUrl
        .trim()
        .removeSuffix("/")
        .removeSuffix("/rest/v1")
        .removeSuffix("/")

    val isConfigured: Boolean
        get() = baseUrl.startsWith("https://") && publishableKey.isNotBlank()

    suspend fun rpcObject(functionName: String, params: JSONObject = JSONObject()): JSONObject {
        val raw = executeRpc(functionName, params)
        if (raw.isBlank() || raw == "null") return JSONObject()
        return JSONObject(raw)
    }

    suspend fun rpcArray(functionName: String, params: JSONObject = JSONObject()): JSONArray {
        val raw = executeRpc(functionName, params)
        if (raw.isBlank() || raw == "null") return JSONArray()
        return JSONArray(raw)
    }

    suspend fun rpcUnit(functionName: String, params: JSONObject = JSONObject()) {
        executeRpc(functionName, params)
    }

    private suspend fun executeRpc(functionName: String, params: JSONObject): String =
        withContext(Dispatchers.IO) {
            if (!isConfigured) {
                throw SupabaseException("Online server is not configured yet.")
            }
            require(functionName.matches(Regex("^[a-zA-Z0-9_]+$"))) {
                "Invalid RPC function name."
            }

            val endpoint = URL("$baseUrl/rest/v1/rpc/$functionName")
            val conn = (endpoint.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15_000
                readTimeout = 20_000
                doOutput = true
                useCaches = false
                setRequestProperty("apikey", publishableKey)
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
            }

            try {
                val payload = params.toString().toByteArray(Charsets.UTF_8)
                conn.outputStream.use { out ->
                    out.write(payload)
                    out.flush()
                }

                val status = conn.responseCode
                val body = if (status in 200..299) {
                    conn.inputStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                } else {
                    conn.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                }

                if (status !in 200..299) {
                    val parsed = parseError(status, body)
                    if (parsed.message.orEmpty().contains("Session expired", ignoreCase = true) ||
                        parsed.message.orEmpty().contains("Please log in with your mobile number", ignoreCase = true)
                    ) {
                        throw SessionExpiredException(parsed.message ?: "Session expired. Please log in again.")
                    }
                    throw parsed
                }
                body
            } catch (e: SessionExpiredException) {
                throw e
            } catch (e: SupabaseException) {
                throw e
            } catch (e: IOException) {
                throw SupabaseException("Internet connection error. Please check your connection and try again.")
            } finally {
                conn.disconnect()
            }
        }

    private fun parseError(httpCode: Int, rawBody: String): SupabaseException {
        return try {
            val json = JSONObject(rawBody)
            val code = json.optString("code")
            val msg = json.optString("message").ifBlank { json.optString("error") }
            val friendly = when {
                code == "PGRST202" || httpCode == 404 ->
                    "Online database tables are not ready yet. Run supabase_schema.sql in Supabase SQL Editor once."
                code == "42P01" ->
                    "Online database tables are missing. Run supabase_schema.sql in Supabase SQL Editor once."
                httpCode == 401 || httpCode == 403 ->
                    if (msg.isNotBlank()) msg else "Server rejected the request. Check your Supabase database setup."
                msg.isNotBlank() -> msg
                else -> "Server error ($httpCode). Please try again."
            }
            SupabaseException(friendly, httpCode, code)
        } catch (_: Exception) {
            SupabaseException(
                if (httpCode == 404) "Online database setup not finished yet. Run supabase_schema.sql in Supabase SQL Editor."
                else "Server error ($httpCode). Please try again.",
                httpCode
            )
        }
    }
}
