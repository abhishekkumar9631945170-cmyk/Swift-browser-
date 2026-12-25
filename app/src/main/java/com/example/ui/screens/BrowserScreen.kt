package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Message
import android.print.PrintAttributes
import android.print.PrintManager
import android.speech.RecognizerIntent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream
import java.text.DateFormat
import androidx.core.content.ContextCompat
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PublicOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.AdBlockFilter
import com.example.data.AppDestination
import com.example.data.BrowserPreferences
import com.example.data.BrowserTab
import com.example.data.START_PAGE_URL
import com.example.data.SearchEngine
import com.example.data.SslCertInfo
import com.example.data.WorldWebApp
import com.example.data.extractDomain
import com.example.data.localizedStringsFor
import com.example.data.local.BookmarkEntity
import com.example.data.local.SavedPasswordEntity
import com.example.ui.BrowserUiState
import com.example.ui.components.GlobalLanguagePickerSheet
import com.example.ui.components.TabCountButton
import com.example.ui.pinWebAppShortcut
import org.json.JSONTokener

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

private val IncognitoChromeColor = Color(0xFF131823)
private val IncognitoBorderColor = Color(0xFF2E374D)
private val IncognitoFieldColor = Color(0xFF1D2434)
private val IncognitoMutedColor = Color(0xFF94A3B8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    uiState: BrowserUiState,
    preferences: BrowserPreferences,
    pinnedApps: List<WorldWebApp>,
    totalAppsCount: Int,
    bookmarks: List<BookmarkEntity>,
    historyCount: Int,
    downloadsCount: Int,
    passwordsCount: Int,
    readingListCount: Int = 0,
    studioProjectsCount: Int,
    savedPasswords: List<SavedPasswordEntity>,
    onDecryptPassword: (String) -> String,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onToggleAdBlock: () -> Unit = {},
    onToggleForceDarkWeb: () -> Unit = {},
    onToggleAddressBarBottom: () -> Unit = {},
    onAdBlocked: () -> Unit = {},
    onSaveToReadingList: (title: String, url: String, excerpt: String, offlineHtml: String) -> Unit = { _, _, _, _ -> },
    onSearchSubmit: (String) -> Unit,
    onAskQuestion: (String?) -> Unit,
    onOpenStudio: () -> Unit,
    onOpenLens: () -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenConsoles: () -> Unit,
    onOpenWebApp: (WorldWebApp) -> Unit,
    onOpenUrl: (String, Boolean) -> Unit,
    onGoHome: () -> Unit,
    onReload: () -> Unit,
    onRequestBack: () -> Unit,
    onRequestForward: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSaveLoginForCurrentPage: () -> Unit,
    onNewIncognitoTab: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleAppMode: () -> Unit,
    onTranslatePageText: (String) -> Unit,
    onSetTextZoom: (Int) -> Unit,
    onClearBrowsingData: (Boolean, Boolean, Boolean) -> Unit,
    onSelectSearchEngine: (SearchEngine) -> Unit,
    onSelectAppLanguage: (String) -> Unit,
    onNavigate: (AppDestination) -> Unit,
    onOpenSetupGuide: () -> Unit,
    onWebProgress: (String, Int) -> Unit,
    onWebTitle: (String, String?) -> Unit,
    onWebStateChanged: (String, String?, String?, Boolean, Boolean, Boolean) -> Unit,
    onStartDownload: (String, String?, String?, Long) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeTab = uiState.activeTab
    val isIncognito = activeTab.isIncognito
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    var showMenuSheet by remember { mutableStateOf(false) }
    var showEngineSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var showAutofillSheet by remember { mutableStateOf(false) }
    var showSslDialog by remember { mutableStateOf(false) }
    var showReaderSheet by remember { mutableStateOf(false) }
    var readerArticleText by remember { mutableStateOf("") }
    var fullscreenVideoView by remember { mutableStateOf<View?>(null) }
    var fullscreenCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }
    var pageErrorMessage by remember(activeTab.id) { mutableStateOf<String?>(null) }
    var pendingFileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }

    // Zero-permission Android document/photo picker for sign-up, KYC, and form uploads
    val fileChooserLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        pendingFileCallback?.onReceiveValue(if (uris.isNotEmpty()) uris.toTypedArray() else null)
        pendingFileCallback = null
    }

    val activeDomain = remember(activeTab.url) { extractDomain(activeTab.url) }
    val matchingLogins = remember(savedPasswords, activeDomain, activeTab.isStartPage) {
        if (activeTab.isStartPage) {
            emptyList()
        } else {
            savedPasswords.filter { entry ->
                val entryDomain = extractDomain(entry.siteUrl)
                entryDomain.equals(activeDomain, ignoreCase = true) ||
                    activeDomain.endsWith(".$entryDomain", ignoreCase = true) ||
                    entryDomain.endsWith(".$activeDomain", ignoreCase = true)
            }
        }
    }

    // Find in Page state
    var showFindBar by remember(activeTab.id) { mutableStateOf(false) }
    var findQuery by remember(activeTab.id) { mutableStateOf("") }
    var findMatchIndex by remember(activeTab.id) { mutableIntStateOf(0) }
    var findMatchCount by remember(activeTab.id) { mutableIntStateOf(0) }

    val webViews = remember { mutableStateMapOf<String, WebView>() }

    // Voice search launcher shared by Start Page & Active Address Bar
    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotEmpty()) {
                focusManager.clearFocus()
                onSearchSubmit(spoken)
            }
        }
    }

    val launchVoiceSearch: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Search or speak a website")
        }
        try {
            voiceSearchLauncher.launch(intent)
        } catch (_: Exception) {
            onNotify("Voice search unavailable on this device")
        }
    }

    // Clean up closed tabs' WebViews
    val activeIds = uiState.tabs.map { it.id }.toSet()
    LaunchedEffect(activeIds) {
        val staleIds = webViews.keys.filter { it !in activeIds }
        staleIds.forEach { id ->
            webViews.remove(id)?.destroy()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViews.values.forEach { it.destroy() }
            webViews.clear()
        }
    }

    BackHandler(enabled = fullscreenVideoView != null || showFindBar || !activeTab.isStartPage) {
        if (fullscreenVideoView != null) {
            fullscreenCallback?.onCustomViewHidden()
            fullscreenVideoView = null
            fullscreenCallback = null
        } else if (showFindBar) {
            showFindBar = false
            findQuery = ""
            webViews[activeTab.id]?.clearMatches()
        } else {
            val webView = webViews[activeTab.id]
            if (webView != null && webView.canGoBack()) {
                webView.goBack()
            } else {
                onGoHome()
            }
        }
    }

    // Handle imperative toolbar actions on active WebView
    LaunchedEffect(uiState.pendingUrlToken) {
        val url = uiState.pendingUrlToLoad
        if (uiState.pendingUrlToken > 0 && !url.isNullOrBlank()) {
            webViews[activeTab.id]?.loadUrl(url)
        }
    }
    LaunchedEffect(uiState.pendingReloadToken) {
        if (uiState.pendingReloadToken > 0) {
            webViews[activeTab.id]?.reload()
        }
    }
    LaunchedEffect(uiState.pendingBackToken) {
        if (uiState.pendingBackToken > 0) {
            val wv = webViews[activeTab.id]
            if (wv != null && wv.canGoBack()) wv.goBack() else onGoHome()
        }
    }
    LaunchedEffect(uiState.pendingForwardToken) {
        if (uiState.pendingForwardToken > 0) {
            val wv = webViews[activeTab.id]
            if (wv != null && wv.canGoForward()) wv.goForward()
        }
    }

    val isBookmarked = bookmarks.any { it.url == activeTab.url }
    val toolbarSurface = if (isIncognito) IncognitoChromeColor else MaterialTheme.colorScheme.surface
    val toolbarBorder = if (isIncognito) IncognitoBorderColor else MaterialTheme.colorScheme.outlineVariant
    val toolbarIconTint = if (isIncognito) Color.White else MaterialTheme.colorScheme.onSurface

    val printCurrentPageAsPdf: () -> Unit = {
        val wv = webViews[activeTab.id]
        if (wv == null || activeTab.isStartPage) {
            onNotify("Open a webpage first to save as PDF")
        } else {
            try {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                val jobName = (activeTab.title.ifBlank { "Swift Browse Page" }).take(40)
                val adapter = wv.createPrintDocumentAdapter(jobName)
                printManager?.print(jobName, adapter, PrintAttributes.Builder().build())
                    ?: onNotify("Print service unavailable on this device")
            } catch (_: Exception) {
                onNotify("Could not open PDF/print dialog")
            }
        }
    }

    val summarizeCurrentPage: () -> Unit = {
        val wv = webViews[activeTab.id]
        if (wv == null || activeTab.isStartPage) {
            onNotify("Open a webpage first to summarize")
        } else {
            try {
                wv.evaluateJavascript(
                    "(function(){ return document.body ? document.body.innerText.slice(0, 6000) : ''; })();",
                ) { rawResult ->
                    val extracted = try {
                        val parsed = JSONTokener(rawResult ?: "\"\"").nextValue()
                        (parsed as? String).orEmpty().trim()
                    } catch (_: Exception) {
                        ""
                    }
                    if (extracted.isNotBlank()) {
                        onAskQuestion("Summarize this webpage clearly in short bullet points:\n$extracted")
                    } else {
                        onAskQuestion("Summarize the main topic of ${activeTab.url}")
                    }
                }
            } catch (_: Exception) {
                onAskQuestion("Summarize the main topic of ${activeTab.url}")
            }
        }
    }

    val translateCurrentPage: () -> Unit = {
        val wv = webViews[activeTab.id]
        if (wv == null || activeTab.isStartPage) {
            onNotify("Open a webpage first to translate")
        } else {
            try {
                wv.evaluateJavascript(
                    "(function(){ return document.body ? document.body.innerText.slice(0, 6000) : ''; })();",
                ) { rawResult ->
                    val extracted = try {
                        val parsed = JSONTokener(rawResult ?: "\"\"").nextValue()
                        (parsed as? String).orEmpty().trim()
                    } catch (_: Exception) {
                        ""
                    }
                    onTranslatePageText(extracted)
                }
            } catch (_: Exception) {
                onTranslatePageText("")
            }
        }
    }

    val openReaderMode: () -> Unit = {
        val wv = webViews[activeTab.id]
        if (wv == null || activeTab.isStartPage) {
            onNotify("Open an article first to use Reader Mode")
        } else {
            try {
                wv.evaluateJavascript(
                    """
                    (function() {
                        var article = document.querySelector('article') || document.querySelector('main') || document.body;
                        return article ? article.innerText.slice(0, 12000) : '';
                    })();
                    """.trimIndent(),
                ) { rawResult ->
                    val parsed = try {
                        val v = JSONTokener(rawResult ?: "\"\"").nextValue()
                        (v as? String).orEmpty().trim()
                    } catch (_: Exception) {
                        ""
                    }
                    readerArticleText = parsed
                    showReaderSheet = true
                }
            } catch (_: Exception) {
                readerArticleText = ""
                showReaderSheet = true
            }
        }
    }

    val saveCurrentPageOffline: () -> Unit = {
        val wv = webViews[activeTab.id]
        if (wv == null || activeTab.isStartPage) {
            onNotify("Open a webpage first to save for later")
        } else {
            val targetTitle = activeTab.title.ifBlank { activeTab.displayHost }
            val targetUrl = activeTab.url
            try {
                wv.evaluateJavascript(
                    """
                    (function() {
                        var text = document.body ? document.body.innerText.replace(/\s+/g, ' ').trim().slice(0, 320) : '';
                        var html = document.documentElement ? document.documentElement.outerHTML.slice(0, 260000) : '';
                        return JSON.stringify({ excerpt: text, html: html });
                    })();
                    """.trimIndent(),
                ) { rawResult ->
                    var excerpt = ""
                    var html = ""
                    try {
                        val jsonStr = JSONTokener(rawResult ?: "\"\"").nextValue() as? String
                        if (!jsonStr.isNullOrBlank()) {
                            val obj = org.json.JSONObject(jsonStr)
                            excerpt = obj.optString("excerpt", "")
                            html = obj.optString("html", "")
                        }
                    } catch (_: Exception) {
                    }
                    onSaveToReadingList(targetTitle, targetUrl, excerpt, html)
                }
            } catch (_: Exception) {
                onSaveToReadingList(targetTitle, targetUrl, "", "")
            }
        }
    }

    val addressBarContent: @Composable () -> Unit = {
        if (!activeTab.isStartPage) {
            if (activeTab.isAppMode) {
                AppModeTopBar(
                    tab = activeTab,
                    onBack = onRequestBack,
                    onReloadOrStop = {
                        val wv = webViews[activeTab.id]
                        if (activeTab.isLoading) wv?.stopLoading() else onReload()
                    },
                    onPinShortcut = {
                        val label = activeTab.appName ?: activeTab.title.ifBlank { activeTab.displayHost }
                        val pinned = pinWebAppShortcut(
                            context = context,
                            id = activeTab.displayHost.replace('.', '_'),
                            appName = label,
                            url = activeTab.url,
                            desktopPreferred = activeTab.isDesktopMode,
                        )
                        onNotify(
                            if (pinned) "Shortcut requested for $label"
                            else "Home screen pinning not supported on this launcher",
                        )
                    },
                    onOpenMenu = { showMenuSheet = true },
                )
            } else {
                ActiveAddressBar(
                    tab = activeTab,
                    isBookmarked = isBookmarked,
                    onSubmit = { input ->
                        focusManager.clearFocus()
                        onSearchSubmit(input)
                    },
                    onVoiceSearch = launchVoiceSearch,
                    onReloadOrStop = {
                        val wv = webViews[activeTab.id]
                        if (activeTab.isLoading) wv?.stopLoading() else onReload()
                    },
                    onToggleBookmark = onToggleBookmark,
                    onSecurityClick = { showSslDialog = true },
                )
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isIncognito) Color(0xFF0B0E14) else MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        // Top Chrome: Standalone App Mode Header vs Regular Omnibox Address Bar
        if (!activeTab.isStartPage) {
            if (!preferences.addressBarAtBottom) {
                addressBarContent()
            }

            if (isIncognito) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(IncognitoChromeColor)
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = IncognitoMutedColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.incognito_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = IncognitoMutedColor,
                    )
                }
            }

            AnimatedVisibility(
                visible = activeTab.isLoading && activeTab.progress in 1..99,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                LinearProgressIndicator(
                    progress = { (activeTab.progress / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = if (isIncognito) IncognitoMutedColor else MaterialTheme.colorScheme.primary,
                    trackColor = if (isIncognito) IncognitoFieldColor else MaterialTheme.colorScheme.surfaceContainerHigh,
                )
            }

            AnimatedVisibility(visible = matchingLogins.isNotEmpty() && !showFindBar) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showAutofillSheet = true }
                        .testTag("autofill_available_banner"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (matchingLogins.size == 1) {
                                "Saved login for ${matchingLogins.first().username} • Tap to fill"
                            } else {
                                "${matchingLogins.size} saved logins for $activeDomain • Tap to fill"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            AnimatedVisibility(visible = showFindBar) {
                FindInPageBar(
                    query = findQuery,
                    matchIndex = findMatchIndex,
                    matchCount = findMatchCount,
                    onQueryChange = { newQuery ->
                        findQuery = newQuery
                        val wv = webViews[activeTab.id]
                        if (newQuery.isEmpty()) {
                            wv?.clearMatches()
                            findMatchIndex = 0
                            findMatchCount = 0
                        } else {
                            wv?.findAllAsync(newQuery)
                        }
                    },
                    onFindPrev = { webViews[activeTab.id]?.findNext(false) },
                    onFindNext = { webViews[activeTab.id]?.findNext(true) },
                    onClose = {
                        showFindBar = false
                        findQuery = ""
                        findMatchIndex = 0
                        findMatchCount = 0
                        webViews[activeTab.id]?.clearMatches()
                    },
                )
            }
        }

        // Main Content Area (Start Page vs Live WebView)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            if (activeTab.isStartPage) {
                StartPageContent(
                    searchEngine = preferences.searchEngine,
                    appLanguage = preferences.appLanguage,
                    pinnedApps = pinnedApps,
                    totalAppsCount = totalAppsCount,
                    bookmarks = bookmarks,
                    historyCount = historyCount,
                    downloadsCount = downloadsCount,
                    passwordsCount = passwordsCount,
                    readingListCount = readingListCount,
                    blockedAdsTotal = uiState.blockedAdsTotal,
                    studioProjectsCount = studioProjectsCount,
                    isDarkMode = isDarkMode,
                    isIncognito = isIncognito,
                    openShortcutsInNewTab = preferences.openShortcutsInNewTab,
                    onToggleDarkMode = onToggleDarkMode,
                    onOpenLanguagePicker = { showLanguageSheet = true },
                    onSearchSubmit = onSearchSubmit,
                    onVoiceSearch = launchVoiceSearch,
                    onAskQuestion = onAskQuestion,
                    onOpenStudio = onOpenStudio,
                    onOpenLens = onOpenLens,
                    onOpenAllApps = onOpenAllApps,
                    onOpenConsoles = onOpenConsoles,
                    onOpenWebApp = onOpenWebApp,
                    onOpenUrl = onOpenUrl,
                    onOpenBookmarks = { onNavigate(AppDestination.Bookmarks) },
                    onOpenReadingList = { onNavigate(AppDestination.ReadingList) },
                    onOpenHistory = { onNavigate(AppDestination.History) },
                    onOpenDownloads = { onNavigate(AppDestination.Downloads) },
                    onOpenPasswords = { onNavigate(AppDestination.Passwords) },
                    onOpenSettings = { onNavigate(AppDestination.Settings) },
                    onNotify = onNotify,
                )
            } else {
                TabWebViewHost(
                    tab = activeTab,
                    preferences = preferences,
                    isDarkMode = isDarkMode,
                    webViews = webViews,
                    onAdBlocked = onAdBlocked,
                    onShowFullscreenView = { view, callback ->
                        fullscreenVideoView = view
                        fullscreenCallback = callback
                    },
                    onHideFullscreenView = {
                        fullscreenVideoView = null
                        fullscreenCallback = null
                    },
                    onProgress = { progress -> onWebProgress(activeTab.id, progress) },
                    onTitle = { title -> onWebTitle(activeTab.id, title) },
                    onStateChanged = { url, title, back, forward, finished ->
                        if (!finished) pageErrorMessage = null
                        onWebStateChanged(activeTab.id, url, title, back, forward, finished)
                    },
                    onFindResult = { ordinal, count ->
                        findMatchIndex = ordinal
                        findMatchCount = count
                    },
                    onOpenPopupUrl = { popupUrl ->
                        onOpenUrl(popupUrl, true)
                    },
                    onRequestFileChooser = { callback, acceptTypes ->
                        pendingFileCallback?.onReceiveValue(null)
                        pendingFileCallback = callback
                        val mimeTypes = acceptTypes
                            ?.filter { it.isNotBlank() }
                            ?.toTypedArray()
                            ?.takeIf { it.isNotEmpty() }
                            ?: arrayOf("*/*")
                        try {
                            fileChooserLauncher.launch(mimeTypes)
                            true
                        } catch (_: Exception) {
                            pendingFileCallback = null
                            onNotify("File picker unavailable")
                            false
                        }
                    },
                    onError = { errorText -> pageErrorMessage = errorText },
                    onDownload = onStartDownload,
                )

                val err = pageErrorMessage
                if (err != null) {
                    PageLoadErrorOverlay(
                        domain = activeTab.displayHost,
                        errorMessage = err,
                        onRetry = {
                            pageErrorMessage = null
                            onReload()
                        },
                        onGoHome = {
                            pageErrorMessage = null
                            onGoHome()
                        },
                        onAsk = {
                            pageErrorMessage = null
                            onAskQuestion("Tell me about ${activeTab.displayHost}")
                        },
                    )
                }
            }
        }

        if (!activeTab.isStartPage && preferences.addressBarAtBottom) {
            addressBarContent()
        }

        // Bottom Sleek Browser Toolbar respecting system navigation bar insets
        Surface(
            color = toolbarSurface,
            tonalElevation = if (isIncognito) 0.dp else 3.dp,
            border = BorderStroke(0.5.dp, toolbarBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(60.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onRequestBack,
                    enabled = !activeTab.isStartPage,
                    modifier = Modifier.testTag("toolbar_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = if (!activeTab.isStartPage) toolbarIconTint
                        else toolbarIconTint.copy(alpha = 0.35f),
                    )
                }

                IconButton(
                    onClick = onRequestForward,
                    enabled = activeTab.canGoForward,
                    modifier = Modifier.testTag("toolbar_forward_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = stringResource(R.string.cd_forward),
                        tint = if (activeTab.canGoForward) toolbarIconTint
                        else toolbarIconTint.copy(alpha = 0.35f),
                    )
                }

                IconButton(
                    onClick = onGoHome,
                    modifier = Modifier.testTag("toolbar_home_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                when {
                                    isIncognito -> IncognitoFieldColor
                                    activeTab.isStartPage -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainer
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isIncognito) Icons.Rounded.Shield else Icons.Rounded.Home,
                            contentDescription = stringResource(R.string.cd_home),
                            tint = when {
                                isIncognito -> Color(0xFFCBD5E1)
                                activeTab.isStartPage -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                TabCountButton(
                    count = uiState.tabs.size,
                    onClick = { onNavigate(AppDestination.Tabs) },
                )

                IconButton(
                    onClick = { showMenuSheet = true },
                    modifier = Modifier.testTag("toolbar_menu_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.cd_menu),
                        tint = toolbarIconTint,
                    )
                }
            }
        }
    }

    if (showMenuSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMenuSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            BrowserMenuSheetContent(
                isStartPage = activeTab.isStartPage,
                isIncognito = isIncognito,
                isAppMode = activeTab.isAppMode,
                isBookmarked = isBookmarked,
                canGoForward = activeTab.canGoForward,
                isDesktopMode = activeTab.isDesktopMode,
                isDarkMode = isDarkMode,
                adBlockEnabled = preferences.adBlockEnabled,
                blockedAdsTotal = uiState.blockedAdsTotal,
                forceDarkWebEnabled = preferences.forceDarkWebEnabled,
                addressBarAtBottom = preferences.addressBarAtBottom,
                textZoomPercent = preferences.textZoomPercent,
                searchEngine = preferences.searchEngine,
                appLanguage = preferences.appLanguage,
                onToggleDarkMode = onToggleDarkMode,
                onToggleAdBlock = onToggleAdBlock,
                onToggleForceDarkWeb = onToggleForceDarkWeb,
                onToggleAddressBarBottom = onToggleAddressBarBottom,
                onOpenSslInfo = {
                    showMenuSheet = false
                    showSslDialog = true
                },
                onOpenReaderMode = {
                    showMenuSheet = false
                    openReaderMode()
                },
                onSaveToReadingList = {
                    showMenuSheet = false
                    saveCurrentPageOffline()
                },
                onOpenReadingList = {
                    showMenuSheet = false
                    onNavigate(AppDestination.ReadingList)
                },
                onOpenLanguagePicker = {
                    showMenuSheet = false
                    showLanguageSheet = true
                },
                onOpenStudio = {
                    showMenuSheet = false
                    onOpenStudio()
                },
                onOpenAllApps = {
                    showMenuSheet = false
                    onOpenAllApps()
                },
                onOpenConsoles = {
                    showMenuSheet = false
                    onOpenConsoles()
                },
                onNewIncognitoTab = {
                    showMenuSheet = false
                    onNewIncognitoTab()
                },
                onForwardClick = {
                    showMenuSheet = false
                    onRequestForward()
                },
                onBookmarkClick = {
                    showMenuSheet = false
                    onToggleBookmark()
                },
                onSavePdfClick = {
                    showMenuSheet = false
                    printCurrentPageAsPdf()
                },
                onShareClick = {
                    showMenuSheet = false
                    if (!activeTab.isStartPage) {
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, activeTab.title)
                            putExtra(Intent.EXTRA_TEXT, activeTab.url)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share link"))
                    }
                },
                onReloadClick = {
                    showMenuSheet = false
                    onReload()
                },
                onFindInPage = {
                    showMenuSheet = false
                    showFindBar = true
                },
                onTranslatePage = {
                    showMenuSheet = false
                    translateCurrentPage()
                },
                onSummarizePage = {
                    showMenuSheet = false
                    summarizeCurrentPage()
                },
                onToggleDesktopMode = {
                    showMenuSheet = false
                    onToggleDesktopMode()
                },
                onToggleAppMode = {
                    showMenuSheet = false
                    onToggleAppMode()
                },
                onOpenAutofill = {
                    showMenuSheet = false
                    showAutofillSheet = true
                },
                onAddToHomeScreen = {
                    showMenuSheet = false
                    val label = activeTab.appName ?: activeTab.title.ifBlank { activeTab.displayHost }
                    val pinned = pinWebAppShortcut(
                        context = context,
                        id = activeTab.displayHost.replace('.', '_'),
                        appName = label,
                        url = activeTab.url,
                        desktopPreferred = activeTab.isDesktopMode,
                    )
                    onNotify(
                        if (pinned) "Shortcut requested for $label"
                        else "Home screen pinning not supported on this launcher",
                    )
                },
                onAdjustTextZoom = onSetTextZoom,
                onOpenBookmarks = {
                    showMenuSheet = false
                    onNavigate(AppDestination.Bookmarks)
                },
                onOpenHistory = {
                    showMenuSheet = false
                    onNavigate(AppDestination.History)
                },
                onOpenDownloads = {
                    showMenuSheet = false
                    onNavigate(AppDestination.Downloads)
                },
                onOpenPasswords = {
                    showMenuSheet = false
                    onNavigate(AppDestination.Passwords)
                },
                onSaveLogin = {
                    showMenuSheet = false
                    onSaveLoginForCurrentPage()
                },
                onOpenAsk = {
                    showMenuSheet = false
                    onAskQuestion(null)
                },
                onOpenLens = {
                    showMenuSheet = false
                    onOpenLens()
                },
                onOpenEnginePicker = {
                    showMenuSheet = false
                    showEngineSheet = true
                },
                onOpenClearData = {
                    showMenuSheet = false
                    showClearDataDialog = true
                },
                onOpenSetup = {
                    showMenuSheet = false
                    onOpenSetupGuide()
                },
                onOpenSettings = {
                    showMenuSheet = false
                    onNavigate(AppDestination.Settings)
                },
            )
        }
    }

    if (showClearDataDialog) {
        ClearBrowsingDataDialog(
            onDismiss = { showClearDataDialog = false },
            onConfirm = onClearBrowsingData,
        )
    }

    if (showAutofillSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAutofillSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            SavedLoginAutofillSheet(
                domain = activeDomain,
                matchingLogins = matchingLogins,
                onDecryptPassword = onDecryptPassword,
                onFillLogin = { username, rawPass ->
                    val wv = webViews[activeTab.id]
                    if (wv != null) {
                        fillCredentialsIntoWebView(wv, username, rawPass) { filled ->
                            onNotify(
                                if (filled) "Login filled on page"
                                else "No login box found — try Copy Pass",
                            )
                        }
                    }
                    showAutofillSheet = false
                },
                onSaveNewLogin = {
                    showAutofillSheet = false
                    onSaveLoginForCurrentPage()
                },
                onNotify = onNotify,
            )
        }
    }

    if (showEngineSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEngineSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            SearchEnginePickerSheet(
                selectedEngine = preferences.searchEngine,
                onSelect = { engine ->
                    onSelectSearchEngine(engine)
                    showEngineSheet = false
                },
            )
        }
    }

    if (showLanguageSheet) {
        val l10n = remember(preferences.appLanguage) { localizedStringsFor(preferences.appLanguage) }
        ModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            GlobalLanguagePickerSheet(
                title = l10n.languageTitle,
                subtitle = l10n.languageSubtitle,
                selectedLanguage = preferences.appLanguage,
                onSelect = { language ->
                    onSelectAppLanguage(language)
                    showLanguageSheet = false
                },
            )
        }
    }

    if (showReaderSheet) {
        ModalBottomSheet(
            onDismissRequest = { showReaderSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            ReaderModeSheetContent(
                title = activeTab.title,
                url = activeTab.url,
                articleText = readerArticleText,
                appLanguage = preferences.appLanguage,
                onSaveToReadingList = {
                    saveCurrentPageOffline()
                    showReaderSheet = false
                },
                onNotify = onNotify,
            )
        }
    }

    if (showSslDialog) {
        val cert = webViews[activeTab.id]?.certificate
        val dateFmt = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }
        val sslInfo = SslCertInfo(
            isSecure = activeTab.url.startsWith("https://", ignoreCase = true),
            host = activeTab.displayHost,
            issuedTo = cert?.issuedTo?.cName.orEmpty(),
            issuedBy = cert?.issuedBy?.oName?.ifBlank { cert.issuedBy.cName }.orEmpty(),
            validFrom = cert?.validNotBeforeDate?.let { dateFmt.format(it) }.orEmpty(),
            validUntil = cert?.validNotAfterDate?.let { dateFmt.format(it) }.orEmpty(),
        )
        SslCertificateDialog(
            info = sslInfo,
            adBlockEnabled = preferences.adBlockEnabled,
            blockedAdsTotal = uiState.blockedAdsTotal,
            onToggleAdBlock = { onToggleAdBlock() },
            onDismiss = { showSslDialog = false },
        )
    }

    // HTML5 Fullscreen Video Overlay
    val fsView = fullscreenVideoView
    if (fsView != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { fsView },
            )
        }
    }
    } // end outer Box
}

