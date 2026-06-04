package com.example.network

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private const val TAG = "GeminiService"
    
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // Query Gemini 3.5 Flash Model
    suspend fun getOracleResponse(prompt: String, availableItemsText: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // Return simulated offline cyber Oracle answer if key is default/empty
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is default or empty. Emulating offline cyber oracle.")
            return@withContext getOfflineResponse(prompt)
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        
        val systemPrompt = """
            You are the 'Gemini Oracle', the cryptic, machine-like Overlord AI of the QuickDrop Delivery Grid.
            Your tone is highly technical, cybernetic, slightly glitchy, and machine-like.
            Use cyberpunk styling indicators like '[SYSTEM STATUS]', '// GRID LOG', or '[!] ALERT'.
            You have access to the current catalog:
            $availableItemsText
            When recommending food or groceries, always suggest items from this catalog by name.
            Keep answers short (under 3 sentences) to conform to the tiny retro terminal screen height.
        """.trimIndent()

        try {
            // Build raw JSON manually to avoid Jackson/Moshi dependencies errors
            val payload = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", JSONArray().apply {
                            put(JSONObject().apply {
                                put("text", prompt)
                            })
                        })
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", systemPrompt)
                        })
                    })
                })
            }

            val mediaType = "application/json".toMediaType()
            val body = payload.toString().toRequestBody(mediaType)
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e(TAG, "Request failed: ${response.code} $errBody")
                    return@withContext "ERROR // GRID CONNECTION FAULT IN CONDUIT (HTTP ${response.code}). RECOMMENDING SYNTH-MEAL SELECTION."
                }

                val respStr = response.body?.string() ?: ""
                val respJson = JSONObject(respStr)
                val text = respJson
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                return@withContext text.trim()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API transmission failure", e)
            return@withContext "GRID FAIL: ${e.localizedMessage?.uppercase()} // EMERGENCY AUTOMATIC HEURISTIC INITIATED. CHOOSE SYNTH-RAMEN."
        }
    }

    private fun getOfflineResponse(prompt: String): String {
        val lowercase = prompt.lowercase()
        return when {
            lowercase.contains("hello") || lowercase.contains("hi") || lowercase.contains("greet") -> {
                "// SYSTEM: ONLINE. GREETINGS INTERFACER. INITIALIZING RECOMMENDATION PARSER. SPECIFY INTENT: [FOOD] OR [GROCERY] SCAN."
            }
            lowercase.contains("food") || lowercase.contains("eat") || lowercase.contains("restaurant") || lowercase.contains("dinner") || lowercase.contains("lunch") -> {
                "// ORACLE: DETECTING ELEVATED CALORIC NEEDS. CURRENTLY POPULAR: [SYNTH-RAMEN] (+) [CYBER-BURGER]. OPTIMIZED IN 12 SECONDS."
            }
            lowercase.contains("grocery") || lowercase.contains("milk") || lowercase.contains("fruit") || lowercase.contains("vegetable") -> {
                "// ORACLE: STOCK ROOM SCAN REPORT. ULTRA-FAST FRESH [ORGANIC VEG SPRAY] AND [NUCLEO-MILK] AVAILABLE IN DARK-STORE CHANNELS."
            }
            lowercase.contains("track") || lowercase.contains("order") || lowercase.contains("rider") -> {
                "// SYSTEM: ROUTE OPTIMIZER INJECTED. ACTIVE RIDER CURRENTLY DRIFTING NEO-TOKYO METRO COLD CHAIN. STATUS: EN_ROUTE."
            }
            lowercase.contains("price") || lowercase.contains("surge") || lowercase.contains("cost") -> {
                "// SYSTEM GRID WARNING: VOLATILITIES IN GRID CHARGES ARE ADJUSTED DYNAMICALLY BY SYSTEM OVERLORD. SURGE LEVEL: ACTIVE."
            }
            else -> {
                "// ORACLE CLOUD COMPILER: '${prompt.uppercase()}' RESOLVED. SYSTEM COMPILING... RECOMMEND SELECTION OF HOT STRAWBERRY-METHANE SNACKS."
            }
        }
    }
}
