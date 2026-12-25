package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.AppDestination
import com.example.data.CuratedWorldWebApps
import com.example.data.ThemeMode
import com.example.data.WorldWebApp
import com.example.data.buildMonogram
import com.example.data.extractDomain
import com.example.ui.BrowserViewModel
import com.example.ui.EXTRA_LAUNCH_APP_NAME
import com.example.ui.EXTRA_LAUNCH_DESKTOP
import com.example.ui.EXTRA_LAUNCH_URL
import com.example.ui.screens.AllAppsScreen
import com.example.ui.screens.AskScreen
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.BrowserScreen
import com.example.ui.screens.CameraLensScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.PasswordsScreen
import com.example.ui.screens.ReadingListScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupScreen
import com.example.ui.screens.SwiftStudioScreen
import com.example.ui.screens.TabsScreen
import com.example.ui.theme.SwiftBrowseTheme
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    private val pendingExternalUrl = mutableStateOf<String?>(null)
    private val pendingShortcutLaunch = mutableStateOf<Triple<String, String, Boolean>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI or Firebase calls.
        configureAppCheck(this, intent)
        consumeLaunchIntent(intent)

        enableEdgeToEdge()
        setContent {
            val viewModel: BrowserViewModel = viewModel(
                factory = BrowserViewModel.factory(application),
            )
            val shortcutLaunch by pendingShortcutLaunch
            LaunchedEffect(shortcutLaunch) {
                val launch = shortcutLaunch ?: return@LaunchedEffect
                viewModel.openWebApp(
                    name = launch.first,
                    url = launch.second,
                    desktopPreferred = launch.third,
                    asAppMode = true,
                )
                pendingShortcutLaunch.value = null
            }
            val externalUrl by pendingExternalUrl
            LaunchedEffect(externalUrl) {
                val url = externalUrl ?: return@LaunchedEffect
                viewModel.submitAddress(url, openInNewTab = true)
                pendingExternalUrl.value = null
            }
            SwiftBrowseApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeLaunchIntent(intent)
    }

    private fun consumeLaunchIntent(incoming: Intent?) {
        if (incoming == null) return
        val launchUrl = incoming.getStringExtra(EXTRA_LAUNCH_URL)
        if (!launchUrl.isNullOrBlank()) {
            val launchName = incoming.getStringExtra(EXTRA_LAUNCH_APP_NAME).orEmpty()
            val launchDesktop = incoming.getBooleanExtra(EXTRA_LAUNCH_DESKTOP, false)
            pendingShortcutLaunch.value = Triple(launchName, launchUrl, launchDesktop)
            incoming.removeExtra(EXTRA_LAUNCH_URL)
            return
        }
        if (incoming.action == Intent.ACTION_VIEW) {
            val data = incoming.data
            val scheme = data?.scheme?.lowercase()
            if (scheme == "http" || scheme == "https") {
                pendingExternalUrl.value = data.toString()
                incoming.data = null
            }
        }
    }
}

