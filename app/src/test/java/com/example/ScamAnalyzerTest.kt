package com.example

import com.example.analysis.ScamAnalyzer
import com.example.model.AppLanguage
import com.example.model.RiskSignal
import com.example.model.ScanSourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScamAnalyzerTest {

    @Test
    fun highRiskKycPhishingMessageReturnsRed100() {
        val msg = "Urgent! Your SBI KYC is pending. Account will be blocked tonight. Update at http://sbi-kyc-update.xyz and share OTP."
        val result = ScamAnalyzer.analyzeText(msg, ScanSourceType.MESSAGE, AppLanguage.ENGLISH)
        assertEquals(RiskSignal.RED, result.signal)
        assertEquals(100, result.riskPercent)
        assertTrue(result.detectedElements.any { it.contains("sbi-kyc-update.xyz") })
    }

    @Test
    fun unverifiedShortLinkReturnsYellow50() {
        val msg = "Check your reward bonus here: https://bit.ly/3xBonus"
        val result = ScamAnalyzer.analyzeText(msg, ScanSourceType.MESSAGE, AppLanguage.ENGLISH)
        assertEquals(RiskSignal.YELLOW, result.signal)
        assertEquals(50, result.riskPercent)
    }

    @Test
    fun cleanFriendlyMessageReturnsGreen25() {
        val msg = "Hi Aarav, please bring your science exhibition chart paper at 10 AM tomorrow."
        val result = ScamAnalyzer.analyzeText(msg, ScanSourceType.MESSAGE, AppLanguage.ENGLISH)
        assertEquals(RiskSignal.GREEN, result.signal)
        assertEquals(25, result.riskPercent)
        assertTrue(result.detectedElements.isEmpty())
    }

    @Test
    fun pakistaniScamPrefixReturnsRed100() {
        val result = ScamAnalyzer.analyzePhoneNumber("+92 300 1234567", AppLanguage.ENGLISH)
        assertEquals(RiskSignal.RED, result.signal)
        assertEquals(100, result.riskPercent)
    }

    @Test
    fun domesticTenDigitIndianMobileReturnsGreen25() {
        val result = ScamAnalyzer.analyzePhoneNumber("9876543210", AppLanguage.MARATHI)
        assertEquals(RiskSignal.GREEN, result.signal)
        assertEquals(25, result.riskPercent)
    }
}
