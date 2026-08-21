package com.example.data.local

import com.example.data.model.ExtractedIndicator
import com.example.data.model.RedFlag
import com.example.data.model.SafetyRecommendation
import com.example.data.model.ScamAnalysisResult
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow

class ScanRepository(private val scanDao: ScanDao) {
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val redFlagsType = Types.newParameterizedType(List::class.java, RedFlag::class.java)
    private val redFlagsAdapter = moshi.adapter<List<RedFlag>>(redFlagsType)

    private val indicatorsType = Types.newParameterizedType(List::class.java, ExtractedIndicator::class.java)
    private val indicatorsAdapter = moshi.adapter<List<ExtractedIndicator>>(indicatorsType)

    private val recommendationsType = Types.newParameterizedType(List::class.java, SafetyRecommendation::class.java)
    private val recommendationsAdapter = moshi.adapter<List<SafetyRecommendation>>(recommendationsType)

    val allScans: Flow<List<ScanEntity>> = scanDao.getAllScans()
    val bookmarkedScans: Flow<List<ScanEntity>> = scanDao.getBookmarkedScans()

    fun searchScans(query: String): Flow<List<ScanEntity>> = scanDao.searchScans(query)

    suspend fun saveScan(result: ScamAnalysisResult, sourceType: String): Long {
        val redFlagsJson = redFlagsAdapter.toJson(result.redFlags)
        val indicatorsJson = indicatorsAdapter.toJson(result.extractedIndicators)
        val recommendationsJson = recommendationsAdapter.toJson(result.recommendations)

        val entity = ScanEntity(
            timestamp = result.timestamp,
            sourceText = result.analyzedText,
            sourceType = sourceType,
            riskScore = result.riskScore,
            riskLevel = result.riskLevel,
            scamType = result.scamType,
            headline = result.headline,
            summary = result.summary,
            redFlagsJson = redFlagsJson,
            indicatorsJson = indicatorsJson,
            recommendationsJson = recommendationsJson,
            technicalInsights = result.technicalInsights,
            isBookmarked = false
        )
        return scanDao.insertScan(entity)
    }

    suspend fun getScanResult(scan: ScanEntity): ScamAnalysisResult {
        val redFlags = try {
            redFlagsAdapter.fromJson(scan.redFlagsJson) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val indicators = try {
            indicatorsAdapter.fromJson(scan.indicatorsJson) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val recommendations = try {
            recommendationsAdapter.fromJson(scan.recommendationsJson) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        return ScamAnalysisResult(
            riskScore = scan.riskScore,
            riskLevel = scan.riskLevel,
            scamType = scan.scamType,
            headline = scan.headline,
            summary = scan.summary,
            redFlags = redFlags,
            extractedIndicators = indicators,
            recommendations = recommendations,
            technicalInsights = scan.technicalInsights,
            analyzedText = scan.sourceText,
            timestamp = scan.timestamp
        )
    }

    suspend fun setBookmarked(id: Long, isBookmarked: Boolean) = scanDao.setBookmarked(id, isBookmarked)

    suspend fun deleteScan(id: Long) = scanDao.deleteScanById(id)

    suspend fun clearHistory() = scanDao.clearAllScans()
}