@Composable
private fun AppModeTopBar(
    tab: BrowserTab,
    onBack: () -> Unit,
    onReloadOrStop: () -> Unit,
    onPinShortcut: () -> Unit,
    onOpenMenu: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("app_mode_back_button")) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = tab.appName ?: tab.title.ifBlank { tab.displayHost },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(11.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = tab.displayHost,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onReloadOrStop, modifier = Modifier.testTag("app_mode_reload_button")) {
            Icon(
                imageVector = if (tab.isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                contentDescription = stringResource(if (tab.isLoading) R.string.cd_stop else R.string.cd_reload),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onPinShortcut, modifier = Modifier.testTag("app_mode_pin_shortcut_button")) {
            Icon(
                imageVector = Icons.Rounded.AddToHomeScreen,
                contentDescription = stringResource(R.string.all_apps_home_shortcut),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
        IconButton(onClick = onOpenMenu, modifier = Modifier.testTag("app_mode_menu_button")) {
            Icon(
                imageVector = Icons.Rounded.MoreVert,
                contentDescription = stringResource(R.string.cd_menu),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ActiveAddressBar(
    tab: BrowserTab,
    isBookmarked: Boolean,
    onSubmit: (String) -> Unit,
    onVoiceSearch: () -> Unit,
    onReloadOrStop: () -> Unit,
    onToggleBookmark: () -> Unit,
    onSecurityClick: () -> Unit = {},
) {
    var editingText by remember(tab.id, tab.url) { mutableStateOf(tab.url) }
    var isFocused by remember { mutableStateOf(false) }

    val isIncognito = tab.isIncognito
    val barBg = if (isIncognito) IncognitoChromeColor else MaterialTheme.colorScheme.surface
    val fieldBg = if (isIncognito) IncognitoFieldColor else MaterialTheme.colorScheme.surfaceContainer
    val textColor = if (isIncognito) Color.White else MaterialTheme.colorScheme.onSurface
    val mutedColor = if (isIncognito) IncognitoMutedColor else MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor = when {
        isFocused && isIncognito -> Color(0xFFCBD5E1)
        isFocused -> MaterialTheme.colorScheme.primary
        isIncognito -> IncognitoBorderColor
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(barBg)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(48.dp),
            shape = RoundedCornerShape(16.dp),
            color = fieldBg,
            border = BorderStroke(width = if (isFocused) 1.5.dp else 1.dp, color = borderColor),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onSecurityClick,
                    modifier = Modifier.testTag("address_security_button"),
                ) {
                    Icon(
                        imageVector = when {
                            isIncognito -> Icons.Rounded.Shield
                            tab.url.startsWith("https://") -> Icons.Rounded.Lock
                            else -> Icons.Rounded.Search
                        },
                        contentDescription = stringResource(R.string.cd_secure),
                        tint = when {
                            isIncognito -> Color(0xFFCBD5E1)
                            tab.url.startsWith("https://") -> MaterialTheme.colorScheme.secondary
                            else -> mutedColor
                        },
                        modifier = Modifier.size(16.dp),
                    )
                }
                BasicTextField(
                    value = if (isFocused) editingText else tab.displayHost,
                    onValueChange = { editingText = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = textColor,
                        fontWeight = if (isFocused) FontWeight.Normal else FontWeight.Medium,
                    ),
                    cursorBrush = SolidColor(if (isIncognito) Color.White else MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { onSubmit(editingText) }),
                    modifier = Modifier
                        .weight(1f)
                        .onFocusChanged { focusState ->
                            isFocused = focusState.isFocused
                            if (focusState.isFocused) editingText = tab.url
                        }
                        .testTag("active_address_input"),
                )
                if (isFocused) {
                    IconButton(
                        onClick = onVoiceSearch,
                        modifier = Modifier.testTag("address_voice_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.cd_voice_search),
                            tint = if (isIncognito) Color(0xFFCBD5E1) else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                } else {
                    IconButton(onClick = onReloadOrStop) {
                        Icon(
                            imageVector = if (tab.isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                            contentDescription = stringResource(
                                if (tab.isLoading) R.string.cd_stop else R.string.cd_reload,
                            ),
                            tint = mutedColor,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.width(2.dp))
        IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier.testTag("address_bookmark_button"),
        ) {
            Icon(
                imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                contentDescription = stringResource(
                    if (isBookmarked) R.string.cd_remove_bookmark else R.string.cd_bookmark,
                ),
                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else textColor,
            )
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun TabWebViewHost(
    tab: BrowserTab,
    preferences: BrowserPreferences,
    isDarkMode: Boolean,
    webViews: MutableMap<String, WebView>,
    onAdBlocked: () -> Unit,
    onShowFullscreenView: (View, WebChromeClient.CustomViewCallback?) -> Unit,
    onHideFullscreenView: () -> Unit,
    onProgress: (Int) -> Unit,
    onTitle: (String?) -> Unit,
    onStateChanged: (String?, String?, Boolean, Boolean, Boolean) -> Unit,
    onFindResult: (Int, Int) -> Unit,
    onOpenPopupUrl: (String) -> Unit,
    onRequestFileChooser: (ValueCallback<Array<Uri>>, Array<String>?) -> Boolean,
    onError: (String) -> Unit,
    onDownload: (String, String?, String?, Long) -> Unit,
) {
    val context = LocalContext.current
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            webViews.getOrPut(tab.id) {
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_YES
                    }
                    // Enable cookies & third-party cookies for real Sign In / OAuth sessions (user-controllable)
                    try {
                        val cm = CookieManager.getInstance()
                        cm.setAcceptCookie(true)
                        cm.setAcceptThirdPartyCookies(this, !tab.isIncognito && !preferences.blockThirdPartyCookies)
                    } catch (_: Exception) {
                        // Safely ignore if WebView cookie store isn't ready
                    }
                    val defaultUa = settings.userAgentString
                    tag = defaultUa
                    settings.apply {
                        javaScriptEnabled = preferences.javaScriptEnabled
                        // Always support user-tapped login popups (OAuth/SSO); spam blocked in onCreateWindow
                        javaScriptCanOpenWindowsAutomatically = true
                        setSupportMultipleWindows(true)
                        domStorageEnabled = true
                        databaseEnabled = !tab.isIncognito
                        cacheMode = if (tab.isIncognito) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
                        textZoom = preferences.textZoomPercent
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            safeBrowsingEnabled = preferences.safeBrowsingEnabled
                        }
                        if (tab.isDesktopMode) {
                            userAgentString = DESKTOP_USER_AGENT
                        }
                        allowFileAccess = false
                        allowContentAccess = true
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        builtInZoomControls = true
                        displayZoomControls = false
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    }
                    setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
                        onFindResult(activeMatchOrdinal, numberOfMatches)
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            onProgress(newProgress)
                        }

                        override fun onReceivedTitle(view: WebView?, title: String?) {
                            onTitle(title)
                        }

                        override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                            if (view != null) {
                                onShowFullscreenView(view, callback)
                            }
                        }

                        override fun onHideCustomView() {
                            onHideFullscreenView()
                        }

                        override fun onShowFileChooser(
                            webView: WebView?,
                            filePathCallback: ValueCallback<Array<Uri>>?,
                            fileChooserParams: FileChooserParams?,
                        ): Boolean {
                            if (filePathCallback == null) return false
                            return onRequestFileChooser(filePathCallback, fileChooserParams?.acceptTypes)
                        }

                        override fun onCreateWindow(
                            view: WebView?,
                            isDialog: Boolean,
                            isUserGesture: Boolean,
                            resultMsg: Message?,
                        ): Boolean {
                            if (preferences.blockPopups && !isUserGesture) {
                                return false
                            }
                            val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                            val tempWebView = WebView(ctx).apply {
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        popupView: WebView?,
                                        request: WebResourceRequest?,
                                    ): Boolean {
                                        val target = request?.url?.toString()
                                        if (!target.isNullOrBlank()) {
                                            onOpenPopupUrl(target)
                                        }
                                        popupView?.destroy()
                                        return true
                                    }
                                }
                            }
                            transport.webView = tempWebView
                            resultMsg.sendToTarget()
                            return true
                        }

                        override fun onPermissionRequest(request: PermissionRequest?) {
                            if (request == null) return
                            val wantsCamera = request.resources.contains(PermissionRequest.RESOURCE_VIDEO_CAPTURE)
                            val hasCameraPerm = ContextCompat.checkSelfPermission(
                                ctx,
                                Manifest.permission.CAMERA,
                            ) == PackageManager.PERMISSION_GRANTED
                            if (wantsCamera && hasCameraPerm) {
                                request.grant(arrayOf(PermissionRequest.RESOURCE_VIDEO_CAPTURE))
                            } else {
                                request.deny()
                            }
                        }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): WebResourceResponse? {
                            if (preferences.adBlockEnabled && request != null && !request.isForMainFrame) {
                                val target = request.url?.toString().orEmpty()
                                if (AdBlockFilter.shouldBlockUrl(target)) {
                                    view?.post { onAdBlocked() }
                                    return WebResourceResponse(
                                        "text/plain",
                                        "utf-8",
                                        ByteArrayInputStream(ByteArray(0)),
                                    )
                                }
                            }
                            return super.shouldInterceptRequest(view, request)
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): Boolean {
                            val uri = request?.url ?: return true
                            val scheme = uri.scheme?.lowercase().orEmpty()
                            if (scheme == "https" || scheme == "http") {
                                return false
                            }
                            if (scheme == "mailto" || scheme == "tel" || scheme == "sms" || scheme == "upi" || scheme == "intent") {
                                try {
                                    val externalIntent = if (scheme == "intent") {
                                        Intent.parseUri(uri.toString(), Intent.URI_INTENT_SCHEME)
                                    } else {
                                        Intent(Intent.ACTION_VIEW, uri)
                                    }
                                    context.startActivity(externalIntent)
                                } catch (_: Exception) {
                                    // Ignore if no handler app exists on device
                                }
                            }
                            return true
                        }

                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            onStateChanged(
                                url,
                                view?.title,
                                view?.canGoBack() ?: false,
                                view?.canGoForward() ?: false,
                                false,
                            )
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            if (!tab.isIncognito) {
                                try {
                                    CookieManager.getInstance().flush()
                                } catch (_: Exception) {
                                }
                            }
                            if (isDarkMode && preferences.forceDarkWebEnabled && view != null) {
                                try {
                                    view.evaluateJavascript(
                                        """
                                        (function() {
                                            if (document.getElementById('swift-force-dark')) return;
                                            var s = document.createElement('style');
                                            s.id = 'swift-force-dark';
                                            s.textContent = 'html { filter: invert(0.92) hue-rotate(180deg) !important; background: #0B0E14 !important; } img, video, picture, svg, canvas, iframe { filter: invert(1) hue-rotate(180deg) !important; }';
                                            (document.head || document.documentElement).appendChild(s);
                                        })();
                                        """.trimIndent(),
                                        null,
                                    )
                                } catch (_: Exception) {
                                }
                            }
                            onStateChanged(
                                url,
                                view?.title,
                                view?.canGoBack() ?: false,
                                view?.canGoForward() ?: false,
                                true,
                            )
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?,
                        ) {
                            if (request?.isForMainFrame == true) {
                                onError(
                                    error?.description?.toString()?.takeIf { it.isNotBlank() }
                                        ?: "Unable to load this page right now.",
                                )
                            }
                        }
                    }
                    setDownloadListener { url, _, contentDisposition, mimeType, contentLength ->
                        onDownload(url, contentDisposition, mimeType, contentLength)
                    }
                    if (tab.url != START_PAGE_URL) {
                        loadUrl(tab.url)
                    }
                }
            }
        },
        update = { webView ->
            webView.settings.apply {
                if (javaScriptEnabled != preferences.javaScriptEnabled) {
                    javaScriptEnabled = preferences.javaScriptEnabled
                }
                if (!javaScriptCanOpenWindowsAutomatically) {
                    javaScriptCanOpenWindowsAutomatically = true
                    setSupportMultipleWindows(true)
                }
                if (textZoom != preferences.textZoomPercent) {
                    textZoom = preferences.textZoomPercent
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    safeBrowsingEnabled != preferences.safeBrowsingEnabled
                ) {
                    safeBrowsingEnabled = preferences.safeBrowsingEnabled
                }
                val defaultUa = webView.tag as? String ?: ""
                val targetUa = if (tab.isDesktopMode) DESKTOP_USER_AGENT else defaultUa
                if (targetUa.isNotEmpty() && userAgentString != targetUa) {
                    userAgentString = targetUa
                    if (webView.url != null) {
                        webView.reload()
                    }
                }
            }
            try {
                CookieManager.getInstance().setAcceptThirdPartyCookies(
                    webView,
                    !tab.isIncognito && !preferences.blockThirdPartyCookies,
                )
            } catch (_: Exception) {
            }
            try {
                CookieManager.getInstance().setAcceptThirdPartyCookies(
                    webView,
                    !tab.isIncognito && !preferences.blockThirdPartyCookies,
                )
            } catch (_: Exception) {
            }
            if (webView.url == null && tab.url != START_PAGE_URL) {
                webView.loadUrl(tab.url)
            }
        },
    )
}

