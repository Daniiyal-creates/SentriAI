package com.example.data.model

import com.squareup.moshi.JsonClass

enum class RiskLevel {
    SAFE,
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

enum class IndicatorType {
    SUSPICIOUS_URL,
    DOMAIN,
    PHONE_NUMBER,
    EMAIL_ADDRESS,
    FINANCIAL_REQUEST,
    CREDENTIAL_REQUEST,
    URGENCY_TRIGGER,
    IMPERSONATION_TARGET
}

@JsonClass(generateAdapter = true)
data class RedFlag(
    val title: String,
    val description: String,
    val severity: String, // "CRITICAL", "HIGH", "MEDIUM", "LOW"
    val category: String  // "Urgency", "Impersonation", "Suspicious Link", "Sensitive Data", "Financial Trap", "Anomaly"
)

@JsonClass(generateAdapter = true)
data class ExtractedIndicator(
    val type: String,
    val value: String,
    val label: String,
    val isSuspicious: Boolean,
    val explanation: String
)

@JsonClass(generateAdapter = true)
data class SafetyRecommendation(
    val stepNumber: Int,
    val title: String,
    val description: String,
    val isUrgent: Boolean,
    val actionType: String // "DO_NOT_CLICK", "BLOCK_SENDER", "VERIFY_OFFICIALLY", "REPORT", "SECURE_ACCOUNT"
)

@JsonClass(generateAdapter = true)
data class ScamAnalysisResult(
    val riskScore: Int, // 0 to 100
    val riskLevel: String, // "SAFE", "LOW", "MEDIUM", "HIGH", "CRITICAL"
    val scamType: String, // e.g. "Phishing / Smishing", "Banking Impersonation", "Package Delivery Scam"
    val headline: String,
    val summary: String,
    val redFlags: List<RedFlag>,
    val extractedIndicators: List<ExtractedIndicator>,
    val recommendations: List<SafetyRecommendation>,
    val technicalInsights: String,
    val analyzedText: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class PresetSample(
    val id: String,
    val title: String,
    val tag: String,
    val category: String,
    val text: String,
    val iconName: String
)
