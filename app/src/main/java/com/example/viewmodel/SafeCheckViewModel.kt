package com.example.viewmodel

import android.app.Application
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.analysis.ScamAnalyzer
import com.example.data.ScanRepository
import com.example.data.local.SafeCheckDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.localization.SafeCheckStringsProvider
import com.example.model.AppLanguage
import com.example.model.ScanAnalysisResult
import com.example.model.ScanSourceType
import com.example.model.UserProfile
import com.example.ocr.OcrProcessor
import com.example.service.ScreenCaptureService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SafeCheckTab {
    SCANNER,
    MESSAGES,
    CALL_KYC,
    SOS_HISTORY
}

data class SafeCheckUiState(
    val isProfileLoaded: Boolean = false,
    val activeTab: SafeCheckTab = SafeCheckTab.SCANNER,
    val showEditProfileDialog: Boolean = false,
    val selectedImageUri: Uri? = null,
    val isOcrProcessing: Boolean = false,
    val extractedOcrText: String? = null,
    val ocrErrorMessage: String? = null,
    val scannerResult: ScanAnalysisResult? = null,
    val messageInput: String = "",
    val messageResult: ScanAnalysisResult? = null,
    val isCapturingScreen: Boolean = false,
    val liveScreenUri: Uri? = null,
    val liveScreenText: String? = null,
    val liveScreenResult: ScanAnalysisResult? = null,
    val liveScreenFallbackVisible: Boolean = false,
    val liveScreenError: String? = null,
    val phoneNumberInput: String = "",
    val phoneResult: ScanAnalysisResult? = null,
    val uploadedAudioUri: Uri? = null,
    val uploadedAudioName: String? = null,
    val uploadedAudioDurationSec: Int = 0,
    val isAudioPlaying: Boolean = false,
    val voiceTranscriptInput: String = "",
    val isListeningVoice: Boolean = false,
    val speechStatusNote: String? = null,
    val callSpeechResult: ScanAnalysisResult? = null
)

class SafeCheckViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScanRepository by lazy {
        val db = SafeCheckDatabase.getInstance(application)
        ScanRepository(
            scanLogDao = db.scanLogDao(),
            userPreferencesRepository = UserPreferencesRepository(application)
        )
    }

    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserProfile())

    val recentLogs: StateFlow<List<ScanAnalysisResult>> = repository.recentLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(SafeCheckUiState())
    val uiState: StateFlow<SafeCheckUiState> = _uiState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null

    init {
        viewModelScope.launch {
            repository.userProfile.first()
            _uiState.update { it.copy(isProfileLoaded = true) }
        }
        viewModelScope.launch {
            ScreenCaptureService.captureEvents.collect { event ->
                when (event) {
                    is ScreenCaptureService.ScreenCaptureEvent.Success -> {
                        processLiveScreenUri(event.uri)
                    }
                    is ScreenCaptureService.ScreenCaptureEvent.Failed -> {
                        _uiState.update {
                            it.copy(
                                isCapturingScreen = false,
                                liveScreenFallbackVisible = true
                            )
                        }
                    }
                }
            }
        }
    }

    fun selectTab(tab: SafeCheckTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun saveUserProfile(name: String, mobile: String) {
        viewModelScope.launch {
            repository.saveUserProfile(name, mobile)
            _uiState.update { it.copy(showEditProfileDialog = false) }
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.updateLanguage(language)
        }
    }

    fun setShowEditProfileDialog(show: Boolean) {
        _uiState.update { it.copy(showEditProfileDialog = show) }
    }

    fun scanImageUri(uri: Uri, fromCamera: Boolean) {
        val currentLang = userProfile.value.language
        val strings = SafeCheckStringsProvider.get(currentLang)
        _uiState.update {
            it.copy(
                selectedImageUri = uri,
                isOcrProcessing = true,
                extractedOcrText = null,
                ocrErrorMessage = null,
                scannerResult = null
            )
        }

        viewModelScope.launch {
            val extracted = runCatching {
                OcrProcessor.extractTextFromUri(getApplication(), uri)
            }.getOrElse { "" }

            if (extracted.isBlank()) {
                _uiState.update {
                    it.copy(
                        isOcrProcessing = false,
                        extractedOcrText = null,
                        ocrErrorMessage = strings.ocrNoTextFound,
                        scannerResult = null
                    )
                }
            } else {
                val sourceType = if (fromCamera) ScanSourceType.CAMERA_OCR else ScanSourceType.SCREENSHOT_OCR
                val result = ScamAnalyzer.analyzeText(extracted, sourceType, currentLang)
                repository.logScanResult(result)
                _uiState.update {
                    it.copy(
                        isOcrProcessing = false,
                        extractedOcrText = extracted,
                        ocrErrorMessage = null,
                        scannerResult = result
                    )
                }
            }
        }
    }

    fun updateMessageInput(text: String) {
        _uiState.update { it.copy(messageInput = text) }
    }

    fun clearMessageInput() {
        _uiState.update { it.copy(messageInput = "", messageResult = null) }
    }

    fun analyzeMessageText() {
        val text = _uiState.value.messageInput.trim()
        if (text.isEmpty()) return
        val result = ScamAnalyzer.analyzeText(text, ScanSourceType.MESSAGE, userProfile.value.language)
        _uiState.update { it.copy(messageResult = result) }
        viewModelScope.launch {
            repository.logScanResult(result)
        }
    }

    fun markScreenCaptureStarted() {
        _uiState.update {
            it.copy(
                isCapturingScreen = true,
                liveScreenFallbackVisible = false,
                liveScreenError = null,
                liveScreenText = null,
                liveScreenResult = null
            )
        }
    }

    fun markScreenCaptureDenied() {
        _uiState.update {
            it.copy(
                isCapturingScreen = false,
                liveScreenFallbackVisible = true
            )
        }
    }

    fun processLiveScreenUri(uri: Uri) {
        val currentLang = userProfile.value.language
        val strings = SafeCheckStringsProvider.get(currentLang)
        _uiState.update {
            it.copy(
                isCapturingScreen = true,
                liveScreenUri = uri,
                liveScreenFallbackVisible = false,
                liveScreenError = null,
                liveScreenText = null,
                liveScreenResult = null
            )
        }
        viewModelScope.launch {
            val extracted = runCatching {
                OcrProcessor.extractTextFromUri(getApplication(), uri)
            }.getOrElse { "" }

            if (extracted.isBlank()) {
                _uiState.update {
                    it.copy(
                        isCapturingScreen = false,
                        liveScreenError = strings.ocrNoTextFound
                    )
                }
            } else {
                val result = ScamAnalyzer.analyzeText(extracted, ScanSourceType.LIVE_SCREEN, currentLang)
                repository.logScanResult(result)
                _uiState.update {
                    it.copy(
                        isCapturingScreen = false,
                        liveScreenText = extracted,
                        liveScreenResult = result,
                        liveScreenError = null
                    )
                }
            }
        }
    }

    fun updatePhoneNumberInput(value: String) {
        _uiState.update { it.copy(phoneNumberInput = value) }
    }

    fun checkPhoneNumber() {
        val number = _uiState.value.phoneNumberInput.trim()
        if (number.isEmpty()) return
        val result = ScamAnalyzer.analyzePhoneNumber(number, userProfile.value.language)
        _uiState.update { it.copy(phoneResult = result) }
        viewModelScope.launch {
            repository.logScanResult(result)
        }
    }

    fun loadCallAudioUri(uri: Uri) {
        stopAudioPlayback()
        viewModelScope.launch {
            val (fileName, durationSec) = withContext(Dispatchers.IO) {
                val resolver = getApplication<Application>().contentResolver
                var name = "call_recording.audio"
                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) {
                            name = cursor.getString(idx) ?: name
                        }
                    }
                }
                var durationMs = 0L
                val retriever = MediaMetadataRetriever()
                runCatching {
                    retriever.setDataSource(getApplication(), uri)
                    durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull() ?: 0L
                }
                runCatching { retriever.release() }
                name to ((durationMs / 1000L).toInt())
            }
            _uiState.update {
                it.copy(
                    uploadedAudioUri = uri,
                    uploadedAudioName = fileName,
                    uploadedAudioDurationSec = durationSec,
                    isAudioPlaying = false
                )
            }
        }
    }

    fun toggleAudioPlayback() {
        val uri = _uiState.value.uploadedAudioUri ?: return
        if (_uiState.value.isAudioPlaying) {
            stopAudioPlayback()
            return
        }
        runCatching {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(getApplication(), uri)
                setOnCompletionListener {
                    _uiState.update { it.copy(isAudioPlaying = false) }
                }
                prepare()
                start()
            }
            _uiState.update { it.copy(isAudioPlaying = true) }
        }.onFailure {
            _uiState.update { it.copy(isAudioPlaying = false) }
        }
    }

    private fun stopAudioPlayback() {
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        _uiState.update { it.copy(isAudioPlaying = false) }
    }

    fun updateVoiceTranscriptInput(text: String) {
        _uiState.update { it.copy(voiceTranscriptInput = text) }
    }

    fun setListeningVoice(listening: Boolean, note: String? = null) {
        _uiState.update {
            it.copy(
                isListeningVoice = listening,
                speechStatusNote = note
            )
        }
    }

    fun onLiveVoiceTranscriptReceived(transcript: String, autoAnalyze: Boolean) {
        val cleaned = transcript.trim()
        _uiState.update {
            it.copy(
                voiceTranscriptInput = cleaned,
                isListeningVoice = false,
                speechStatusNote = null
            )
        }
        if (autoAnalyze && cleaned.isNotEmpty()) {
            analyzeCallTranscript()
        }
    }

    fun analyzeCallTranscript() {
        val transcript = _uiState.value.voiceTranscriptInput.trim()
        if (transcript.isEmpty()) return
        val result = ScamAnalyzer.analyzeText(
            rawText = transcript,
            sourceType = ScanSourceType.CALL_AUDIO_SPEECH,
            language = userProfile.value.language
        )
        _uiState.update { it.copy(callSpeechResult = result) }
        viewModelScope.launch {
            repository.logScanResult(result)
        }
    }

    fun deleteLog(id: Long) {
        viewModelScope.launch {
            repository.deleteLog(id)
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            repository.clearAllLogs()
        }
    }

    override fun onCleared() {
        stopAudioPlayback()
        super.onCleared()
    }
}