@Composable
fun SwiftBrowseApp(viewModel: BrowserViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val passwords by viewModel.passwords.collectAsStateWithLifecycle()
    val customWebApps by viewModel.customWebApps.collectAsStateWithLifecycle()
    val studioProjects by viewModel.studioProjects.collectAsStateWithLifecycle()
    val readingList by viewModel.readingList.collectAsStateWithLifecycle()
    val passwordHealth = remember(passwords) { viewModel.computePasswordHealth(passwords) }

    val allWorldApps = remember(customWebApps) {
        customWebApps.map { entity ->
            WorldWebApp(
                id = "custom_${entity.id}",
                name = entity.name,
                url = entity.url,
                category = entity.category,
                monogram = buildMonogram(entity.name),
                color = Color(entity.colorHex),
                description = extractDomain(entity.url),
                region = "Custom",
                desktopPreferred = entity.desktopPreferred,
                isCustom = true,
            )
        } + CuratedWorldWebApps
    }
    val pinnedApps = remember(allWorldApps, preferences.pinnedWebAppIds) {
        allWorldApps.filter { preferences.pinnedWebAppIds.contains(it.id) }
            .ifEmpty { CuratedWorldWebApps.take(8) }
    }

    val isSystemDark = isSystemInDarkTheme()
    val isDarkMode = when (preferences.themeMode) {
        ThemeMode.SYSTEM -> isSystemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = if (uiState.lastDeletedBookmark != null) "Undo" else null,
            duration = SnackbarDuration.Short,
        )
        if (result == SnackbarResult.ActionPerformed) {
            viewModel.undoDeleteBookmark()
        } else {
            viewModel.consumeSnackbar()
        }
    }

    SwiftBrowseTheme(darkTheme = isDarkMode) {
        Box(modifier = Modifier.fillMaxSize()) {
            Crossfade(
                targetState = uiState.destination,
                label = "swift_browse_destination",
            ) { destination ->
                when (destination) {
                    AppDestination.Setup -> SetupScreen(
                        themeMode = preferences.themeMode,
                        searchEngine = preferences.searchEngine,
                        onSelectTheme = viewModel::setThemeMode,
                        onSelectSearchEngine = viewModel::setSearchEngine,
                        onCompleteSetup = viewModel::completeSetup,
                    )

                    AppDestination.Browser -> BrowserScreen(
                        uiState = uiState,
                        preferences = preferences,
                        pinnedApps = pinnedApps,
                        totalAppsCount = allWorldApps.size,
                        bookmarks = bookmarks,
                        historyCount = history.size,
                        downloadsCount = downloads.size,
                        passwordsCount = passwords.size,
                        readingListCount = readingList.size,
                        studioProjectsCount = studioProjects.size,
                        savedPasswords = passwords,
                        onDecryptPassword = viewModel::decryptPassword,
                        isDarkMode = isDarkMode,
                        onToggleDarkMode = { viewModel.toggleDarkModeQuickly(isDarkMode) },
                        onToggleAdBlock = { viewModel.setAdBlockEnabled(!preferences.adBlockEnabled) },
                        onToggleForceDarkWeb = { viewModel.setForceDarkWebEnabled(!preferences.forceDarkWebEnabled) },
                        onToggleAddressBarBottom = { viewModel.setAddressBarAtBottom(!preferences.addressBarAtBottom) },
                        onAdBlocked = viewModel::incrementBlockedAds,
                        onSaveToReadingList = viewModel::savePageToReadingList,
                        onSearchSubmit = { query -> viewModel.submitAddress(query) },
                        onAskQuestion = { prompt -> viewModel.openAskScreen(prompt) },
                        onOpenStudio = { viewModel.openStudio() },
                        onOpenLens = { viewModel.navigateTo(AppDestination.Lens) },
                        onOpenAllApps = { viewModel.openAllApps("All") },
                        onOpenConsoles = { viewModel.openAllApps("Consoles") },
                        onOpenWebApp = { app -> viewModel.openWorldWebApp(app) },
                        onOpenUrl = { url, newTab -> viewModel.submitAddress(url, openInNewTab = newTab) },
                        onGoHome = viewModel::goHome,
                        onReload = viewModel::requestReload,
                        onRequestBack = viewModel::requestWebBack,
                        onRequestForward = viewModel::requestWebForward,
                        onToggleBookmark = viewModel::toggleBookmarkForCurrentPage,
                        onSaveLoginForCurrentPage = viewModel::openPasswordsForCurrentPage,
                        onNewIncognitoTab = { viewModel.openNewTab(isIncognito = true) },
                        onToggleDesktopMode = viewModel::toggleDesktopModeForActiveTab,
                        onToggleAppMode = viewModel::toggleAppModeForActiveTab,
                        onTranslatePageText = { text -> viewModel.translateExtractedText(text) },
                        onSetTextZoom = viewModel::setTextZoomPercent,
                        onClearBrowsingData = viewModel::clearSelectedBrowsingData,
                        onSelectSearchEngine = viewModel::setSearchEngine,
                        onSelectAppLanguage = viewModel::setAppLanguage,
                        onNavigate = viewModel::navigateTo,
                        onOpenSetupGuide = viewModel::openSetupGuide,
                        onWebProgress = viewModel::onWebPageProgress,
                        onWebTitle = viewModel::onWebPageTitle,
                        onWebStateChanged = viewModel::onWebPageStateChanged,
                        onStartDownload = viewModel::startDownload,
                        onNotify = viewModel::showMessage,
                    )

                    AppDestination.Tabs -> TabsScreen(
                        tabs = uiState.tabs,
                        activeTabIndex = uiState.activeTabIndex,
                        recentlyClosedCount = uiState.recentlyClosedTabs.size,
                        onSelectTab = viewModel::selectTab,
                        onCloseTab = viewModel::closeTab,
                        onDuplicateTab = viewModel::duplicateTab,
                        onTogglePinTab = viewModel::togglePinTab,
                        onSetTabGroupColor = viewModel::setTabGroupColor,
                        onReopenClosedTab = viewModel::reopenLastClosedTab,
                        onCloseAll = viewModel::closeAllTabs,
                        onNewTab = { isIncognito -> viewModel.openNewTab(isIncognito = isIncognito) },
                        onBack = viewModel::navigateBack,
                    )

                    AppDestination.Bookmarks -> BookmarksScreen(
                        bookmarks = bookmarks,
                        onOpenUrl = { url -> viewModel.submitAddress(url) },
                        onAddBookmark = viewModel::addBookmark,
                        onDeleteBookmark = viewModel::deleteBookmark,
                        onBack = viewModel::navigateBack,
                    )

                    AppDestination.ReadingList -> ReadingListScreen(
                        items = readingList,
                        onOpenLiveUrl = { url -> viewModel.submitAddress(url) },
                        onToggleRead = viewModel::toggleReadingItemRead,
                        onDelete = viewModel::deleteReadingItem,
                        onClearAll = viewModel::clearReadingList,
                        onBack = viewModel::navigateBack,
                    )

                    AppDestination.History -> HistoryScreen(
                        history = history,
                        onOpenUrl = { url -> viewModel.submitAddress(url) },
                        onDeleteItem = viewModel::deleteHistoryEntry,
                        onClearAll = viewModel::clearAllHistory,
                        onBack = viewModel::navigateBack,
                    )

                    AppDestination.Downloads -> DownloadsScreen(
                        downloads = downloads,
                        onDeleteDownload = viewModel::deleteDownload,
                        onClearAll = viewModel::clearAllDownloads,
                        onBack = viewModel::navigateBack,
                    )

                    AppDestination.Passwords -> PasswordsScreen(
                        passwords = passwords,
                        healthSummary = passwordHealth,
                        prefillTitle = uiState.prefillPasswordTitle,
                        prefillUrl = uiState.prefillPasswordUrl,
                        onConsumePrefill = viewModel::consumePasswordPrefill,
                        onDecrypt = viewModel::decryptPassword,
                        onSavePassword = viewModel::savePassword,
                        onDeletePassword = viewModel::deletePassword,
                        onOpenSite = { url -> viewModel.submitAddress(url) },
                        onNotify = viewModel::showMessage,
                        onBack = viewModel::navigateBack,
                    )

                    AppDestination.Ask -> AskScreen(
                        messages = uiState.answerMessages,
                        answerMode = uiState.answerMode,
                        aiStyle = uiState.aiStyle,
                        appLanguage = preferences.appLanguage,
                        isAnswering = uiState.isAnswering,
                        lastAskedQuery = uiState.lastAskedQuery,
                        onSelectMode = viewModel::setAnswerMode,
                        onSelectAiStyle = viewModel::setAiStyle,
                        onSelectAppLanguage = viewModel::setAppLanguage,
                        onAskQuestion = { question, bitmap ->
                            viewModel.askQuestion(
                                rawQuestion = question,
                                navigateIfNeeded = false,
                                attachedImage = bitmap,
                            )
                        },
                        onOpenLens = { viewModel.navigateTo(AppDestination.Lens) },
                        onOpenStudio = { viewModel.openStudio() },
                        onCopyMessage = viewModel::showMessage,
                        onClearAnswers = viewModel::clearAnswers,
                        onBack = viewModel::navigateBack,
                    )

                    AppDestination.Studio -> SwiftStudioScreen(
                        projectTitle = uiState.studioProjectTitle,
                        activeProjectId = uiState.studioActiveProjectId,
                        htmlCode = uiState.studioHtmlCode,
                        messages = uiState.studioMessages,
                        savedProjects = studioProjects,
                        activeTab = uiState.studioActiveTab,
                        appLanguage = preferences.appLanguage,
                        isGenerating = uiState.studioIsGenerating,
                        streamCharCount = uiState.studioStreamCharCount,
                        errorMessage = uiState.studioError,
                        onSelectTab = viewModel::setStudioTab,
                        onSelectAppLanguage = viewModel::setAppLanguage,
                        onGenerate = viewModel::generateStudioApp,
                        onNewProject = viewModel::createNewStudioProject,
                        onSelectProject = viewModel::loadStudioProject,
                        onDeleteProject = viewModel::deleteStudioProject,
                        onRenameProject = viewModel::renameStudioProject,
                        onUpdateCode = viewModel::updateStudioCode,
                        onNotify = viewModel::showMessage,
                        onBack = viewModel::navigateBack,
                    )

                    AppDestination.Lens -> CameraLensScreen(
                        mode = uiState.lensMode,
                        targetLanguage = uiState.lensTargetLanguage,
                        capturedBitmap = uiState.lensCapturedBitmap,
                        resultText = uiState.lensResultText,
                        isAnalyzing = uiState.lensIsAnalyzing,
                        errorMessage = uiState.lensError,
                        onSelectMode = viewModel::setLensMode,
                        onSelectLanguage = viewModel::setLensTargetLanguage,
                        onAnalyzeBitmap = { bitmap -> viewModel.analyzeLensBitmap(bitmap) },
                        onResetLens = viewModel::resetLens,
                        onSearchOnWeb = { query -> viewModel.submitAddress(query) },
                        onAskFollowUp = { prompt -> viewModel.openAskScreen(prompt) },
                        onNotify = viewModel::showMessage,
                        onBack = viewModel::navigateBack,
                    )

                    AppDestination.AllApps -> AllAppsScreen(
                        customApps = customWebApps,
                        pinnedAppIds = preferences.pinnedWebAppIds,
                        onOpenApp = { app, appMode, forceDesktop ->
                            viewModel.openWorldWebApp(app, asAppMode = appMode, forceDesktop = forceDesktop)
                        },
                        onOpenCustomUrl = { name, url ->
                            viewModel.openWebApp(name = name, url = url, asAppMode = true)
                        },
                        onAddCustomApp = viewModel::addCustomWebApp,
                        onDeleteCustomApp = viewModel::deleteCustomWebApp,
                        onTogglePinApp = viewModel::togglePinnedWebApp,
                        onNotify = viewModel::showMessage,
                        onBack = viewModel::navigateBack,
                        initialCategory = uiState.allAppsInitialCategory,
                    )

                    AppDestination.Settings -> SettingsScreen(
                        preferences = preferences,
                        bookmarksCount = bookmarks.size,
                        readingListCount = readingList.size,
                        blockedAdsTotal = uiState.blockedAdsTotal,
                        historyCount = history.size,
                        downloadsCount = downloads.size,
                        passwordsCount = passwords.size,
                        onSelectTheme = viewModel::setThemeMode,
                        onSelectSearchEngine = viewModel::setSearchEngine,
                        onSelectAppLanguage = viewModel::setAppLanguage,
                        onToggleJavaScript = viewModel::setJavaScriptEnabled,
                        onToggleOpenInNewTab = viewModel::setOpenShortcutsInNewTab,
                        onToggleBlockPopups = viewModel::setBlockPopups,
                        onToggleSafeBrowsing = viewModel::setSafeBrowsingEnabled,
                        onToggleAdBlock = viewModel::setAdBlockEnabled,
                        onToggleForceDarkWeb = viewModel::setForceDarkWebEnabled,
                        onToggleAddressBarBottom = viewModel::setAddressBarAtBottom,
                        onToggleBlockThirdPartyCookies = viewModel::setBlockThirdPartyCookies,
                        onSetTextZoom = viewModel::setTextZoomPercent,
                        onClearBrowsingData = viewModel::clearSelectedBrowsingData,
                        onOpenSetupGuide = viewModel::openSetupGuide,
                        onNavigate = viewModel::navigateTo,
                        onBack = viewModel::navigateBack,
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 72.dp, start = 16.dp, end = 16.dp),
            )
        }
    }
}
