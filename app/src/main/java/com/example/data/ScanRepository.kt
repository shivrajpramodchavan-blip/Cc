package com.example.data

import com.example.data.local.ScanLogDao
import com.example.data.local.ScanLogEntity
import com.example.data.local.UserPreferencesRepository
import com.example.model.AppLanguage
import com.example.model.ScanAnalysisResult
import com.example.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ScanRepository(
    private val scanLogDao: ScanLogDao,
    private val userPreferencesRepository: UserPreferencesRepository
) {
    val userProfile: Flow<UserProfile> = userPreferencesRepository.userProfile

    val recentLogs: Flow<List<ScanAnalysisResult>> = scanLogDao.observeRecentLogs().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun saveUserProfile(name: String, mobileNumber: String) {
        userPreferencesRepository.saveUserProfile(name, mobileNumber)
    }

    suspend fun updateLanguage(language: AppLanguage) {
        userPreferencesRepository.updateLanguage(language)
    }

    suspend fun logScanResult(result: ScanAnalysisResult) {
        scanLogDao.insertLog(ScanLogEntity.fromDomain(result))
    }

    suspend fun deleteLog(id: Long) {
        scanLogDao.deleteLogById(id)
    }

    suspend fun clearAllLogs() {
        scanLogDao.clearAll()
    }
}