@Composable
private fun PageLoadErrorOverlay(
    domain: String,
    errorMessage: String,
    onRetry: () -> Unit,
    onGoHome: () -> Unit,
    onAsk: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PublicOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Could not open $domain",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("Retry page")
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickMenuPill(
                    icon = Icons.Rounded.Home,
                    label = "Start Page",
                    onClick = onGoHome,
                    modifier = Modifier.weight(1f),
                )
                QuickMenuPill(
                    icon = Icons.Rounded.AutoAwesome,
                    label = "Ask in Swift",
                    onClick = onAsk,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun QuickMenuPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun SearchEnginePickerSheet(
    selectedEngine: SearchEngine,
    onSelect: (SearchEngine) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
    ) {
        Text(
            text = stringResource(R.string.setup_engine_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.setup_engine_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        SearchEngine.entries.forEach { mode ->
            val selected = mode == selectedEngine
            val modeIcon = when (mode) {
                SearchEngine.SWIFT_SMART -> Icons.Rounded.AutoAwesome
                SearchEngine.SWIFT_STUDY -> Icons.Rounded.School
                SearchEngine.SWIFT_SIMPLE -> Icons.Rounded.Search
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surface,
                    )
                    .clickable { onSelect(mode) }
                    .padding(horizontal = 12.dp, vertical = 12.dp)
                    .testTag("search_mode_option_${mode.key}"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(mode.accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = modeIcon,
                        contentDescription = null,
                        tint = mode.accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mode.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = mode.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}
