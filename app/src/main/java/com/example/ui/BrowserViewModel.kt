package com.example.ui

import android.app.Application
import android.app.DownloadManager
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.webkit.URLUtil
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AiStyle
import com.example.ai.AnswerMessage
import com.example.ai.AnswerMode
import com.example.ai.LensMode
import com.example.ai.StudioChatMessage
import com.example.ai.StudioTab
import com.example.ai.SwiftAnswerRepository
import com.example.ai.parseStudioOutput
import com.example.data.AppDestination
import com.example.data.BrowserPreferences
import com.example.data.BrowserRepository
import com.example.data.BrowserTab
import com.example.data.PreferencesRepository
import com.example.data.START_PAGE_URL
import com.example.data.SearchEngine
import com.example.data.ThemeMode
import com.example.data.WorldWebApp
import com.example.data.findWorldLanguage
import com.example.data.local.BookmarkEntity
import com.example.data.local.BrowserDatabase
import com.example.data.local.CustomWebAppEntity
import com.example.data.local.DownloadEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.ReadingListEntity
import com.example.data.local.SavedPasswordEntity
import com.example.data.local.StudioProjectEntity
import com.example.data.PasswordHealthSummary
import com.example.data.isDirectWebUrl
import com.example.data.resolveInputToUrl
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "BrowserViewModel"

data class BrowserUiState(
    val tabs: List<BrowserTab> = listOf(BrowserTab()),
    val activeTabIndex: Int = 0,
    val destination: AppDestination = AppDestination.Setup,
    val backStack: List<AppDestination> = emptyList(),
    val pendingReloadToken: Int = 0,
    val pendingBackToken: Int = 0,
    val pendingForwardToken: Int = 0,
    val pendingUrlToLoad: String? = null,
    val pendingUrlToken: Int = 0,
    val snackbarMessage: String? = null,
    val lastDeletedBookmark: BookmarkEntity? = null,
    val initialRouteResolved: Boolean = false,
    val answerMessages: List<AnswerMessage> = emptyList(),
    val answerMode: AnswerMode = AnswerMode.ALL,
    val aiStyle: AiStyle = AiStyle.BALANCED,
    val isAnswering: Boolean = false,
    val lastAskedQuery: String = "",
    val prefillPasswordTitle: String? = null,
    val prefillPasswordUrl: String? = null,
    val lensMode: LensMode = LensMode.TRANSLATE,
    val lensTargetLanguage: String = "Hindi",
    val lensCapturedBitmap: Bitmap? = null,
    val lensResultText: String = "",
    val lensIsAnalyzing: Boolean = false,
    val lensError: String? = null,
    val allAppsInitialCategory: String = "All",
    // Swift Studio (Built-in AI Website & App Builder)
    val studioActiveProjectId: Long = 0L,
    val studioProjectTitle: String = "New Web App",
    val studioProjectPrompt: String = "",
    val studioProjectCreatedAt: Long = System.currentTimeMillis(),
    val studioHtmlCode: String = "",
    val studioMessages: List<StudioChatMessage> = emptyList(),
    val studioIsGenerating: Boolean = false,
    val studioStreamCharCount: Int = 0,
    val studioActiveTab: StudioTab = StudioTab.BUILD,
    val studioError: String? = null,
    // PDF Browser Completeness Upgrades
    val recentlyClosedTabs: List<BrowserTab> = emptyList(),
    val blockedAdsTotal: Int = 0,
) {
    val activeTab: BrowserTab
        get() = tabs.getOrElse(activeTabIndex) { tabs.firstOrNull() ?: BrowserTab() }
}

