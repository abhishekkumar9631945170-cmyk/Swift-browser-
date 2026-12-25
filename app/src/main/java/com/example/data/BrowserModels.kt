package com.example.data

import androidx.compose.ui.graphics.Color
import java.net.URI
import java.util.UUID

const val START_PAGE_URL = "about:blank"

enum class ThemeMode(val label: String, val key: String) {
    SYSTEM("System", "system"),
    LIGHT("Light", "light"),
    DARK("Dark", "dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class SearchEngine(
    val key: String,
    val displayName: String,
    val shortCode: String,
    val subtitle: String,
    val accentColor: Color,
) {
    SWIFT_SMART(
        key = "swift_smart",
        displayName = "Swift Instant",
        shortCode = "S",
        subtitle = "Answers & direct web browsing inside Swift Browse",
        accentColor = Color(0xFF0F62FE),
    ),
    SWIFT_STUDY(
        key = "swift_study",
        displayName = "Swift Study Mode",
        shortCode = "St",
        subtitle = "Step-by-step explanations & exam-ready answers",
        accentColor = Color(0xFF008B8B),
    ),
    SWIFT_SIMPLE(
        key = "swift_simple",
        displayName = "Swift Quick Facts",
        shortCode = "Q",
        subtitle = "Short, direct facts right inside the app",
        accentColor = Color(0xFF15803D),
    );

    companion object {
        fun fromKey(key: String?): SearchEngine =
            entries.firstOrNull { it.key == key } ?: SWIFT_SMART
    }
}

data class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Start Page",
    val url: String = START_PAGE_URL,
    val progress: Int = 0,
    val isLoading: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isIncognito: Boolean = false,
    val isDesktopMode: Boolean = false,
    val isAppMode: Boolean = false,
    val appName: String? = null,
    val isPinned: Boolean = false,
    val groupColorHex: Long? = null,
    val lastUpdated: Long = System.currentTimeMillis(),
) {
    val isStartPage: Boolean
        get() = url.isBlank() || url == START_PAGE_URL

    val displayHost: String
        get() = if (isStartPage) {
            if (isIncognito) "Private Tab" else "Start Page"
        } else {
            extractDomain(url)
        }
}

data class QuickShortcut(
    val title: String,
    val url: String,
    val monogram: String,
    val color: Color,
    val category: String,
)

val DefaultQuickShortcuts = listOf(
    QuickShortcut("Wikipedia", "https://en.m.wikipedia.org", "W", Color(0xFF334155), "Study"),
    QuickShortcut("Scholar", "https://scholar.google.com", "Gs", Color(0xFF0F62FE), "Study"),
    QuickShortcut("Khan", "https://www.khanacademy.org", "K", Color(0xFF008B8B), "Study"),
    QuickShortcut("MDN Docs", "https://developer.mozilla.org", "M", Color(0xFF1E293B), "Reference"),
    QuickShortcut("GitHub", "https://github.com", "Gh", Color(0xFF24292F), "Reference"),
    QuickShortcut("Archive", "https://archive.org", "A", Color(0xFF8B5E34), "Reference"),
    QuickShortcut("BBC News", "https://www.bbc.com/news", "B", Color(0xFFB91C1C), "Daily"),
    QuickShortcut("Dictionary", "https://www.merriam-webster.com", "Mw", Color(0xFF1D4ED8), "Study"),
)

val BookmarkFolders = listOf("All", "Study", "Daily", "Reference")

sealed interface AppDestination {
    data object Setup : AppDestination
    data object Browser : AppDestination
    data object Tabs : AppDestination
    data object Bookmarks : AppDestination
    data object ReadingList : AppDestination
    data object History : AppDestination
    data object Downloads : AppDestination
    data object Passwords : AppDestination
    data object Ask : AppDestination
    data object Studio : AppDestination
    data object Lens : AppDestination
    data object AllApps : AppDestination
    data object Settings : AppDestination
}

fun looksLikeQuestion(rawInput: String): Boolean {
    val text = rawInput.trim().lowercase()
    if (text.isBlank()) return false
    if (text.endsWith("?")) return true
    val starters = listOf(
        "what ", "why ", "how ", "when ", "where ", "who ", "which ", "explain ", "define ",
        "kya ", "kyun ", "kaise ", "kab ", "kahan ", "kaun ", "batao ", "samjhao ",
        "write ", "compare ", "difference ", "meaning ",
    )
    return starters.any { text.startsWith(it) } || text.split(Regex("\\s+")).size >= 4 && !text.contains('.')
}

fun isDirectWebUrl(rawInput: String): Boolean {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty() || trimmed.equals(START_PAGE_URL, ignoreCase = true)) return false
    if (trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("http://", ignoreCase = true)
    ) {
        return true
    }
    val hasWhitespace = trimmed.any { it.isWhitespace() }
    return !hasWhitespace &&
        trimmed.contains('.') &&
        !trimmed.startsWith('.') &&
        !trimmed.endsWith('.') &&
        trimmed.substringAfterLast('.').length in 2..12
}

fun resolveInputToUrl(rawInput: String): String {
    val trimmed = rawInput.trim()
    if (trimmed.isEmpty() || trimmed.equals(START_PAGE_URL, ignoreCase = true)) return START_PAGE_URL

    if (trimmed.startsWith("https://", ignoreCase = true)) {
        return trimmed
    }
    if (trimmed.startsWith("http://", ignoreCase = true)) {
        return "https://" + trimmed.removePrefix("http://").removePrefix("HTTP://")
    }

    return if (isDirectWebUrl(trimmed)) {
        "https://$trimmed"
    } else {
        START_PAGE_URL
    }
}

fun extractDomain(url: String): String {
    if (url.isBlank() || url == START_PAGE_URL) return "Start Page"
    return try {
        val host = URI(url).host ?: return url
        host.removePrefix("www.")
    } catch (_: Exception) {
        url.removePrefix("https://").removePrefix("http://").substringBefore('/')
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "Downloading..."
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1.0 -> String.format(java.util.Locale.US, "%.1f MB", mb)
        kb >= 1.0 -> String.format(java.util.Locale.US, "%.0f KB", kb)
        else -> "$bytes B"
    }
}
