package com.example.model

enum class RiskSignal(val percent: Int) {
    RED(100),
    YELLOW(50),
    GREEN(25)
}

enum class ScanSourceType {
    SCREENSHOT_OCR,
    CAMERA_OCR,
    MESSAGE,
    LIVE_SCREEN,
    PHONE_NUMBER,
    CALL_AUDIO_SPEECH
}

data class ScanAnalysisResult(
    val id: Long = 0L,
    val signal: RiskSignal,
    val riskPercent: Int,
    val sourceType: ScanSourceType,
    val analyzedContent: String,
    val headline: String,
    val detectedElements: List<String>,
    val advice: String,
    val doNotDo: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class UserProfile(
    val name: String = "",
    val mobileNumber: String = "",
    val language: AppLanguage = AppLanguage.ENGLISH,
    val isOnboarded: Boolean = false
)