class BrowserViewModel(
    application: Application,
    private val repository: BrowserRepository,
    private val answerRepository: SwiftAnswerRepository = SwiftAnswerRepository(),
) : AndroidViewModel(application) {

    val preferences: StateFlow<BrowserPreferences> = repository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BrowserPreferences(),
        )

    val bookmarks: StateFlow<List<BookmarkEntity>> = repository.bookmarks
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val history: StateFlow<List<HistoryEntity>> = repository.history
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val downloads: StateFlow<List<DownloadEntity>> = repository.downloads
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val passwords: StateFlow<List<SavedPasswordEntity>> = repository.passwords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val customWebApps: StateFlow<List<CustomWebAppEntity>> = repository.customWebApps
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val studioProjects: StateFlow<List<StudioProjectEntity>> = repository.studioProjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val readingList: StateFlow<List<ReadingListEntity>> = repository.readingList
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    private val _uiState = MutableStateFlow(BrowserUiState())
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    private var lastRecordedUrlByTab = mutableMapOf<String, String>()

    init {
        viewModelScope.launch {
            val prefs = repository.preferences.first { it.isLoaded }
            repository.seedStarterBookmarksIfNeeded(prefs.hasSeededBookmarks)
            val savedAi = repository.aiMessages.first().map { entity ->
                AnswerMessage(
                    id = entity.messageKey,
                    isUser = entity.isUser,
                    text = entity.text,
                    isStreaming = false,
                    isError = false,
                    hasImage = entity.hasImage,
                    timestamp = entity.createdAt,
                )
            }
            _uiState.update { state ->
                if (state.initialRouteResolved) {
                    state
                } else {
                    state.copy(
                        destination = if (prefs.hasCompletedSetup) {
                            AppDestination.Browser
                        } else {
                            AppDestination.Setup
                        },
                        initialRouteResolved = true,
                        answerMessages = if (state.answerMessages.isEmpty()) savedAi else state.answerMessages,
                        lensTargetLanguage = prefs.appLanguage,
                    )
                }
            }
        }
    }

    fun navigateTo(destination: AppDestination) {
        _uiState.update { state ->
            if (state.destination == destination) return@update state
            state.copy(
                backStack = state.backStack + state.destination,
                destination = destination,
                allAppsInitialCategory = if (destination == AppDestination.AllApps) "All" else state.allAppsInitialCategory,
            )
        }
    }

    fun openAllApps(category: String = "All") {
        _uiState.update { state ->
            state.copy(
                backStack = if (state.destination == AppDestination.AllApps) state.backStack else state.backStack + state.destination,
                destination = AppDestination.AllApps,
                allAppsInitialCategory = category,
            )
        }
    }

    fun navigateBack() {
        _uiState.update { state ->
            if (state.backStack.isEmpty()) {
                state.copy(
                    destination = AppDestination.Browser,
                    prefillPasswordTitle = null,
                    prefillPasswordUrl = null,
                )
            } else {
                state.copy(
                    destination = state.backStack.last(),
                    backStack = state.backStack.dropLast(1),
                    prefillPasswordTitle = null,
                    prefillPasswordUrl = null,
                )
            }
        }
    }

    fun openSetupGuide() {
        _uiState.update { state ->
            state.copy(
                backStack = if (state.destination == AppDestination.Browser) {
                    emptyList()
                } else {
                    listOf(AppDestination.Browser)
                },
                destination = AppDestination.Setup,
            )
        }
    }

    fun completeSetup() {
        viewModelScope.launch {
            repository.setSetupCompleted(true)
        }
        _uiState.update { state ->
            state.copy(
                destination = AppDestination.Browser,
                backStack = emptyList(),
                initialRouteResolved = true,
            )
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun toggleDarkModeQuickly(isCurrentlyDark: Boolean) {
        val next = if (isCurrentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun setSearchEngine(engine: SearchEngine) {
        viewModelScope.launch {
            repository.setSearchEngine(engine)
        }
    }

    fun setJavaScriptEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setJavaScriptEnabled(enabled)
        }
    }

    fun setOpenShortcutsInNewTab(enabled: Boolean) {
        viewModelScope.launch {
            repository.setOpenShortcutsInNewTab(enabled)
        }
    }

    fun setBlockPopups(enabled: Boolean) {
        viewModelScope.launch {
            repository.setBlockPopups(enabled)
        }
    }

    fun setSafeBrowsingEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setSafeBrowsingEnabled(enabled)
        }
    }

    fun setTextZoomPercent(percent: Int) {
        viewModelScope.launch {
            repository.setTextZoomPercent(percent)
        }
    }

    fun setAppLanguage(language: String) {
        val clean = language.trim().ifEmpty { "English" }
        val langInfo = findWorldLanguage(clean)
        viewModelScope.launch {
            repository.setAppLanguage(langInfo.name)
            _uiState.update {
                it.copy(
                    lensTargetLanguage = langInfo.name,
                    snackbarMessage = "${langInfo.flag} Language set to ${langInfo.name}",
                )
            }
        }
    }

    fun setAdBlockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAdBlockEnabled(enabled)
            _uiState.update {
                it.copy(snackbarMessage = if (enabled) "Ad & tracker blocker enabled" else "Ad blocker paused")
            }
        }
    }

    fun setForceDarkWebEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setForceDarkWebEnabled(enabled)
            _uiState.update {
                it.copy(
                    pendingReloadToken = it.pendingReloadToken + 1,
                    snackbarMessage = if (enabled) "Force Dark Web enabled" else "Force Dark Web disabled",
                )
            }
        }
    }

    fun setAddressBarAtBottom(enabled: Boolean) {
        viewModelScope.launch {
            repository.setAddressBarAtBottom(enabled)
            _uiState.update {
                it.copy(snackbarMessage = if (enabled) "Address bar moved to bottom" else "Address bar moved to top")
            }
        }
    }

    fun setBlockThirdPartyCookies(enabled: Boolean) {
        viewModelScope.launch {
            repository.setBlockThirdPartyCookies(enabled)
            _uiState.update {
                it.copy(
                    snackbarMessage = if (enabled) {
                        "3rd-party cookies blocked (some SSO logins may need it off)"
                    } else {
                        "3rd-party cookies allowed for sign-in"
                    },
                )
            }
        }
    }

    fun incrementBlockedAds() {
        _uiState.update { it.copy(blockedAdsTotal = it.blockedAdsTotal + 1) }
    }

    fun clearSelectedBrowsingData(
        clearHistory: Boolean,
        clearDownloads: Boolean,
        clearCookiesAndCache: Boolean,
    ) {
        viewModelScope.launch {
            if (clearHistory) {
                repository.clearHistory()
                lastRecordedUrlByTab.clear()
            }
            if (clearDownloads) {
                repository.clearDownloads()
            }
            if (clearCookiesAndCache) {
                try {
                    android.webkit.CookieManager.getInstance().removeAllCookies(null)
                    android.webkit.CookieManager.getInstance().flush()
                    android.webkit.WebStorage.getInstance().deleteAllData()
                } catch (_: Exception) {
                    // Safely ignore if WebView storage isn't initialized yet
                }
            }
            val summary = buildList {
                if (clearHistory) add("history")
                if (clearDownloads) add("downloads")
                if (clearCookiesAndCache) add("cookies & cache")
            }.joinToString(", ")
            if (summary.isNotEmpty()) {
                _uiState.update { it.copy(snackbarMessage = "Cleared $summary") }
            }
        }
    }

    // ---- Swift AI (Built-in Personal AI System) ----

    fun setAnswerMode(mode: AnswerMode) {
        _uiState.update { it.copy(answerMode = mode) }
    }

    fun setAiStyle(style: AiStyle) {
        _uiState.update { it.copy(aiStyle = style) }
    }

    fun askQuestion(
        rawQuestion: String,
        navigateIfNeeded: Boolean = true,
        attachedImage: Bitmap? = null,
    ) {
        val question = rawQuestion.trim().ifEmpty {
            if (attachedImage != null) "Explain what is shown in this image clearly." else ""
        }
        if (question.isEmpty() || _uiState.value.isAnswering) return

        val priorHistory = _uiState.value.answerMessages
        val activeMode = _uiState.value.answerMode
        val activeStyle = _uiState.value.aiStyle
        val userMsg = AnswerMessage(
            isUser = true,
            text = question,
            hasImage = attachedImage != null,
        )
        val placeholderMsg = AnswerMessage(isUser = false, text = "", isStreaming = true)

        _uiState.update { state ->
            state.copy(
                destination = if (navigateIfNeeded) AppDestination.Ask else state.destination,
                backStack = if (navigateIfNeeded && state.destination != AppDestination.Ask) {
                    state.backStack + state.destination
                } else {
                    state.backStack
                },
                answerMessages = state.answerMessages + userMsg + placeholderMsg,
                isAnswering = true,
                lastAskedQuery = question,
            )
        }

        viewModelScope.launch {
            repository.saveAiMessage(
                messageKey = userMsg.id,
                isUser = true,
                text = userMsg.text,
                modeName = activeMode.name,
                hasImage = userMsg.hasImage,
                createdAt = userMsg.timestamp,
            )
            var latestText = ""
            try {
                val useConcise = preferences.value.searchEngine == SearchEngine.SWIFT_SIMPLE &&
                    activeMode == AnswerMode.ALL &&
                    activeStyle == AiStyle.BALANCED
                answerRepository.streamAnswer(
                    historyMessages = priorHistory,
                    question = question,
                    mode = activeMode,
                    style = activeStyle,
                    concise = useConcise,
                    preferredLanguage = preferences.value.appLanguage,
                    attachedImage = attachedImage,
                ).collect { partialText ->
                    latestText = partialText
                    _uiState.update { state ->
                        val updated = state.answerMessages.map { msg ->
                            if (msg.id == placeholderMsg.id) {
                                msg.copy(text = partialText, isStreaming = true, isError = false)
                            } else {
                                msg
                            }
                        }
                        state.copy(answerMessages = updated)
                    }
                }
                if (latestText.isNotBlank()) {
                    repository.saveAiMessage(
                        messageKey = placeholderMsg.id,
                        isUser = false,
                        text = latestText,
                        modeName = activeMode.name,
                        createdAt = System.currentTimeMillis(),
                    )
                }
                _uiState.update { state ->
                    val updated = state.answerMessages.map { msg ->
                        if (msg.id == placeholderMsg.id) {
                            if (latestText.isBlank()) {
                                msg.copy(
                                    text = "No answer returned. Please try asking again.",
                                    isStreaming = false,
                                    isError = true,
                                )
                            } else {
                                msg.copy(text = latestText, isStreaming = false, isError = false)
                            }
                        } else {
                            msg
                        }
                    }
                    state.copy(answerMessages = updated, isAnswering = false)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Swift AI timed out", e)
                updateAnswerError(placeholderMsg.id, "Request timed out. Check your internet and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Swift AI failed", e)
                val rawMessage = e.localizedMessage.orEmpty()
                val message = when {
                    rawMessage.contains("Default FirebaseApp is not initialized", ignoreCase = true) ->
                        "Swift AI is not configured in this build yet (Firebase google-services.json is missing)."
                    rawMessage.isNotBlank() -> rawMessage
                    else -> "Could not fetch an answer right now. Please try again."
                }
                updateAnswerError(placeholderMsg.id, message)
            }
        }
    }

    private fun updateAnswerError(messageId: String, errorText: String) {
        _uiState.update { state ->
            val updated = state.answerMessages.map { msg ->
                if (msg.id == messageId) {
                    msg.copy(text = errorText, isStreaming = false, isError = true)
                } else {
                    msg
                }
            }
            state.copy(answerMessages = updated, isAnswering = false)
        }
    }

    fun openAskScreen(prefillQuery: String? = null) {
        navigateTo(AppDestination.Ask)
        if (!prefillQuery.isNullOrBlank()) {
            askQuestion(prefillQuery, navigateIfNeeded = false)
        }
    }

    fun clearAnswers() {
        _uiState.update { it.copy(answerMessages = emptyList(), isAnswering = false, lastAskedQuery = "") }
        viewModelScope.launch {
            repository.clearAiMessages()
        }
    }

    // ---- Swift Studio (Built-in AI Website & App Builder) ----

    fun openStudio(initialPrompt: String? = null) {
        navigateTo(AppDestination.Studio)
        if (!initialPrompt.isNullOrBlank() && !_uiState.value.studioIsGenerating) {
            generateStudioApp(initialPrompt)
        }
    }

    fun setStudioTab(tab: StudioTab) {
        _uiState.update { it.copy(studioActiveTab = tab) }
    }

    fun createNewStudioProject() {
        _uiState.update {
            it.copy(
                studioActiveProjectId = 0L,
                studioProjectTitle = "New Web App",
                studioProjectPrompt = "",
                studioProjectCreatedAt = System.currentTimeMillis(),
                studioHtmlCode = "",
                studioMessages = emptyList(),
                studioIsGenerating = false,
                studioStreamCharCount = 0,
                studioActiveTab = StudioTab.BUILD,
                studioError = null,
            )
        }
    }

    fun loadStudioProject(project: StudioProjectEntity) {
        val messages = decodeStudioMessages(project.chatHistoryJson)
        _uiState.update {
            it.copy(
                studioActiveProjectId = project.id,
                studioProjectTitle = project.title,
                studioProjectPrompt = project.prompt,
                studioProjectCreatedAt = project.createdAt,
                studioHtmlCode = project.htmlCode,
                studioMessages = messages,
                studioIsGenerating = false,
                studioStreamCharCount = project.htmlCode.length,
                studioActiveTab = if (project.htmlCode.isNotBlank()) StudioTab.PREVIEW else StudioTab.BUILD,
                studioError = null,
            )
        }
    }

    fun deleteStudioProject(id: Long) {
        viewModelScope.launch {
            repository.deleteStudioProjectById(id)
            if (_uiState.value.studioActiveProjectId == id) {
                createNewStudioProject()
            }
            _uiState.update { it.copy(snackbarMessage = "Project deleted") }
        }
    }

    fun renameStudioProject(newTitle: String) {
        val clean = newTitle.trim().take(60).ifEmpty { return }
        _uiState.update { it.copy(studioProjectTitle = clean) }
        if (_uiState.value.studioHtmlCode.isNotBlank()) {
            persistCurrentStudioProject()
        }
    }

    fun updateStudioCode(newHtml: String, switchToPreview: Boolean = false) {
        _uiState.update {
            it.copy(
                studioHtmlCode = newHtml,
                studioActiveTab = if (switchToPreview) StudioTab.PREVIEW else it.studioActiveTab,
                snackbarMessage = if (switchToPreview) "Code updated & preview refreshed" else it.snackbarMessage,
            )
        }
        persistCurrentStudioProject()
    }

    fun generateStudioApp(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _uiState.value.studioIsGenerating) return

        val existingHtml = _uiState.value.studioHtmlCode
        val userMsg = StudioChatMessage(isUser = true, text = prompt)
        val newMessages = _uiState.value.studioMessages + userMsg
        val isFirstBuild = existingHtml.isBlank()

        _uiState.update {
            it.copy(
                studioMessages = newMessages,
                studioProjectPrompt = if (isFirstBuild) prompt else it.studioProjectPrompt,
                studioIsGenerating = true,
                studioStreamCharCount = 0,
                studioError = null,
                studioActiveTab = StudioTab.BUILD,
            )
        }

        viewModelScope.launch {
            var latestRaw = ""
            try {
                answerRepository.streamStudioApp(
                    prompt = prompt,
                    currentHtml = existingHtml,
                    preferredLanguage = preferences.value.appLanguage,
                ).collect { accumulated ->
                    latestRaw = accumulated
                    val parsed = parseStudioOutput(accumulated)
                    _uiState.update { state ->
                        state.copy(
                            studioProjectTitle = parsed.title ?: state.studioProjectTitle,
                            studioHtmlCode = if (parsed.htmlCode.length > 40) parsed.htmlCode else state.studioHtmlCode,
                            studioStreamCharCount = accumulated.length,
                        )
                    }
                }

                val finalParsed = parseStudioOutput(latestRaw)
                if (finalParsed.htmlCode.isBlank()) {
                    _uiState.update {
                        it.copy(
                            studioIsGenerating = false,
                            studioError = "Could not generate a complete app preview. Please try a clearer prompt.",
                        )
                    }
                    return@launch
                }

                val resolvedTitle = finalParsed.title
                    ?: _uiState.value.studioProjectTitle.takeIf { it != "New Web App" }
                    ?: prompt.split(Regex("\\s+")).take(4).joinToString(" ").replaceFirstChar { c -> c.uppercase() }
                val summaryText = finalParsed.summary.ifBlank {
                    if (isFirstBuild) "Aapka '$resolvedTitle' web app ready hai! Preview tab me live dekhein."
                    else "Changes apply ho gaye hain. Updated preview ready hai."
                }
                val assistantMsg = StudioChatMessage(isUser = false, text = summaryText)
                val updatedMessages = _uiState.value.studioMessages + assistantMsg

                val savedId = repository.saveStudioProject(
                    id = _uiState.value.studioActiveProjectId,
                    title = resolvedTitle,
                    prompt = _uiState.value.studioProjectPrompt.ifBlank { prompt },
                    htmlCode = finalParsed.htmlCode,
                    chatHistoryJson = encodeStudioMessages(updatedMessages),
                    createdAt = _uiState.value.studioProjectCreatedAt,
                )

                _uiState.update {
                    it.copy(
                        studioActiveProjectId = savedId,
                        studioProjectTitle = resolvedTitle,
                        studioHtmlCode = finalParsed.htmlCode,
                        studioMessages = updatedMessages,
                        studioIsGenerating = false,
                        studioActiveTab = StudioTab.PREVIEW,
                        studioError = null,
                        snackbarMessage = "$resolvedTitle saved & ready",
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Swift Studio timed out", e)
                _uiState.update {
                    it.copy(
                        studioIsGenerating = false,
                        studioError = "Build timed out. Check internet and try again.",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Swift Studio generation failed", e)
                _uiState.update {
                    it.copy(
                        studioIsGenerating = false,
                        studioError = e.localizedMessage?.takeIf { msg -> msg.isNotBlank() }
                            ?: "Could not build your app right now. Please try again.",
                    )
                }
            }
        }
    }

    private fun persistCurrentStudioProject() {
        val state = _uiState.value
        if (state.studioHtmlCode.isBlank()) return
        viewModelScope.launch {
            val savedId = repository.saveStudioProject(
                id = state.studioActiveProjectId,
                title = state.studioProjectTitle,
                prompt = state.studioProjectPrompt,
                htmlCode = state.studioHtmlCode,
                chatHistoryJson = encodeStudioMessages(state.studioMessages),
                createdAt = state.studioProjectCreatedAt,
            )
            if (state.studioActiveProjectId == 0L) {
                _uiState.update { it.copy(studioActiveProjectId = savedId) }
            }
        }
    }

    private fun encodeStudioMessages(messages: List<StudioChatMessage>): String {
        val array = JSONArray()
        messages.takeLast(30).forEach { msg ->
            array.put(
                JSONObject().apply {
                    put("id", msg.id)
                    put("isUser", msg.isUser)
                    put("text", msg.text)
                    put("timestamp", msg.timestamp)
                },
            )
        }
        return array.toString()
    }

    private fun decodeStudioMessages(json: String): List<StudioChatMessage> {
        return try {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        StudioChatMessage(
                            id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                            isUser = obj.optBoolean("isUser", false),
                            text = obj.optString("text", ""),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
                        ),
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    // ---- Camera Lens (Scan, Read Text, Translate All Languages) ----

    fun setLensMode(mode: LensMode) {
        _uiState.update { it.copy(lensMode = mode) }
        val existingBitmap = _uiState.value.lensCapturedBitmap
        if (existingBitmap != null && !_uiState.value.lensIsAnalyzing) {
            analyzeLensBitmap(existingBitmap, mode, _uiState.value.lensTargetLanguage)
        }
    }

    fun setLensTargetLanguage(language: String) {
        val clean = language.trim().ifEmpty { "Hindi" }
        _uiState.update { it.copy(lensTargetLanguage = clean) }
        val existingBitmap = _uiState.value.lensCapturedBitmap
        if (existingBitmap != null && !_uiState.value.lensIsAnalyzing) {
            analyzeLensBitmap(existingBitmap, _uiState.value.lensMode, clean)
        }
    }

    fun analyzeLensBitmap(
        bitmap: Bitmap,
        mode: LensMode = _uiState.value.lensMode,
        targetLanguage: String = _uiState.value.lensTargetLanguage,
    ) {
        if (_uiState.value.lensIsAnalyzing) return
        _uiState.update {
            it.copy(
                lensCapturedBitmap = bitmap,
                lensMode = mode,
                lensTargetLanguage = targetLanguage,
                lensResultText = "",
                lensIsAnalyzing = true,
                lensError = null,
            )
        }

        viewModelScope.launch {
            var latest = ""
            try {
                answerRepository.streamLensAnalysis(bitmap, mode, targetLanguage).collect { partial ->
                    latest = partial
                    _uiState.update { state ->
                        state.copy(lensResultText = partial, lensIsAnalyzing = true, lensError = null)
                    }
                }
                _uiState.update { state ->
                    state.copy(
                        lensResultText = latest,
                        lensIsAnalyzing = false,
                        lensError = if (latest.isBlank()) "Could not read anything clearly. Try better lighting." else null,
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Lens analysis timed out", e)
                _uiState.update {
                    it.copy(
                        lensIsAnalyzing = false,
                        lensError = "Scan timed out. Check your internet and retry.",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Lens analysis failed", e)
                _uiState.update {
                    it.copy(
                        lensIsAnalyzing = false,
                        lensError = e.localizedMessage?.takeIf { msg -> msg.isNotBlank() }
                            ?: "Could not analyze this image right now.",
                    )
                }
            }
        }
    }

    fun resetLens() {
        _uiState.update {
            it.copy(
                lensCapturedBitmap = null,
                lensResultText = "",
                lensIsAnalyzing = false,
                lensError = null,
            )
        }
    }

    // ---- Encrypted Local Password Vault ----

    fun openPasswordsForCurrentPage() {
        val tab = uiState.value.activeTab
        _uiState.update { state ->
            state.copy(
                backStack = state.backStack + state.destination,
                destination = AppDestination.Passwords,
                prefillPasswordTitle = if (!tab.isStartPage) tab.title else null,
                prefillPasswordUrl = if (!tab.isStartPage) tab.url else null,
            )
        }
    }

    fun consumePasswordPrefill() {
        _uiState.update { it.copy(prefillPasswordTitle = null, prefillPasswordUrl = null) }
    }

    fun savePassword(
        id: Long = 0,
        siteTitle: String,
        siteUrl: String,
        username: String,
        rawPassword: String,
        notes: String = "",
    ) {
        if (siteUrl.isBlank() || username.isBlank() || rawPassword.isBlank()) return
        viewModelScope.launch {
            repository.savePassword(
                id = id,
                siteTitle = siteTitle,
                siteUrl = siteUrl,
                username = username,
                rawPassword = rawPassword,
                notes = notes,
            )
            _uiState.update { it.copy(snackbarMessage = "Login saved securely on device") }
        }
    }

    fun deletePassword(id: Long) {
        viewModelScope.launch {
            repository.deletePasswordById(id)
            _uiState.update { it.copy(snackbarMessage = "Saved login removed") }
        }
    }

    fun decryptPassword(encryptedPayload: String): String = repository.decryptPassword(encryptedPayload)

    fun computePasswordHealth(entries: List<SavedPasswordEntity>): PasswordHealthSummary {
        if (entries.isEmpty()) return PasswordHealthSummary(0, 0, 0, 0)
        val decryptedList = entries.map { runCatching { repository.decryptPassword(it.encryptedPassword) }.getOrDefault("") }
        val freq = decryptedList.filter { it.isNotEmpty() }.groupingBy { it }.eachCount()
        var weak = 0
        var reused = 0
        var strong = 0
        decryptedList.forEach { pw ->
            val isWeak = pw.length < 8 || pw.all { it.isLetter() } || pw.all { it.isDigit() }
            val isReused = (freq[pw] ?: 0) > 1
            if (isWeak) weak++
            if (isReused) reused++
            if (!isWeak && !isReused) strong++
        }
        return PasswordHealthSummary(
            totalCount = entries.size,
            weakCount = weak,
            reusedCount = reused,
            strongCount = strong,
        )
    }

    // ---- Browser Navigation & Tabs ----

    fun submitAddress(input: String, openInNewTab: Boolean = false) {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || trimmed.equals(START_PAGE_URL, ignoreCase = true)) {
            goHome()
            return
        }
        if (!isDirectWebUrl(trimmed)) {
            val activeSearchMode = preferences.value.searchEngine
            if (activeSearchMode == SearchEngine.SWIFT_STUDY) {
                setAnswerMode(AnswerMode.STUDY)
            }
            openAskScreen(trimmed)
            return
        }
        val targetUrl = resolveInputToUrl(trimmed)
        if (targetUrl == START_PAGE_URL) {
            goHome()
            return
        }
        if (openInNewTab) {
            openNewTab(initialUrl = targetUrl)
        } else {
            _uiState.update { state ->
                val updatedTabs = state.tabs.toMutableList()
                val current = updatedTabs.getOrNull(state.activeTabIndex) ?: return@update state
                updatedTabs[state.activeTabIndex] = current.copy(
                    url = targetUrl,
                    title = current.title.ifBlank { targetUrl },
                    isLoading = true,
                    progress = 10,
                    lastUpdated = System.currentTimeMillis(),
                )
                state.copy(
                    tabs = updatedTabs,
                    destination = AppDestination.Browser,
                    backStack = emptyList(),
                    pendingUrlToLoad = targetUrl,
                    pendingUrlToken = state.pendingUrlToken + 1,
                )
            }
        }
    }

    fun goHome() {
        _uiState.update { state ->
            val updatedTabs = state.tabs.toMutableList()
            val current = updatedTabs.getOrNull(state.activeTabIndex) ?: return@update state
            lastRecordedUrlByTab.remove(current.id)
            updatedTabs[state.activeTabIndex] = current.copy(
                url = START_PAGE_URL,
                title = "Start Page",
                isLoading = false,
                progress = 0,
                canGoBack = false,
                canGoForward = false,
                isAppMode = false,
                appName = null,
                lastUpdated = System.currentTimeMillis(),
            )
            state.copy(
                tabs = updatedTabs,
                destination = AppDestination.Browser,
                backStack = emptyList(),
            )
        }
    }

    fun openNewTab(initialUrl: String = START_PAGE_URL, isIncognito: Boolean = false) {
        val newTab = BrowserTab(
            url = initialUrl,
            title = if (initialUrl == START_PAGE_URL) {
                if (isIncognito) "Private Tab" else "Start Page"
            } else {
                "Loading..."
            },
            isLoading = initialUrl != START_PAGE_URL,
            progress = if (initialUrl != START_PAGE_URL) 10 else 0,
            isIncognito = isIncognito,
        )
        _uiState.update { state ->
            val updatedTabs = state.tabs + newTab
            state.copy(
                tabs = updatedTabs,
                activeTabIndex = updatedTabs.lastIndex,
                destination = AppDestination.Browser,
                backStack = emptyList(),
                pendingUrlToLoad = if (initialUrl != START_PAGE_URL) initialUrl else null,
                pendingUrlToken = if (initialUrl != START_PAGE_URL) state.pendingUrlToken + 1 else state.pendingUrlToken,
                snackbarMessage = if (isIncognito && initialUrl == START_PAGE_URL) "Incognito tab opened" else state.snackbarMessage,
            )
        }
    }

    fun toggleDesktopModeForActiveTab() {
        _uiState.update { state ->
            val updatedTabs = state.tabs.toMutableList()
            val current = updatedTabs.getOrNull(state.activeTabIndex) ?: return@update state
            val nextDesktop = !current.isDesktopMode
            updatedTabs[state.activeTabIndex] = current.copy(isDesktopMode = nextDesktop)
            state.copy(
                tabs = updatedTabs,
                pendingReloadToken = if (!current.isStartPage) state.pendingReloadToken + 1 else state.pendingReloadToken,
                snackbarMessage = if (nextDesktop) "Desktop site enabled" else "Mobile site enabled",
            )
        }
    }

    fun translateExtractedText(pageText: String, targetLanguage: String = preferences.value.appLanguage) {
        val tab = uiState.value.activeTab
        if (tab.isStartPage) return
        val clean = pageText.trim()
        val prompt = if (clean.isNotBlank()) {
            "Translate this webpage text clearly into $targetLanguage (keep formatting easy to read):\n$clean"
        } else {
            "Translate the main content of ${tab.url} into $targetLanguage"
        }
        openAskScreen(prompt)
    }

    // ---- World Web Apps Hub ("All Apps Browser Mode") ----

    fun openWebApp(
        name: String,
        url: String,
        desktopPreferred: Boolean = false,
        asAppMode: Boolean = true,
    ) {
        val targetUrl = resolveInputToUrl(url)
        if (targetUrl == START_PAGE_URL) return

        val existingIndex = _uiState.value.tabs.indexOfFirst {
            it.url.equals(targetUrl, ignoreCase = true) && !it.isIncognito
        }
        if (existingIndex >= 0 && asAppMode) {
            _uiState.update { state ->
                val updatedTabs = state.tabs.toMutableList()
                val existing = updatedTabs[existingIndex]
                updatedTabs[existingIndex] = existing.copy(
                    isAppMode = true,
                    appName = name.ifBlank { existing.appName },
                    isDesktopMode = existing.isDesktopMode || desktopPreferred,
                )
                state.copy(
                    tabs = updatedTabs,
                    activeTabIndex = existingIndex,
                    destination = AppDestination.Browser,
                    backStack = emptyList(),
                )
            }
            return
        }

        val appTab = BrowserTab(
            url = targetUrl,
            title = name.ifBlank { "Web App" },
            isLoading = true,
            progress = 10,
            isDesktopMode = desktopPreferred,
            isAppMode = asAppMode,
            appName = if (asAppMode) name.ifBlank { "Web App" } else null,
        )
        _uiState.update { state ->
            val updatedTabs = state.tabs + appTab
            state.copy(
                tabs = updatedTabs,
                activeTabIndex = updatedTabs.lastIndex,
                destination = AppDestination.Browser,
                backStack = emptyList(),
                pendingUrlToLoad = targetUrl,
                pendingUrlToken = state.pendingUrlToken + 1,
            )
        }
    }

    fun openWorldWebApp(app: WorldWebApp, asAppMode: Boolean = true, forceDesktop: Boolean = false) {
        openWebApp(
            name = app.name,
            url = app.url,
            desktopPreferred = forceDesktop || app.desktopPreferred,
            asAppMode = asAppMode,
        )
    }

    fun toggleAppModeForActiveTab() {
        _uiState.update { state ->
            val updatedTabs = state.tabs.toMutableList()
            val current = updatedTabs.getOrNull(state.activeTabIndex) ?: return@update state
            val nextMode = !current.isAppMode
            updatedTabs[state.activeTabIndex] = current.copy(
                isAppMode = nextMode,
                appName = if (nextMode) (current.appName ?: current.title.ifBlank { current.displayHost }) else null,
            )
            state.copy(
                tabs = updatedTabs,
                snackbarMessage = if (nextMode) "Switched to App Mode" else "Switched to Full Browser",
            )
        }
    }

    fun addCustomWebApp(
        name: String,
        url: String,
        category: String,
        desktopPreferred: Boolean,
        colorHex: Long,
        pinToStart: Boolean,
    ) {
        if (url.isBlank()) return
        viewModelScope.launch {
            val id = repository.addCustomWebApp(
                name = name,
                url = url,
                category = category,
                desktopPreferred = desktopPreferred,
                colorHex = colorHex,
            )
            if (pinToStart) {
                repository.togglePinnedWebApp("custom_$id")
            }
            _uiState.update { it.copy(snackbarMessage = "${name.ifBlank { "Web app" }} added to All Apps") }
        }
    }

    fun deleteCustomWebApp(id: Long) {
        viewModelScope.launch {
            repository.deleteCustomWebAppById(id)
            _uiState.update { it.copy(snackbarMessage = "Custom app removed") }
        }
    }

    fun togglePinnedWebApp(appId: String) {
        viewModelScope.launch {
            val wasPinned = preferences.value.pinnedWebAppIds.contains(appId)
            repository.togglePinnedWebApp(appId)
            _uiState.update {
                it.copy(snackbarMessage = if (wasPinned) "Removed from pinned apps" else "Pinned to Start Page")
            }
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { state ->
            if (index !in state.tabs.indices) return@update state
            state.copy(
                activeTabIndex = index,
                destination = AppDestination.Browser,
                backStack = emptyList(),
            )
        }
    }

    fun closeTab(tabId: String) {
        _uiState.update { state ->
            val idx = state.tabs.indexOfFirst { it.id == tabId }
            if (idx < 0) return@update state
            val closedTab = state.tabs[idx]
            lastRecordedUrlByTab.remove(tabId)
            val updated = state.tabs.toMutableList().apply { removeAt(idx) }
            if (updated.isEmpty()) {
                updated.add(BrowserTab())
            }
            val nextIndex = when {
                state.activeTabIndex >= updated.size -> updated.lastIndex
                idx < state.activeTabIndex -> state.activeTabIndex - 1
                else -> state.activeTabIndex
            }.coerceIn(0, updated.lastIndex)
            val nextClosed = if (!closedTab.isIncognito && !closedTab.isStartPage) {
                (listOf(closedTab.copy(isLoading = false, progress = 0)) + state.recentlyClosedTabs).take(10)
            } else {
                state.recentlyClosedTabs
            }
            state.copy(
                tabs = updated,
                activeTabIndex = nextIndex,
                recentlyClosedTabs = nextClosed,
                snackbarMessage = if (!closedTab.isIncognito && !closedTab.isStartPage) "Tab closed" else state.snackbarMessage,
            )
        }
    }

    fun reopenLastClosedTab() {
        _uiState.update { state ->
            val last = state.recentlyClosedTabs.firstOrNull() ?: return@update state
            val restored = last.copy(
                id = java.util.UUID.randomUUID().toString(),
                isLoading = true,
                progress = 10,
                lastUpdated = System.currentTimeMillis(),
            )
            val updated = state.tabs + restored
            state.copy(
                tabs = updated,
                activeTabIndex = updated.lastIndex,
                recentlyClosedTabs = state.recentlyClosedTabs.drop(1),
                destination = AppDestination.Browser,
                backStack = emptyList(),
                pendingUrlToLoad = restored.url,
                pendingUrlToken = state.pendingUrlToken + 1,
                snackbarMessage = "Restored ${restored.displayHost}",
            )
        }
    }

    fun duplicateTab(tabId: String) {
        _uiState.update { state ->
            val source = state.tabs.firstOrNull { it.id == tabId } ?: return@update state
            val copy = source.copy(
                id = java.util.UUID.randomUUID().toString(),
                isPinned = false,
                lastUpdated = System.currentTimeMillis(),
            )
            val updated = state.tabs + copy
            state.copy(
                tabs = updated,
                activeTabIndex = updated.lastIndex,
                destination = AppDestination.Browser,
                backStack = emptyList(),
                pendingUrlToLoad = if (!copy.isStartPage) copy.url else null,
                pendingUrlToken = if (!copy.isStartPage) state.pendingUrlToken + 1 else state.pendingUrlToken,
                snackbarMessage = "Tab duplicated",
            )
        }
    }

    fun togglePinTab(tabId: String) {
        _uiState.update { state ->
            val updated = state.tabs.map { tab ->
                if (tab.id == tabId) tab.copy(isPinned = !tab.isPinned) else tab
            }
            val nowPinned = updated.firstOrNull { it.id == tabId }?.isPinned == true
            state.copy(
                tabs = updated,
                snackbarMessage = if (nowPinned) "Tab pinned to top" else "Tab unpinned",
            )
        }
    }

    fun setTabGroupColor(tabId: String, colorHex: Long?) {
        _uiState.update { state ->
            val updated = state.tabs.map { tab ->
                if (tab.id == tabId) tab.copy(groupColorHex = colorHex) else tab
            }
            state.copy(tabs = updated)
        }
    }

    fun closeAllTabs() {
        val closable = _uiState.value.tabs.filter { !it.isIncognito && !it.isStartPage }
        lastRecordedUrlByTab.clear()
        _uiState.update { state ->
            state.copy(
                tabs = listOf(BrowserTab()),
                activeTabIndex = 0,
                recentlyClosedTabs = (closable + state.recentlyClosedTabs).take(10),
                destination = AppDestination.Browser,
                backStack = emptyList(),
            )
        }
    }

    // ---- Reading List & Offline Webpages ----

    fun savePageToReadingList(
        title: String,
        url: String,
        excerpt: String = "",
        offlineHtml: String = "",
    ) {
        if (url.isBlank() || url == START_PAGE_URL) return
        viewModelScope.launch {
            repository.saveToReadingList(
                title = title,
                url = url,
                excerpt = excerpt,
                offlineHtml = offlineHtml,
            )
            _uiState.update {
                it.copy(
                    snackbarMessage = if (offlineHtml.isNotBlank()) {
                        "Saved to Reading List (Offline ready)"
                    } else {
                        "Saved to Reading List"
                    },
                )
            }
        }
    }

    fun toggleReadingItemRead(id: Long, isRead: Boolean) {
        viewModelScope.launch {
            repository.setReadingItemRead(id, isRead)
        }
    }

    fun deleteReadingItem(id: Long) {
        viewModelScope.launch {
            repository.deleteReadingItemById(id)
            _uiState.update { it.copy(snackbarMessage = "Removed from Reading List") }
        }
    }

    fun clearReadingList() {
        viewModelScope.launch {
            repository.clearReadingList()
            _uiState.update { it.copy(snackbarMessage = "Reading List cleared") }
        }
    }

    fun onWebPageProgress(tabId: String, progress: Int) {
        _uiState.update { state ->
            val idx = state.tabs.indexOfFirst { it.id == tabId }
            if (idx < 0) return@update state
            val updated = state.tabs.toMutableList()
            updated[idx] = updated[idx].copy(
                progress = progress,
                isLoading = progress in 1..99,
            )
            state.copy(tabs = updated)
        }
    }

    fun onWebPageTitle(tabId: String, title: String?) {
        val clean = title?.trim().orEmpty()
        if (clean.isEmpty()) return
        _uiState.update { state ->
            val idx = state.tabs.indexOfFirst { it.id == tabId }
            if (idx < 0) return@update state
            val updated = state.tabs.toMutableList()
            updated[idx] = updated[idx].copy(title = clean)
            state.copy(tabs = updated)
        }
    }

    fun onWebPageStateChanged(
        tabId: String,
        url: String?,
        title: String?,
        canGoBack: Boolean,
        canGoForward: Boolean,
        isFinished: Boolean,
    ) {
        if (url.isNullOrBlank()) return
        val normalizedUrl = if (url == START_PAGE_URL) START_PAGE_URL else url
        _uiState.update { state ->
            val idx = state.tabs.indexOfFirst { it.id == tabId }
            if (idx < 0) return@update state
            val updated = state.tabs.toMutableList()
            val prev = updated[idx]
            val resolvedTitle = when {
                normalizedUrl == START_PAGE_URL -> "Start Page"
                !title.isNullOrBlank() -> title.trim()
                else -> prev.title
            }
            updated[idx] = prev.copy(
                url = normalizedUrl,
                title = resolvedTitle,
                canGoBack = canGoBack,
                canGoForward = canGoForward,
                isLoading = !isFinished,
                progress = if (isFinished) 100 else prev.progress,
                lastUpdated = System.currentTimeMillis(),
            )
            state.copy(tabs = updated)
        }

        val isIncognitoTab = _uiState.value.tabs.firstOrNull { it.id == tabId }?.isIncognito == true
        if (isFinished && normalizedUrl != START_PAGE_URL && !isIncognitoTab) {
            val previousRecorded = lastRecordedUrlByTab[tabId]
            if (previousRecorded != normalizedUrl) {
                lastRecordedUrlByTab[tabId] = normalizedUrl
                viewModelScope.launch {
                    repository.recordHistory(title.orEmpty(), normalizedUrl)
                }
            }
        }
    }

    fun requestReload() {
        _uiState.update { it.copy(pendingReloadToken = it.pendingReloadToken + 1) }
    }

    fun requestWebBack() {
        _uiState.update { it.copy(pendingBackToken = it.pendingBackToken + 1) }
    }

    fun requestWebForward() {
        _uiState.update { it.copy(pendingForwardToken = it.pendingForwardToken + 1) }
    }

    fun toggleBookmarkForCurrentPage() {
        val tab = uiState.value.activeTab
        if (tab.isStartPage) return
        val existing = bookmarks.value.firstOrNull { it.url == tab.url }
        viewModelScope.launch {
            if (existing != null) {
                repository.deleteBookmarkByUrl(tab.url)
                _uiState.update {
                    it.copy(
                        snackbarMessage = "Bookmark removed",
                        lastDeletedBookmark = existing,
                    )
                }
            } else {
                repository.addBookmark(tab.title, tab.url, "Study")
                _uiState.update {
                    it.copy(snackbarMessage = "Bookmark saved", lastDeletedBookmark = null)
                }
            }
        }
    }

    fun addBookmark(title: String, url: String, folder: String) {
        if (url.isBlank()) return
        viewModelScope.launch {
            repository.addBookmark(title, url, folder)
            _uiState.update { it.copy(snackbarMessage = "Bookmark saved") }
        }
    }

    fun deleteBookmark(bookmark: BookmarkEntity) {
        viewModelScope.launch {
            repository.deleteBookmarkById(bookmark.id)
            _uiState.update {
                it.copy(
                    snackbarMessage = "Bookmark removed",
                    lastDeletedBookmark = bookmark,
                )
            }
        }
    }

    fun undoDeleteBookmark() {
        val bookmark = uiState.value.lastDeletedBookmark ?: return
        viewModelScope.launch {
            repository.restoreBookmark(bookmark)
            _uiState.update { it.copy(lastDeletedBookmark = null, snackbarMessage = null) }
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch { repository.deleteHistoryById(id) }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _uiState.update { it.copy(snackbarMessage = "History cleared") }
        }
    }

    fun startDownload(
        url: String,
        contentDisposition: String?,
        mimeType: String?,
        contentLength: Long,
    ) {
        val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
        val context = getApplication<Application>()
        var systemDownloadId = -1L
        val safeMessage = try {
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            if (dm != null && (url.startsWith("https://", true) || url.startsWith("http://", true))) {
                val request = DownloadManager.Request(Uri.parse(url)).apply {
                    setTitle(fileName)
                    setDescription("Swift Browse download")
                    setMimeType(mimeType)
                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
                }
                systemDownloadId = dm.enqueue(request)
                "Download started"
            } else {
                "Download queued"
            }
        } catch (_: Exception) {
            "Download recorded"
        }

        viewModelScope.launch {
            repository.recordDownload(
                fileName = fileName,
                url = url,
                mimeType = mimeType.orEmpty(),
                sizeBytes = contentLength,
                systemDownloadId = systemDownloadId,
            )
            _uiState.update { it.copy(snackbarMessage = safeMessage) }
        }
    }

    fun deleteDownload(id: Long) {
        viewModelScope.launch { repository.deleteDownloadById(id) }
    }

    fun clearAllDownloads() {
        viewModelScope.launch {
            repository.clearDownloads()
            _uiState.update { it.copy(snackbarMessage = "Downloads list cleared") }
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null, lastDeletedBookmark = null) }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    val db = BrowserDatabase.getInstance(application)
                    val prefs = PreferencesRepository(application)
                    val repo = BrowserRepository(db.browserDao(), prefs)
                    return BrowserViewModel(application, repo) as T
                }
            }
        }
    }
}
