package com.example.data

import com.example.data.local.AiMessageEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.BrowserDao
import com.example.data.local.CustomWebAppEntity
import com.example.data.local.DownloadEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.ReadingListEntity
import com.example.data.local.SavedPasswordEntity
import com.example.data.local.StudioProjectEntity
import com.example.data.security.PasswordCrypto
import kotlinx.coroutines.flow.Flow

class BrowserRepository(
    private val dao: BrowserDao,
    private val prefsRepo: PreferencesRepository,
) {
    val preferences: Flow<BrowserPreferences> = prefsRepo.preferencesFlow
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val history: Flow<List<HistoryEntity>> = dao.observeHistory()
    val downloads: Flow<List<DownloadEntity>> = dao.observeDownloads()
    val passwords: Flow<List<SavedPasswordEntity>> = dao.observePasswords()
    val customWebApps: Flow<List<CustomWebAppEntity>> = dao.observeCustomWebApps()
    val aiMessages: Flow<List<AiMessageEntity>> = dao.observeAiMessages()
    val studioProjects: Flow<List<StudioProjectEntity>> = dao.observeStudioProjects()
    val readingList: Flow<List<ReadingListEntity>> = dao.observeReadingList()

    suspend fun seedStarterBookmarksIfNeeded(alreadySeeded: Boolean) {
        if (alreadySeeded) return
        if (dao.countBookmarks() == 0) {
            val now = System.currentTimeMillis()
            val starters = listOf(
                BookmarkEntity(
                    title = "Wikipedia",
                    url = "https://en.m.wikipedia.org",
                    folder = "Study",
                    createdAt = now - 3000,
                ),
                BookmarkEntity(
                    title = "Khan Academy",
                    url = "https://www.khanacademy.org",
                    folder = "Study",
                    createdAt = now - 2000,
                ),
                BookmarkEntity(
                    title = "MDN Web Docs",
                    url = "https://developer.mozilla.org",
                    folder = "Reference",
                    createdAt = now - 1000,
                ),
                BookmarkEntity(
                    title = "Google Scholar",
                    url = "https://scholar.google.com",
                    folder = "Study",
                    createdAt = now,
                ),
            )
            starters.forEach { dao.insertBookmark(it) }
        }
        prefsRepo.markBookmarksSeeded()
    }

    suspend fun addBookmark(title: String, url: String, folder: String): Long {
        val cleanTitle = title.trim().ifEmpty { extractDomain(url) }
        val cleanUrl = if (url.startsWith("http://", true) || url.startsWith("https://", true)) {
            url.trim()
        } else {
            "https://${url.trim()}"
        }
        return dao.insertBookmark(BookmarkEntity(title = cleanTitle, url = cleanUrl, folder = folder))
    }

    suspend fun restoreBookmark(bookmark: BookmarkEntity) {
        dao.insertBookmark(bookmark.copy(id = 0))
    }

    suspend fun deleteBookmarkById(id: Long) = dao.deleteBookmarkById(id)

    suspend fun deleteBookmarkByUrl(url: String) = dao.deleteBookmarkByUrl(url)

    suspend fun recordHistory(title: String, url: String) {
        if (url.isBlank() || url == START_PAGE_URL) return
        val cleanTitle = title.trim().ifEmpty { extractDomain(url) }
        dao.insertHistory(HistoryEntity(title = cleanTitle, url = url))
    }

    suspend fun deleteHistoryById(id: Long) = dao.deleteHistoryById(id)

    suspend fun clearHistory() = dao.clearHistory()

    suspend fun recordDownload(
        fileName: String,
        url: String,
        mimeType: String,
        sizeBytes: Long,
        systemDownloadId: Long,
    ): Long {
        return dao.insertDownload(
            DownloadEntity(
                fileName = fileName.ifBlank { "downloaded_file" },
                url = url,
                domain = extractDomain(url),
                mimeType = mimeType.ifBlank { "application/octet-stream" },
                status = if (systemDownloadId >= 0L) "Queued" else "Saved",
                sizeBytes = sizeBytes,
                systemDownloadId = systemDownloadId,
            ),
        )
    }

    suspend fun deleteDownloadById(id: Long) = dao.deleteDownloadById(id)

    suspend fun clearDownloads() = dao.clearDownloads()

    suspend fun savePassword(
        id: Long = 0,
        siteTitle: String,
        siteUrl: String,
        username: String,
        rawPassword: String,
        notes: String = "",
    ): Long {
        val cleanUrl = if (siteUrl.startsWith("http://", true) || siteUrl.startsWith("https://", true)) {
            siteUrl.trim()
        } else {
            "https://${siteUrl.trim()}"
        }
        val cleanTitle = siteTitle.trim().ifEmpty { extractDomain(cleanUrl) }
        val encrypted = PasswordCrypto.encrypt(rawPassword)
        return dao.insertPassword(
            SavedPasswordEntity(
                id = id,
                siteTitle = cleanTitle,
                siteUrl = cleanUrl,
                username = username.trim(),
                encryptedPassword = encrypted,
                notes = notes.trim(),
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deletePasswordById(id: Long) = dao.deletePasswordById(id)

    fun decryptPassword(encryptedPayload: String): String = PasswordCrypto.decrypt(encryptedPayload)

    suspend fun setThemeMode(mode: ThemeMode) = prefsRepo.setThemeMode(mode)

    suspend fun setSearchEngine(engine: SearchEngine) = prefsRepo.setSearchEngine(engine)

    suspend fun setSetupCompleted(completed: Boolean) = prefsRepo.setSetupCompleted(completed)

    suspend fun setJavaScriptEnabled(enabled: Boolean) = prefsRepo.setJavaScriptEnabled(enabled)

    suspend fun setOpenShortcutsInNewTab(enabled: Boolean) = prefsRepo.setOpenShortcutsInNewTab(enabled)

    suspend fun setBlockPopups(enabled: Boolean) = prefsRepo.setBlockPopups(enabled)

    suspend fun setSafeBrowsingEnabled(enabled: Boolean) = prefsRepo.setSafeBrowsingEnabled(enabled)

    suspend fun setTextZoomPercent(percent: Int) = prefsRepo.setTextZoomPercent(percent)

    suspend fun setAppLanguage(language: String) = prefsRepo.setAppLanguage(language)

    suspend fun setAdBlockEnabled(enabled: Boolean) = prefsRepo.setAdBlockEnabled(enabled)

    suspend fun setForceDarkWebEnabled(enabled: Boolean) = prefsRepo.setForceDarkWebEnabled(enabled)

    suspend fun setAddressBarAtBottom(enabled: Boolean) = prefsRepo.setAddressBarAtBottom(enabled)

    suspend fun setBlockThirdPartyCookies(enabled: Boolean) = prefsRepo.setBlockThirdPartyCookies(enabled)

    suspend fun addCustomWebApp(
        name: String,
        url: String,
        category: String,
        desktopPreferred: Boolean,
        colorHex: Long,
    ): Long {
        val trimmedUrl = url.trim()
        val cleanUrl = if (trimmedUrl.startsWith("http://", true) || trimmedUrl.startsWith("https://", true)) {
            trimmedUrl
        } else {
            "https://$trimmedUrl"
        }
        val cleanName = name.trim().ifEmpty { extractDomain(cleanUrl) }
        return dao.insertCustomWebApp(
            CustomWebAppEntity(
                name = cleanName,
                url = cleanUrl,
                category = category.ifBlank { "Productivity" },
                desktopPreferred = desktopPreferred,
                colorHex = colorHex,
            ),
        )
    }

    suspend fun deleteCustomWebAppById(id: Long) = dao.deleteCustomWebAppById(id)

    suspend fun togglePinnedWebApp(appId: String) = prefsRepo.togglePinnedWebApp(appId)

    suspend fun saveAiMessage(
        messageKey: String,
        isUser: Boolean,
        text: String,
        modeName: String = "ALL",
        hasImage: Boolean = false,
        createdAt: Long = System.currentTimeMillis(),
    ): Long {
        return dao.insertAiMessage(
            AiMessageEntity(
                messageKey = messageKey,
                isUser = isUser,
                text = text,
                modeName = modeName,
                hasImage = hasImage,
                createdAt = createdAt,
            ),
        )
    }

    suspend fun clearAiMessages() = dao.clearAiMessages()

    suspend fun saveStudioProject(
        id: Long = 0,
        title: String,
        prompt: String,
        htmlCode: String,
        chatHistoryJson: String,
        createdAt: Long = System.currentTimeMillis(),
    ): Long {
        val cleanTitle = title.trim().ifEmpty { "Untitled App" }.take(60)
        return dao.insertStudioProject(
            StudioProjectEntity(
                id = id,
                title = cleanTitle,
                prompt = prompt.trim(),
                htmlCode = htmlCode,
                chatHistoryJson = chatHistoryJson,
                updatedAt = System.currentTimeMillis(),
                createdAt = createdAt,
            ),
        )
    }

    suspend fun deleteStudioProjectById(id: Long) = dao.deleteStudioProjectById(id)

    suspend fun saveToReadingList(
        title: String,
        url: String,
        excerpt: String = "",
        offlineHtml: String = "",
    ): Long {
        val cleanUrl = if (url.startsWith("http://", true) || url.startsWith("https://", true)) {
            url.trim()
        } else {
            "https://${url.trim()}"
        }
        val cleanTitle = title.trim().ifEmpty { extractDomain(cleanUrl) }
        return dao.insertReadingItem(
            ReadingListEntity(
                title = cleanTitle.take(120),
                url = cleanUrl,
                excerpt = excerpt.trim().take(400),
                // Cap snapshot size to keep SQLite row safely under Android CursorWindow limits
                offlineHtml = offlineHtml.take(280_000),
                isRead = false,
            ),
        )
    }

    suspend fun setReadingItemRead(id: Long, isRead: Boolean) = dao.setReadingItemRead(id, isRead)

    suspend fun deleteReadingItemById(id: Long) = dao.deleteReadingItemById(id)

    suspend fun clearReadingList() = dao.clearReadingList()
}
