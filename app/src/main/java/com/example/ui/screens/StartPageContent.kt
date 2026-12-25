package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DefaultQuickShortcuts
import com.example.data.QuickShortcut
import com.example.data.SearchEngine
import com.example.data.WorldWebApp
import com.example.data.evaluateInlineMath
import com.example.data.extractDomain
import com.example.data.localizedStringsFor
import com.example.data.local.BookmarkEntity
import com.example.data.looksLikeQuestion
import com.example.ui.components.LanguageChipButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SwiftBrandMark

@Composable
fun StartPageContent(
    searchEngine: SearchEngine,
    appLanguage: String,
    pinnedApps: List<WorldWebApp>,
    totalAppsCount: Int,
    bookmarks: List<BookmarkEntity>,
    historyCount: Int,
    downloadsCount: Int,
    passwordsCount: Int,
    readingListCount: Int = 0,
    blockedAdsTotal: Int = 0,
    studioProjectsCount: Int,
    isDarkMode: Boolean,
    isIncognito: Boolean,
    openShortcutsInNewTab: Boolean,
    onToggleDarkMode: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onSearchSubmit: (String) -> Unit,
    onVoiceSearch: () -> Unit,
    onAskQuestion: (String?) -> Unit,
    onOpenStudio: () -> Unit,
    onOpenLens: () -> Unit,
    onOpenAllApps: () -> Unit,
    onOpenConsoles: () -> Unit,
    onOpenWebApp: (WorldWebApp) -> Unit,
    onOpenUrl: (String, Boolean) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenReadingList: () -> Unit = {},
    onOpenHistory: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenPasswords: () -> Unit,
    onOpenSettings: () -> Unit,
    onNotify: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var searchText by remember { mutableStateOf("") }
    val inlineMathAnswer = remember(searchText) { evaluateInlineMath(searchText) }
    val l10n = remember(appLanguage) { localizedStringsFor(appLanguage) }
    val primary = if (isIncognito) Color(0xFF94A3B8) else MaterialTheme.colorScheme.primary
    val secondary = if (isIncognito) Color(0xFF475569) else MaterialTheme.colorScheme.secondary
    val pageBackground = if (isIncognito) Color(0xFF0B0E14) else MaterialTheme.colorScheme.background
    val titleColor = if (isIncognito) Color.White else MaterialTheme.colorScheme.onBackground
    val mutedColor = if (isIncognito) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(pageBackground)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 0.5f, size.height * 0.04f),
                        radius = size.width * 0.78f,
                    ),
                    radius = size.width * 0.78f,
                    center = Offset(size.width * 0.5f, size.height * 0.04f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(secondary.copy(alpha = 0.09f), Color.Transparent),
                        center = Offset(size.width * 0.92f, size.height * 0.34f),
                        radius = size.width * 0.55f,
                    ),
                    radius = size.width * 0.55f,
                    center = Offset(size.width * 0.92f, size.height * 0.34f),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            // Top Brand & 1-tap Dark Mode Toggle Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isIncognito) {
                    SwiftBrandMark(size = 38.dp, isCircular = true)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Incognito",
                            style = MaterialTheme.typography.headlineSmall,
                            color = titleColor,
                        )
                        Text(
                            text = "Private session",
                            style = MaterialTheme.typography.bodySmall,
                            color = mutedColor,
                        )
                    }
                } else {
                    Text(
                        text = l10n.tagline,
                        style = MaterialTheme.typography.labelLarge,
                        color = mutedColor,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                LanguageChipButton(
                    languageName = appLanguage,
                    onClick = onOpenLanguagePicker,
                    testTag = "start_language_picker_chip",
                )
                Spacer(Modifier.width(4.dp))
                IconButton(
                    onClick = onToggleDarkMode,
                    modifier = Modifier.testTag("start_dark_mode_toggle"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = stringResource(R.string.cd_toggle_dark_mode),
                            tint = if (isDarkMode) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(if (isIncognito) 16.dp else 18.dp))

            if (!isIncognito) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SwiftBrandMark(
                        size = 76.dp,
                        isCircular = true,
                        modifier = Modifier.testTag("start_hero_s_emblem"),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = titleColor,
                    )
                }
            }

            if (isIncognito) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF171C28),
                    border = BorderStroke(1.dp, Color(0xFF2E374D)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                        .testTag("start_incognito_banner"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF232B3D)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.incognito_badge),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                            Text(
                                text = "Pages you visit here won't appear in history.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8),
                            )
                        }
                    }
                }
            }

            // Elevated Floating Omnibox Search Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                tonalElevation = 2.dp,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 8.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        SwiftBrandMark(size = 34.dp, isCircular = true)
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (searchText.isEmpty()) {
                            Text(
                                text = l10n.searchHint,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    if (searchText.isNotBlank()) {
                                        onSearchSubmit(searchText)
                                        searchText = ""
                                    }
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_search_input"),
                        )
                    }
                    IconButton(
                        onClick = onVoiceSearch,
                        modifier = Modifier.testTag("start_voice_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = stringResource(R.string.cd_voice_search),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    IconButton(
                        onClick = onOpenLens,
                        modifier = Modifier.testTag("start_lens_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = stringResource(R.string.cd_open_lens),
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    IconButton(
                        onClick = {
                            if (searchText.isNotBlank()) {
                                onSearchSubmit(searchText)
                                searchText = ""
                            }
                        },
                        modifier = Modifier.testTag("start_search_submit"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.search_hint),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (inlineMathAnswer != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                                as? android.content.ClipboardManager
                            cm?.setPrimaryClip(android.content.ClipData.newPlainText("Answer", inlineMathAnswer))
                            onNotify("Copied = $inlineMathAnswer")
                        }
                        .testTag("omnibox_math_result_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "= $inlineMathAnswer",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy result",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            // Dual Action Row: Search Engine info + Instant Answer ("Ask") CTA
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Swift Search • ${searchEngine.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = mutedColor,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onOpenStudio)
                            .testTag("start_open_studio_chip"),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.30f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Code,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Studio",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                val prompt = searchText.trim().takeIf { it.isNotEmpty() }
                                onAskQuestion(prompt)
                                searchText = ""
                            }
                            .testTag("start_ask_ai_chip"),
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (looksLikeQuestion(searchText)) "Ask Swift AI" else "Swift AI",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // World Web Apps Launcher Strip ("Run any app worldwide")
            SectionHeader(
                title = l10n.worldApps,
                actionLabel = "All ($totalAppsCount)",
                onAction = onOpenAllApps,
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(pinnedApps.take(12), key = { it.id }) { app ->
                    Column(
                        modifier = Modifier
                            .width(68.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenWebApp(app) }
                            .padding(vertical = 4.dp)
                            .testTag("start_pinned_app_${app.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            tonalElevation = 1.dp,
                            modifier = Modifier.size(52.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(app.color.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = app.monogram,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = app.color,
                                )
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = titleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                item(key = "all_apps_more_tile") {
                    Column(
                        modifier = Modifier
                            .width(68.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenAllApps)
                            .padding(vertical = 4.dp)
                            .testTag("start_more_apps_button"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            modifier = Modifier.size(52.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Apps,
                                    contentDescription = stringResource(R.string.tool_all_apps),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = stringResource(R.string.tool_all_apps),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Quick Shortcuts 4x2 Grid
            SectionHeader(title = l10n.quickShortcuts)
            Spacer(Modifier.height(12.dp))
            val firstRow = DefaultQuickShortcuts.take(4)
            val secondRow = DefaultQuickShortcuts.drop(4).take(4)
            ShortcutRow(
                shortcuts = firstRow,
                isDarkMode = isDarkMode || isIncognito,
                onClick = { onOpenUrl(it.url, openShortcutsInNewTab) },
            )
            Spacer(Modifier.height(12.dp))
            ShortcutRow(
                shortcuts = secondRow,
                isDarkMode = isDarkMode || isIncognito,
                onClick = { onOpenUrl(it.url, openShortcutsInNewTab) },
            )

            if (bookmarks.isNotEmpty()) {
                Spacer(Modifier.height(26.dp))
                SectionHeader(
                    title = l10n.bookmarks,
                    actionLabel = l10n.seeAll,
                    onAction = onOpenBookmarks,
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                ) {
                    items(bookmarks.take(8), key = { it.id }) { bookmark ->
                        BookmarkChipCard(
                            bookmark = bookmark,
                            onClick = { onOpenUrl(bookmark.url, openShortcutsInNewTab) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(26.dp))

            // Library & Setup Grid
            SectionHeader(title = l10n.libraryTools)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LibraryToolCard(
                    icon = Icons.Rounded.AutoAwesome,
                    title = l10n.askAiTitle,
                    meta = "Chat, write & photo",
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = { onAskQuestion(null) },
                    testTag = "tool_ask_card",
                    modifier = Modifier.weight(1f),
                )
                LibraryToolCard(
                    icon = Icons.Rounded.Key,
                    title = l10n.passwordsLabel,
                    meta = if (passwordsCount == 0) "Encrypted" else "$passwordsCount logins",
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenPasswords,
                    testTag = "tool_passwords_card",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LibraryToolCard(
                    icon = Icons.Rounded.Bookmarks,
                    title = l10n.bookmarks,
                    meta = "${bookmarks.size} saved",
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onOpenBookmarks,
                    testTag = "tool_bookmarks_card",
                    modifier = Modifier.weight(1f),
                )
                LibraryToolCard(
                    icon = Icons.Rounded.History,
                    title = l10n.historyLabel,
                    meta = if (historyCount == 0) "Empty" else "$historyCount visited",
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenHistory,
                    testTag = "tool_history_card",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LibraryToolCard(
                    icon = Icons.Rounded.Download,
                    title = l10n.downloadsLabel,
                    meta = if (downloadsCount == 0) "No files" else "$downloadsCount files",
                    accent = MaterialTheme.colorScheme.tertiary,
                    onClick = onOpenDownloads,
                    testTag = "tool_downloads_card",
                    modifier = Modifier.weight(1f),
                )
                LibraryToolCard(
                    icon = Icons.Rounded.Tune,
                    title = l10n.settingsLabel,
                    meta = "Theme & language",
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onOpenSettings,
                    testTag = "tool_settings_card",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                LibraryToolCard(
                    icon = Icons.Rounded.AutoStories,
                    title = "Reading List",
                    meta = if (readingListCount == 0) "Read offline" else "$readingListCount saved",
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = onOpenReadingList,
                    testTag = "tool_reading_list_card",
                    modifier = Modifier.weight(1f),
                )
                LibraryToolCard(
                    icon = Icons.Rounded.Shield,
                    title = "Swift Shield",
                    meta = "$blockedAdsTotal blocked",
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onOpenSettings,
                    testTag = "tool_shield_card",
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenStudio)
                    .testTag("tool_studio_card"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SwiftBrandMark(size = 42.dp, isCircular = true)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = l10n.studioTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = if (studioProjectsCount > 0) {
                                "${l10n.studioDesc} • $studioProjectsCount"
                            } else {
                                l10n.studioDesc
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Text(
                            text = "OPEN",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            LibraryToolCard(
                icon = Icons.Rounded.Dashboard,
                title = l10n.consolesTitle,
                meta = "Play, Cloud, Firebase, Search, AWS, Analytics, Meta & more",
                accent = MaterialTheme.colorScheme.tertiary,
                onClick = onOpenConsoles,
                testTag = "tool_consoles_card",
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ShortcutRow(
    shortcuts: List<QuickShortcut>,
    isDarkMode: Boolean,
    onClick: (QuickShortcut) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        shortcuts.forEach { shortcut ->
            val iconColor = if (isDarkMode && shortcut.color.luminance() < 0.12f) {
                Color(0xFF93C5FD)
            } else {
                shortcut.color
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onClick(shortcut) }
                    .padding(vertical = 8.dp, horizontal = 4.dp)
                    .testTag("shortcut_${shortcut.title.lowercase().replace(' ', '_')}"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    tonalElevation = 1.dp,
                    modifier = Modifier.size(54.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(iconColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = shortcut.monogram,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = iconColor,
                        )
                    }
                }
                Spacer(Modifier.height(7.dp))
                Text(
                    text = shortcut.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun BookmarkChipCard(
    bookmark: BookmarkEntity,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .widthIn(min = 148.dp, max = 190.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = bookmark.title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = extractDomain(bookmark.url),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun LibraryToolCard(
    icon: ImageVector,
    title: String,
    meta: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = meta,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
