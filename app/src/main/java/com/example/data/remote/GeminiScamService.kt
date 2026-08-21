package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.ExtractedIndicator
import com.example.data.model.RedFlag
import com.example.data.model.SafetyRecommendation
import com.example.data.model.ScamAnalysisResult
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>,
    val role: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Float? = null,
    val maxOutputTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null,
    val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiScamJson(
    val riskScore: Int? = null,
    val riskLevel: String? = null,
    val scamType: String? = null,
    val headline: String? = null,
    val summary: String? = null,
    val redFlags: List<RedFlagJson>? = null,
    val extractedIndicators: List<ExtractedIndicatorJson>? = null,
    val recommendations: List<SafetyRecommendationJson>? = null,
    val technicalInsights: String? = null
)

@JsonClass(generateAdapter = true)
data class RedFlagJson(
    val title: String? = null,
    val description: String? = null,
    val severity: String? = null,
    val category: String? = null
)

@JsonClass(generateAdapter = true)
data class ExtractedIndicatorJson(
    val type: String? = null,
    val value: String? = null,
    val label: String? = null,
    val isSuspicious: Boolean? = null,
    val explanation: String? = null
)

@JsonClass(generateAdapter = true)
data class SafetyRecommendationJson(
    val stepNumber: Int? = null,
    val title: String? = null,
    val description: String? = null,
    val isUrgent: Boolean? = null,
    val actionType: String? = null
)

