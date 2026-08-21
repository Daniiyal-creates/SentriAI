package com.example.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ScanEntity
import com.example.data.local.ScanRepository
import com.example.data.local.SentriDatabase
import com.example.data.model.ScamAnalysisResult
import com.example.data.remote.GeminiScamService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiAnalysisState {
    data object Idle : UiAnalysisState
    data object Analyzing : UiAnalysisState
    data class Success(val result: ScamAnalysisResult, val scanId: Long? = null) : UiAnalysisState
    data class Error(val message: String) : UiAnalysisState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScanRepository
    private val geminiService = GeminiScamService()

    init {
        val database = SentriDatabase.getDatabase(application)
        repository = ScanRepository(database.scanDao())
    }

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _sourceType = MutableStateFlow("AUTO")
    val sourceType: StateFlow<String> = _sourceType.asStateFlow()

    private val _analysisState = MutableStateFlow<UiAnalysisState>(UiAnalysisState.Idle)
    val analysisState: StateFlow<UiAnalysisState> = _analysisState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _historyFilter = MutableStateFlow("ALL") // "ALL", "CRITICAL", "SUSPICIOUS", "SAFE", "BOOKMARKED"
    val historyFilter: StateFlow<String> = _historyFilter.asStateFlow()

    val scanHistory: StateFlow<List<ScanEntity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) repository.allScans else repository.searchScans(query)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onInputTextChanged(newText: String) {
        _inputText.value = newText
        // Auto-detect source type
        if (_sourceType.value == "AUTO" || _sourceType.value.isEmpty()) {
            val trimmed = newText.trim()
            if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || (trimmed.startsWith("www.") && !trimmed.contains(" "))) {
                _sourceType.value = "URL"
            } else if (trimmed.contains("@") && trimmed.contains("Subject:", ignoreCase = true)) {
                _sourceType.value = "EMAIL"
            } else if (trimmed.contains("WhatsApp", ignoreCase = true)) {
                _sourceType.value = "WHATSAPP"
            } else {
                _sourceType.value = "SMS"
            }
        }
    }

    fun setSourceType(type: String) {
        _sourceType.value = type
    }

    fun clearInput() {
        _inputText.value = ""
        _analysisState.value = UiAnalysisState.Idle
    }

    fun analyzeCurrentInput() {
        val text = _inputText.value.trim()
        if (text.isBlank()) return

        viewModelScope.launch {
            _analysisState.value = UiAnalysisState.Analyzing
            try {
                val result = geminiService.analyzeScam(text)
                val scanId = repository.saveScan(result, _sourceType.value)
                _analysisState.value = UiAnalysisState.Success(result, scanId)
            } catch (e: Exception) {
                _analysisState.value = UiAnalysisState.Error(e.localizedMessage ?: "Analysis failed")
            }
        }
    }

    fun loadScanFromHistory(scan: ScanEntity) {
        viewModelScope.launch {
            _inputText.value = scan.sourceText
            _sourceType.value = scan.sourceType
            val result = repository.getScanResult(scan)
            _analysisState.value = UiAnalysisState.Success(result, scan.id)
        }
    }

    fun toggleBookmark(scanId: Long, currentBookmarked: Boolean) {
        viewModelScope.launch {
            repository.setBookmarked(scanId, !currentBookmarked)
        }
    }

    fun deleteScan(scanId: Long) {
        viewModelScope.launch {
            repository.deleteScan(scanId)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setHistoryFilter(filter: String) {
        _historyFilter.value = filter
    }
}
