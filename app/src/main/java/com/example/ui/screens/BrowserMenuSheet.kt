package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SearchEngine
import com.example.data.findWorldLanguage
import com.example.data.localizedStringsFor

@Composable
fun BrowserMenuSheetContent(
    isStartPage: Boolean,
    isIncognito: Boolean,
    isAppMode: Boolean,
    isBookmarked: Boolean,
    canGoForward: Boolean,
    isDesktopMode: Boolean,
    isDarkMode: Boolean,
    adBlockEnabled: Boolean = true,
    blockedAdsTotal: Int = 0,
    forceDarkWebEnabled: Boolean = false,
    addressBarAtBottom: Boolean = false,
    textZoomPercent: Int,
    searchEngine: SearchEngine,
    appLanguage: String,
    onToggleDarkMode: () -> Unit,
    onToggleAdBlock: () -> Unit = {},
    onToggleForceDarkWeb: () -> Unit = {},
    onToggleAddressBarBottom: () -> Unit = {},
    onOpenSslInfo: () -> Unit = {},
    onOpenReaderMode: () -> Unit = {},
    onSaveToReadingList: () -> Unit = {},
    onOpenReadingList: () -> Unit = {},
    onOpenLanguagePicker: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenConsoles: () -> Unit,
    onNewIncognitoTab: () -> Unit,
    onForwardClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onSavePdfClick: () -> Unit,
    onShareClick: () -> Unit,
    onReloadClick: () -> Unit,
    onFindInPage: () -> Unit,
    onTranslatePage: () -> Unit,
    onSummarizePage: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onToggleAppMode: () -> Unit,
    onAddToHomeScreen: () -> Unit,
    onOpenAutofill: () -> Unit,
    onAdjustTextZoom: (Int) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenPasswords: () -> Unit,
    onSaveLogin: () -> Unit,
    onOpenAsk: () -> Unit,
    onOpenLens: () -> Unit,
    onOpenEnginePicker: () -> Unit,
    onOpenClearData: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val l10n = remember(appLanguage) { localizedStringsFor(appLanguage) }
    val activeLang = remember(appLanguage) { findWorldLanguage(appLanguage) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = l10n.menuTitle,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (isIncognito) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Private",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }

        if (!isStartPage) {
            Spacer(Modifier.height(12.dp))
            // Chrome-style quick icon row
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onForwardClick,
                        enabled = canGoForward,
                        modifier = Modifier.testTag("menu_forward_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = stringResource(R.string.cd_forward),
                            tint = if (canGoForward) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                        )
                    }
                    IconButton(
                        onClick = onBookmarkClick,
                        modifier = Modifier.testTag("menu_bookmark_button"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = stringResource(
                                if (isBookmarked) R.string.cd_remove_bookmark else R.string.cd_bookmark,
                            ),
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(
                        onClick = onSavePdfClick,
                        modifier = Modifier.testTag("menu_save_pdf_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = stringResource(R.string.save_as_pdf),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(
                        onClick = onShareClick,
                        modifier = Modifier.testTag("menu_share_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.menu_share),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(
                        onClick = onReloadClick,
                        modifier = Modifier.testTag("menu_reload_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.cd_reload),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 1-Tap Dark Mode Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleDarkMode)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("menu_dark_mode_row"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.menu_dark_mode),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(
                            if (isDarkMode) R.string.menu_dark_mode_on else R.string.menu_dark_mode_off,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = isDarkMode,
                    onCheckedChange = { onToggleDarkMode() },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Swift Shield (Ad & Tracker Blocker) Quick Pill
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleAdBlock)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("menu_shield_row"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Swift Shield • Ad Blocker",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (adBlockEnabled) "$blockedAdsTotal ads & trackers blocked" else "Paused",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = adBlockEnabled,
                    onCheckedChange = { onToggleAdBlock() },
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        MenuActionRow(
            icon = Icons.Rounded.Language,
            label = "${l10n.languageTitle}: ${activeLang.flag} ${activeLang.scriptIcon} ${activeLang.name}",
            onClick = onOpenLanguagePicker,
            testTag = "menu_language_row",
        )
        MenuActionRow(
            icon = Icons.Rounded.Code,
            label = "Swift Studio • AI Builder",
            onClick = onOpenStudio,
            testTag = "menu_studio_row",
        )
        MenuActionRow(
            icon = Icons.Rounded.Apps,
            label = stringResource(R.string.all_apps_title),
            onClick = onOpenAllApps,
            testTag = "menu_all_apps_row",
        )
        MenuActionRow(
            icon = Icons.Rounded.Dashboard,
            label = "Consoles & Admin Accounts",
            onClick = onOpenConsoles,
            testTag = "menu_consoles_row",
        )
        MenuActionRow(
            icon = Icons.Rounded.Shield,
            label = stringResource(R.string.incognito_tab),
            onClick = onNewIncognitoTab,
            testTag = "menu_incognito_row",
        )

        if (!isStartPage) {
            MenuActionRow(
                icon = Icons.Rounded.OpenInBrowser,
                label = if (isAppMode) stringResource(R.string.all_apps_open_browser) else "Open in App Mode",
                onClick = onToggleAppMode,
                testTag = "menu_toggle_app_mode_row",
            )
            MenuActionRow(
                icon = Icons.Rounded.Key,
                label = "Fill / Save Login",
                onClick = onOpenAutofill,
                testTag = "menu_autofill_row",
            )
            MenuActionRow(
                icon = Icons.Rounded.AddToHomeScreen,
                label = stringResource(R.string.all_apps_home_shortcut),
                onClick = onAddToHomeScreen,
                testTag = "menu_home_shortcut_row",
            )
            MenuActionRow(
                icon = Icons.Rounded.FindInPage,
                label = stringResource(R.string.find_in_page),
                onClick = onFindInPage,
                testTag = "menu_find_row",
            )
            MenuActionRow(
                icon = Icons.Rounded.Translate,
                label = "${l10n.translatePageLabel} (${activeLang.flag} ${activeLang.name})",
                onClick = onTranslatePage,
                testTag = "menu_translate_row",
            )
            MenuActionRow(
                icon = Icons.Rounded.AutoAwesome,
                label = l10n.summarizePageLabel,
                onClick = onSummarizePage,
                testTag = "menu_summarize_row",
            )
            MenuActionRow(
                icon = Icons.Rounded.VolumeUp,
                label = "Reader Mode & Read Aloud",
                onClick = onOpenReaderMode,
                testTag = "menu_reader_mode_row",
            )
            MenuActionRow(
                icon = Icons.Rounded.BookmarkAdd,
                label = "Save for Later / Offline",
                onClick = onSaveToReadingList,
                testTag = "menu_save_reading_list_row",
            )
            MenuActionRow(
                icon = Icons.Rounded.Shield,
                label = "Site Security & SSL Details",
                onClick = onOpenSslInfo,
                testTag = "menu_ssl_info_row",
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onToggleDesktopMode)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("menu_desktop_row"),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.DesktopWindows,
                    contentDescription = null,
                    tint = if (isDesktopMode) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(14.dp))
                Text(
                    text = stringResource(R.string.desktop_site),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = isDesktopMode,
                    onCheckedChange = { onToggleDesktopMode() },
                )
            }
            MenuActionRow(
                icon = Icons.Rounded.Key,
                label = stringResource(R.string.menu_save_login),
                onClick = onSaveLogin,
            )
        }

        // Compact Text Size Stepper
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.FormatSize,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = stringResource(R.string.settings_text_size),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = { onAdjustTextZoom((textZoomPercent - 10).coerceAtLeast(75)) },
                enabled = textZoomPercent > 75,
                modifier = Modifier.testTag("menu_text_zoom_minus"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Decrease text size",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = "$textZoomPercent%",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            IconButton(
                onClick = { onAdjustTextZoom((textZoomPercent + 10).coerceAtMost(160)) },
                enabled = textZoomPercent < 160,
                modifier = Modifier.testTag("menu_text_zoom_plus"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Increase text size",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
        )

        MenuActionRow(Icons.Rounded.CameraAlt, stringResource(R.string.tool_lens), onOpenLens)
        MenuActionRow(Icons.Rounded.AutoAwesome, stringResource(R.string.tool_ask), onOpenAsk)
        MenuActionRow(Icons.Rounded.Key, stringResource(R.string.passwords_title), onOpenPasswords)
        MenuActionRow(Icons.Rounded.AutoStories, "Reading List & Offline", onOpenReadingList, testTag = "menu_reading_list_row")
        MenuActionRow(Icons.Rounded.Bookmarks, stringResource(R.string.tool_bookmarks), onOpenBookmarks)
        MenuActionRow(Icons.Rounded.History, stringResource(R.string.tool_history), onOpenHistory)
        MenuActionRow(Icons.Rounded.Download, stringResource(R.string.tool_downloads), onOpenDownloads)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleForceDarkWeb)
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag("menu_force_dark_web_row"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.DarkMode,
                contentDescription = null,
                tint = if (forceDarkWebEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = "Force Dark Websites",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Switch(checked = forceDarkWebEnabled, onCheckedChange = { onToggleForceDarkWeb() })
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleAddressBarBottom)
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .testTag("menu_bottom_address_bar_row"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.SwapVert,
                contentDescription = null,
                tint = if (addressBarAtBottom) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = "Bottom Address Bar",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Switch(checked = addressBarAtBottom, onCheckedChange = { onToggleAddressBarBottom() })
        }
        MenuActionRow(
            Icons.Rounded.Search,
            "${stringResource(R.string.menu_search_engine)}: ${searchEngine.displayName}",
            onOpenEnginePicker,
        )
        MenuActionRow(
            Icons.Rounded.DeleteSweep,
            stringResource(R.string.clear_browsing_data),
            onOpenClearData,
            testTag = "menu_clear_data_row",
        )
        MenuActionRow(Icons.Rounded.AutoAwesome, stringResource(R.string.menu_rerun_setup), onOpenSetup)
        MenuActionRow(Icons.Rounded.Settings, stringResource(R.string.menu_settings), onOpenSettings)
    }
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun FindInPageBar(
    query: String,
    matchIndex: Int,
    matchCount: Int,
    onQueryChange: (String) -> Unit,
    onFindPrev: () -> Unit,
    onFindNext: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.find_in_page_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onFindNext() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("find_in_page_input"),
                )
            }
            Spacer(Modifier.width(6.dp))
            if (query.isNotEmpty()) {
                Text(
                    text = if (matchCount == 0) "0/0" else "${matchIndex + 1}/$matchCount",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = onFindPrev,
                enabled = matchCount > 0,
                modifier = Modifier.testTag("find_prev_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Previous match",
                    tint = if (matchCount > 0) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                )
            }
            IconButton(
                onClick = onFindNext,
                enabled = matchCount > 0,
                modifier = Modifier.testTag("find_next_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Next match",
                    tint = if (matchCount > 0) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                )
            }
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("find_close_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close find bar",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
fun ClearBrowsingDataDialog(
    onDismiss: () -> Unit,
    onConfirm: (clearHistory: Boolean, clearDownloads: Boolean, clearCookiesAndCache: Boolean) -> Unit,
) {
    var clearHistory by remember { mutableStateOf(true) }
    var clearDownloads by remember { mutableStateOf(false) }
    var clearCookiesAndCache by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.clear_browsing_data)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Choose which local browsing data to clear from this device:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))
                ClearDataCheckRow("Browsing history", clearHistory) { clearHistory = it }
                ClearDataCheckRow("Downloads list", clearDownloads) { clearDownloads = it }
                ClearDataCheckRow("Cookies & site cache", clearCookiesAndCache) { clearCookiesAndCache = it }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(clearHistory, clearDownloads, clearCookiesAndCache)
                    onDismiss()
                },
                enabled = clearHistory || clearDownloads || clearCookiesAndCache,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
                modifier = Modifier.testTag("confirm_clear_data_button"),
            ) {
                Text(stringResource(R.string.action_clear))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun ClearDataCheckRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
