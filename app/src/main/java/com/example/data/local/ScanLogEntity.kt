package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.RiskSignal
import com.example.model.ScanAnalysisResult
import com.example.model.ScanSourceType

@Entity(tableName = "scan_logs")
data class ScanLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val signal: String,
    val riskPercent: Int,
    val sourceType: String,
    val analyzedContent: String,
    val headline: String,
    val detectedElementsJoined: String,
    val advice: String,
    val doNotDo: String?,
    val timestamp: Long
) {
    fun toDomain(): ScanAnalysisResult {
        val parsedSignal = runCatching { RiskSignal.valueOf(signal) }.getOrDefault(RiskSignal.YELLOW)
        val parsedSource = runCatching { ScanSourceType.valueOf(sourceType) }.getOrDefault(ScanSourceType.MESSAGE)
        val elements = if (detectedElementsJoined.isBlank()) {
            emptyList()
        } else {
            detectedElementsJoined.split("\u001F").filter { it.isNotBlank() }
        }
        return ScanAnalysisResult(
            id = id,
            signal = parsedSignal,
            riskPercent = riskPercent,
            sourceType = parsedSource,
            analyzedContent = analyzedContent,
            headline = headline,
            detectedElements = elements,
            advice = advice,
            doNotDo = doNotDo,
            timestamp = timestamp
        )
    }

    companion object {
        fun fromDomain(result: ScanAnalysisResult): ScanLogEntity {
            return ScanLogEntity(
                signal = result.signal.name,
                riskPercent = result.riskPercent,
                sourceType = result.sourceType.name,
                analyzedContent = result.analyzedContent,
                headline = result.headline,
                detectedElementsJoined = result.detectedElements.joinToString("\u001F"),
                advice = result.advice,
                doNotDo = result.doNotDo,
                timestamp = result.timestamp
            )
        }
    }
}
