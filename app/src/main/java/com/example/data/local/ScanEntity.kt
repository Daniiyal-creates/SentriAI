package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scans")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val sourceText: String,
    val sourceType: String, // "SMS", "URL", "EMAIL", "WHATSAPP", "TEXT"
    val riskScore: Int,
    val riskLevel: String,
    val scamType: String,
    val headline: String,
    val summary: String,
    val redFlagsJson: String,
    val indicatorsJson: String,
    val recommendationsJson: String,
    val technicalInsights: String,
    val isBookmarked: Boolean = false
)