class GeminiScamService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val requestAdapter = moshi.adapter(GeminiRequest::class.java)
    private val responseAdapter = moshi.adapter(GeminiResponse::class.java)
    private val resultJsonAdapter = moshi.adapter(GeminiScamJson::class.java)

    suspend fun analyzeScam(text: String): ScamAnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (_: Exception) {
            ""
        }

        if (apiKey.isNullOrBlank() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException("AI Scam Analysis requires an active Gemini API key. Please ensure GEMINI_API_KEY is configured.")
        }

        val systemPrompt = """
            You are SentriAI, an elite cybersecurity and scam intelligence analyst.
            Analyze the following user-submitted message, email, or URL for fraud, phishing, impersonation, smishing, malware lures, or social engineering traps.
            
            Respond ONLY with a valid JSON object matching this schema:
            {
              "riskScore": integer (0 to 100, where 0 is completely safe and 100 is critical danger/active attack),
              "riskLevel": string ("SAFE", "LOW", "MEDIUM", "HIGH", "CRITICAL"),
              "scamType": string (e.g. "USPS Smishing", "Bank Impersonation", "Urgency Extortion", "Crypto Job Scam", "Phishing Link", "Legitimate Message"),
              "headline": string (short punchy verdict with emoji, e.g. "🚨 Critical Phishing Threat Detected"),
              "summary": string (2-3 sentences explaining exactly what this message is attempting to do in plain, clear language),
              "redFlags": [
                {
                  "title": string,
                  "description": string,
                  "severity": string ("CRITICAL", "HIGH", "MEDIUM", "LOW"),
                  "category": string ("Urgency", "Impersonation", "Suspicious Link", "Sensitive Data", "Financial Trap", "Anomaly")
                }
              ],
              "extractedIndicators": [
                {
                  "type": string ("SUSPICIOUS_URL", "DOMAIN", "PHONE_NUMBER", "EMAIL_ADDRESS", "FINANCIAL_REQUEST", "CREDENTIAL_REQUEST", "URGENCY_TRIGGER"),
                  "value": string,
                  "label": string,
                  "isSuspicious": boolean,
                  "explanation": string
                }
              ],
              "recommendations": [
                {
                  "stepNumber": integer,
                  "title": string,
                  "description": string,
                  "isUrgent": boolean,
                  "actionType": string ("DO_NOT_CLICK", "BLOCK_SENDER", "VERIFY_OFFICIALLY", "REPORT", "SECURE_ACCOUNT")
                }
              ],
              "technicalInsights": string (concise 1-2 sentence technical breakdown of psychological manipulation triggers and deceptive indicators)
            }
        """.trimIndent()

        val requestObj = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = "Analyze this suspicious text/URL for scams, phishing, and security threats:\n\n$text"))
                )
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = systemPrompt))
            ),
            generationConfig = GeminiGenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.2f,
                maxOutputTokens = 4096
            )
        )

        val jsonBody = requestAdapter.toJson(requestObj)
        val mediaType = "application/json; charset=utf-8".toMediaType()
        val httpRequest = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
            .post(jsonBody.toRequestBody(mediaType))
            .build()

        val response = try {
            client.newCall(httpRequest).execute()
        } catch (e: java.net.SocketTimeoutException) {
            throw IOException("Gemini AI request timed out. Please check your internet connection and retry.", e)
        } catch (e: Exception) {
            throw IOException("Network error communicating with Gemini AI: ${e.localizedMessage}", e)
        }

        if (!response.isSuccessful) {
            val errBody = response.body?.string()
            throw IOException("Gemini AI service returned error (${response.code}): ${errBody ?: response.message}")
        }

        val bodyString = response.body?.string() ?: ""
        val geminiResponse = responseAdapter.fromJson(bodyString)
        val rawText = geminiResponse?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

        if (rawText.isNullOrBlank()) {
            throw IOException("Received empty response from Gemini AI threat analysis.")
        }

        val cleanedJson = sanitizeAndExtractJson(rawText)
        val parsedJson = try {
            resultJsonAdapter.fromJson(cleanedJson)
        } catch (e: Exception) {
            Log.w("SentriAI", "Moshi parsing failed on raw response, attempting fallback parser: ${e.message}")
            parseWithOrgJson(cleanedJson)
        } ?: throw IOException("Could not parse Gemini AI threat analysis output.")

        val score = (parsedJson.riskScore ?: 50).coerceIn(0, 100)
        val riskLevel = parsedJson.riskLevel ?: when {
            score >= 80 -> "CRITICAL"
            score >= 55 -> "HIGH"
            score >= 30 -> "MEDIUM"
            score >= 15 -> "LOW"
            else -> "SAFE"
        }

        val flags = parsedJson.redFlags?.map {
            RedFlag(
                title = it.title ?: "Suspicious Pattern",
                description = it.description ?: "Anomaly detected in message structure.",
                severity = it.severity ?: "HIGH",
                category = it.category ?: "Suspicious Pattern"
            )
        } ?: emptyList()

        val indicators = parsedJson.extractedIndicators?.map {
            ExtractedIndicator(
                type = it.type ?: "DOMAIN",
                value = it.value ?: "",
                label = it.label ?: "Indicator",
                isSuspicious = it.isSuspicious ?: true,
                explanation = it.explanation ?: ""
            )
        } ?: emptyList()

        val recommendations = parsedJson.recommendations?.map {
            SafetyRecommendation(
                stepNumber = it.stepNumber ?: 1,
                title = it.title ?: "Stay Vigilant",
                description = it.description ?: "Do not share personal details.",
                isUrgent = it.isUrgent ?: false,
                actionType = it.actionType ?: "VERIFY_OFFICIALLY"
            )
        } ?: emptyList()

        ScamAnalysisResult(
            riskScore = score,
            riskLevel = riskLevel,
            scamType = parsedJson.scamType ?: "Suspicious Communication",
            headline = parsedJson.headline ?: "Threat Assessment Complete",
            summary = parsedJson.summary ?: "AI risk evaluation complete.",
            redFlags = flags,
            extractedIndicators = indicators,
            recommendations = recommendations,
            technicalInsights = parsedJson.technicalInsights ?: "AI evaluated linguistic markers and domain traits.",
            analyzedText = text
        )
    }

    private fun sanitizeAndExtractJson(input: String): String {
        var cleaned = input.trim()
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.removePrefix("```json")
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.removePrefix("```")
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.removeSuffix("```")
        }
        cleaned = cleaned.trim()

        val firstBrace = cleaned.indexOf('{')
        val lastBrace = cleaned.lastIndexOf('}')

        if (firstBrace != -1 && lastBrace != -1 && lastBrace > firstBrace) {
            return cleaned.substring(firstBrace, lastBrace + 1)
        }

        if (firstBrace != -1) {
            var repaired = cleaned.substring(firstBrace)
            val quoteCount = repaired.count { it == '"' }
            if (quoteCount % 2 != 0) {
                repaired += "\""
            }
            val openBrackets = repaired.count { it == '[' } - repaired.count { it == ']' }
            repeat(openBrackets.coerceAtLeast(0)) { repaired += "]" }
            val openBraces = repaired.count { it == '{' } - repaired.count { it == '}' }
            repeat(openBraces.coerceAtLeast(0)) { repaired += "}" }
            return repaired
        }

        return cleaned
    }

    private fun parseWithOrgJson(jsonString: String): GeminiScamJson? {
        return try {
            val obj = org.json.JSONObject(jsonString)
            val redFlagsList = mutableListOf<RedFlagJson>()
            val redFlagsArray = obj.optJSONArray("redFlags")
            if (redFlagsArray != null) {
                for (i in 0 until redFlagsArray.length()) {
                    val item = redFlagsArray.optJSONObject(i)
                    if (item != null) {
                        redFlagsList.add(
                            RedFlagJson(
                                title = item.optString("title", null),
                                description = item.optString("description", null),
                                severity = item.optString("severity", null),
                                category = item.optString("category", null)
                            )
                        )
                    }
                }
            }

            val indicatorsList = mutableListOf<ExtractedIndicatorJson>()
            val indicatorsArray = obj.optJSONArray("extractedIndicators")
            if (indicatorsArray != null) {
                for (i in 0 until indicatorsArray.length()) {
                    val item = indicatorsArray.optJSONObject(i)
                    if (item != null) {
                        indicatorsList.add(
                            ExtractedIndicatorJson(
                                type = item.optString("type", null),
                                value = item.optString("value", null),
                                label = item.optString("label", null),
                                isSuspicious = if (item.has("isSuspicious")) item.optBoolean("isSuspicious") else null,
                                explanation = item.optString("explanation", null)
                            )
                        )
                    }
                }
            }

            val recsList = mutableListOf<SafetyRecommendationJson>()
            val recsArray = obj.optJSONArray("recommendations")
            if (recsArray != null) {
                for (i in 0 until recsArray.length()) {
                    val item = recsArray.optJSONObject(i)
                    if (item != null) {
                        recsList.add(
                            SafetyRecommendationJson(
                                stepNumber = if (item.has("stepNumber")) item.optInt("stepNumber") else null,
                                title = item.optString("title", null),
                                description = item.optString("description", null),
                                isUrgent = if (item.has("isUrgent")) item.optBoolean("isUrgent") else null,
                                actionType = item.optString("actionType", null)
                            )
                        )
                    }
                }
            }

            GeminiScamJson(
                riskScore = if (obj.has("riskScore")) obj.optInt("riskScore") else null,
                riskLevel = obj.optString("riskLevel", null),
                scamType = obj.optString("scamType", null),
                headline = obj.optString("headline", null),
                summary = obj.optString("summary", null),
                redFlags = redFlagsList,
                extractedIndicators = indicatorsList,
                recommendations = recsList,
                technicalInsights = obj.optString("technicalInsights", null)
            )
        } catch (e: Exception) {
            Log.e("SentriAI", "Fallback org.json parser also failed: ${e.message}")
            null
        }
    }
}
