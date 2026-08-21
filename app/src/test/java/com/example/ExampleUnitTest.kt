package com.example

import com.example.data.model.ExtractedIndicator
import com.example.data.model.RedFlag
import com.example.data.model.SafetyRecommendation
import com.example.data.model.ScamAnalysisResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun testScamAnalysisResultModel() {
        val result = ScamAnalysisResult(
            riskScore = 95,
            riskLevel = "CRITICAL",
            scamType = "USPS Smishing",
            headline = "🚨 Critical Phishing Threat Detected",
            summary = "The message contains urgent smishing links impersonating postal tracking.",
            redFlags = listOf(
                RedFlag(
                    title = "Suspicious Domain",
                    description = "Phishing domain mimicking courier delivery.",
                    severity = "CRITICAL",
                    category = "Suspicious Link"
                )
            ),
            extractedIndicators = listOf(
                ExtractedIndicator(
                    type = "SUSPICIOUS_URL",
                    value = "https://usps-tracking.fake",
                    label = "Fake Link",
                    isSuspicious = true,
                    explanation = "Unverified domain"
                )
            ),
            recommendations = listOf(
                SafetyRecommendation(
                    stepNumber = 1,
                    title = "Do NOT Click",
                    description = "Quarantine link immediately.",
                    isUrgent = true,
                    actionType = "DO_NOT_CLICK"
                )
            ),
            technicalInsights = "High-pressure urgency trigger with brand spoofing.",
            analyzedText = "USPS: Package issue"
        )

        assertEquals(95, result.riskScore)
        assertEquals("CRITICAL", result.riskLevel)
        assertTrue(result.redFlags.isNotEmpty())
        assertEquals(1, result.recommendations.size)
    }
}


