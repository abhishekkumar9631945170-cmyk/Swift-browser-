package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.swiftBrowseDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "swift_browse_prefs",
)

data class BrowserPreferences(
    val isLoaded: Boolean = false,
    val hasCompletedSetup: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val searchEngine: SearchEngine = SearchEngine.SWIFT_SMART,
    val javaScriptEnabled: Boolean = true,
    val openShortcutsInNewTab: Boolean = false,
    val blockPopups: Boolean = true,
    val safeBrowsingEnabled: Boolean = true,
    val textZoomPercent: Int = 100,
    val hasSeededBookmarks: Boolean = false,
    val pinnedWebAppIds: Set<String> = DefaultPinnedWebAppIds,
    val appLanguage: String = "English",
    val adBlockEnabled: Boolean = true,
    val forceDarkWebEnabled: Boolean = false,
    val addressBarAtBottom: Boolean = false,
    val blockThirdPartyCookies: Boolean = false,
)

val DefaultPinnedWebAppIds = setOf(
    "youtube",
    "instagram",
    "whatsapp",
    "spotify",
    "gmaps",
    "amazon",
    "gmail",
    "wikipedia",
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val HAS_COMPLETED_SETUP = booleanPreferencesKey("has_completed_setup")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val JAVASCRIPT_ENABLED = booleanPreferencesKey("javascript_enabled")
        val OPEN_SHORTCUTS_NEW_TAB = booleanPreferencesKey("open_shortcuts_new_tab")
        val BLOCK_POPUPS = booleanPreferencesKey("block_popups")
        val SAFE_BROWSING = booleanPreferencesKey("safe_browsing_enabled")
        val TEXT_ZOOM = androidx.datastore.preferences.core.intPreferencesKey("text_zoom_percent")
        val HAS_SEEDED_BOOKMARKS = booleanPreferencesKey("has_seeded_bookmarks")
        val PINNED_WEB_APPS = stringSetPreferencesKey("pinned_web_app_ids")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val AD_BLOCK_ENABLED = booleanPreferencesKey("ad_block_enabled")
        val FORCE_DARK_WEB = booleanPreferencesKey("force_dark_web_enabled")
        val ADDRESS_BAR_BOTTOM = booleanPreferencesKey("address_bar_at_bottom")
        val BLOCK_THIRD_PARTY_COOKIES = booleanPreferencesKey("block_third_party_cookies")
    }

    val preferencesFlow: Flow<BrowserPreferences> = context.swiftBrowseDataStore.data.map { prefs ->
        BrowserPreferences(
            isLoaded = true,
            hasCompletedSetup = prefs[Keys.HAS_COMPLETED_SETUP] ?: false,
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            searchEngine = SearchEngine.fromKey(prefs[Keys.SEARCH_ENGINE]),
            javaScriptEnabled = prefs[Keys.JAVASCRIPT_ENABLED] ?: true,
            openShortcutsInNewTab = prefs[Keys.OPEN_SHORTCUTS_NEW_TAB] ?: false,
            blockPopups = prefs[Keys.BLOCK_POPUPS] ?: true,
            safeBrowsingEnabled = prefs[Keys.SAFE_BROWSING] ?: true,
            textZoomPercent = (prefs[Keys.TEXT_ZOOM] ?: 100).coerceIn(75, 160),
            hasSeededBookmarks = prefs[Keys.HAS_SEEDED_BOOKMARKS] ?: false,
            pinnedWebAppIds = prefs[Keys.PINNED_WEB_APPS] ?: DefaultPinnedWebAppIds,
            appLanguage = prefs[Keys.APP_LANGUAGE] ?: "English",
            adBlockEnabled = prefs[Keys.AD_BLOCK_ENABLED] ?: true,
            forceDarkWebEnabled = prefs[Keys.FORCE_DARK_WEB] ?: false,
            addressBarAtBottom = prefs[Keys.ADDRESS_BAR_BOTTOM] ?: false,
            blockThirdPartyCookies = prefs[Keys.BLOCK_THIRD_PARTY_COOKIES] ?: false,
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.key
        }
    }

    suspend fun setSearchEngine(engine: SearchEngine) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.SEARCH_ENGINE] = engine.key
        }
    }

    suspend fun setSetupCompleted(completed: Boolean) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.HAS_COMPLETED_SETUP] = completed
        }
    }

    suspend fun setJavaScriptEnabled(enabled: Boolean) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.JAVASCRIPT_ENABLED] = enabled
        }
    }

    suspend fun setOpenShortcutsInNewTab(enabled: Boolean) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.OPEN_SHORTCUTS_NEW_TAB] = enabled
        }
    }

    suspend fun setBlockPopups(enabled: Boolean) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.BLOCK_POPUPS] = enabled
        }
    }

    suspend fun setSafeBrowsingEnabled(enabled: Boolean) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.SAFE_BROWSING] = enabled
        }
    }

    suspend fun setTextZoomPercent(percent: Int) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.TEXT_ZOOM] = percent.coerceIn(75, 160)
        }
    }

    suspend fun markBookmarksSeeded() {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED_BOOKMARKS] = true
        }
    }

    suspend fun togglePinnedWebApp(appId: String) {
        context.swiftBrowseDataStore.edit { prefs ->
            val current = (prefs[Keys.PINNED_WEB_APPS] ?: DefaultPinnedWebAppIds).toMutableSet()
            if (current.contains(appId)) {
                current.remove(appId)
            } else {
                current.add(appId)
            }
            prefs[Keys.PINNED_WEB_APPS] = current
        }
    }

    suspend fun setAppLanguage(language: String) {
        val clean = language.trim().ifEmpty { "English" }
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = clean
        }
    }

    suspend fun setAdBlockEnabled(enabled: Boolean) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.AD_BLOCK_ENABLED] = enabled
        }
    }

    suspend fun setForceDarkWebEnabled(enabled: Boolean) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.FORCE_DARK_WEB] = enabled
        }
    }

    suspend fun setAddressBarAtBottom(enabled: Boolean) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.ADDRESS_BAR_BOTTOM] = enabled
        }
    }

    suspend fun setBlockThirdPartyCookies(enabled: Boolean) {
        context.swiftBrowseDataStore.edit { prefs ->
            prefs[Keys.BLOCK_THIRD_PARTY_COOKIES] = enabled
        }
    }
}
