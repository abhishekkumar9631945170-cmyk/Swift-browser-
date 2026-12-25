package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BrowserTab
import com.example.data.TabGroupPalette
import com.example.ui.components.SubScreenTopBar

@Composable
fun TabsScreen(
    tabs: List<BrowserTab>,
    activeTabIndex: Int,
    recentlyClosedCount: Int = 0,
    onSelectTab: (Int) -> Unit,
    onCloseTab: (String) -> Unit,
    onDuplicateTab: (String) -> Unit = {},
    onTogglePinTab: (String) -> Unit = {},
    onSetTabGroupColor: (String, Long?) -> Unit = { _, _ -> },
    onReopenClosedTab: () -> Unit = {},
    onCloseAll: () -> Unit,
    onNewTab: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val activeTab = tabs.getOrNull(activeTabIndex)
    var showIncognitoSection by remember { mutableStateOf(activeTab?.isIncognito == true) }

    val normalTabs = tabs.mapIndexed { idx, tab -> idx to tab }
        .filter { !it.second.isIncognito }
        .sortedByDescending { it.second.isPinned }
    val incognitoTabs = tabs.mapIndexed { idx, tab -> idx to tab }
        .filter { it.second.isIncognito }
        .sortedByDescending { it.second.isPinned }
    val displayed = if (showIncognitoSection) incognitoTabs else normalTabs

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(if (showIncognitoSection) Color(0xFF0B0E14) else MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        SubScreenTopBar(
            title = if (showIncognitoSection) "Incognito Tabs" else stringResource(R.string.tabs_title),
            subtitle = "${displayed.size} open",
            onBack = onBack,
            trailing = {
                TextButton(
                    onClick = onCloseAll,
                    modifier = Modifier.testTag("tabs_close_all_button"),
                ) {
                    Text(text = stringResource(R.string.tabs_close_all))
                }
            },
        )

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            SegmentedButton(
                selected = !showIncognitoSection,
                onClick = { showIncognitoSection = false },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("tabs_filter_normal"),
            ) {
                Text("Tabs (${normalTabs.size})")
            }
            SegmentedButton(
                selected = showIncognitoSection,
                onClick = { showIncognitoSection = true },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = {
                    Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                modifier = Modifier.testTag("tabs_filter_incognito"),
            ) {
                Text("Private (${incognitoTabs.size})")
            }
        }

        if (!showIncognitoSection && recentlyClosedCount > 0) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onReopenClosedTab)
                    .testTag("tabs_reopen_closed_banner"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Restore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Reopen last closed tab ($recentlyClosedCount saved)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "UNDO",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        if (displayed.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = if (showIncognitoSection) Icons.Rounded.Shield else Icons.Rounded.Public,
                        contentDescription = null,
                        tint = if (showIncognitoSection) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = if (showIncognitoSection) "No private tabs open" else "No regular tabs open",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (showIncognitoSection) Color.White else MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (showIncognitoSection) {
                            "Incognito tabs never save browsing history in Swift Browse."
                        } else {
                            "Tap New Tab below to start browsing."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (showIncognitoSection) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(displayed, key = { it.second.id }) { (index, tab) ->
                    val isActive = index == activeTabIndex
                    val cardSurface = if (tab.isIncognito) Color(0xFF171C28) else MaterialTheme.colorScheme.surface
                    val headerSurface = when {
                        tab.isIncognito -> Color(0xFF232B3D)
                        isActive -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else -> MaterialTheme.colorScheme.surfaceContainer
                    }
                    val cardTextColor = if (tab.isIncognito) Color.White else MaterialTheme.colorScheme.onSurface
                    val groupColor = tab.groupColorHex?.let { Color(it) }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectTab(index) }
                            .testTag("tab_card_$index"),
                        shape = RoundedCornerShape(20.dp),
                        color = cardSurface,
                        border = BorderStroke(
                            width = if (isActive || groupColor != null) 2.dp else 1.dp,
                            color = when {
                                groupColor != null -> groupColor
                                isActive && tab.isIncognito -> Color(0xFF94A3B8)
                                isActive -> MaterialTheme.colorScheme.primary
                                tab.isIncognito -> Color(0xFF2E374D)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        shadowElevation = if (isActive) 3.dp else 0.dp,
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            if (groupColor != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .background(groupColor),
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(headerSurface)
                                    .padding(start = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = when {
                                        tab.isIncognito -> Icons.Rounded.Shield
                                        tab.isStartPage -> Icons.Rounded.Home
                                        else -> Icons.Rounded.Public
                                    },
                                    contentDescription = null,
                                    tint = if (tab.isIncognito) Color(0xFFCBD5E1)
                                    else if (isActive) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tab.displayHost,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = cardTextColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = { onCloseTab(tab.id) },
                                    modifier = Modifier.testTag("close_tab_button_$index"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_close_tab),
                                        tint = if (tab.isIncognito) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = tab.title.ifBlank { stringResource(R.string.start_page) },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = cardTextColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    if (tab.isDesktopMode) {
                                        Text(
                                            text = "Desktop site",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    } else if (tab.isStartPage) {
                                        Text(
                                            text = if (tab.isIncognito) "History not saved" else "Quick shortcuts & search",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (tab.isIncognito) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(0.75f)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (tab.isIncognito) Color(0xFF2B3447)
                                                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                ),
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    if (isActive) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(if (tab.isIncognito) Color(0xFF334155) else MaterialTheme.colorScheme.primary)
                                                .padding(horizontal = 8.dp, vertical = 3.dp),
                                        ) {
                                            Text(
                                                text = stringResource(R.string.tabs_active),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                            )
                                        }
                                    } else {
                                        Spacer(Modifier.width(1.dp))
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onTogglePinTab(tab.id) },
                                            modifier = Modifier.testTag("pin_tab_button_$index"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PushPin,
                                                contentDescription = if (tab.isPinned) "Unpin tab" else "Pin tab",
                                                tint = if (tab.isPinned) {
                                                    MaterialTheme.colorScheme.primary
                                                } else if (tab.isIncognito) {
                                                    Color(0xFF94A3B8)
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDuplicateTab(tab.id) },
                                            modifier = Modifier.testTag("duplicate_tab_button_$index"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ContentCopy,
                                                contentDescription = "Duplicate tab",
                                                tint = if (tab.isIncognito) Color(0xFF94A3B8) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                            // Lightweight color group dots bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                val nextGroupColors = TabGroupPalette.filter { it.colorHex != null }
                                nextGroupColors.forEach { option ->
                                    val c = Color(option.colorHex!!)
                                    val isSelected = tab.groupColorHex == option.colorHex
                                    Box(
                                        modifier = Modifier
                                            .size(if (isSelected) 13.dp else 9.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) c else c.copy(alpha = 0.42f))
                                            .clickable {
                                                onSetTabGroupColor(
                                                    tab.id,
                                                    if (isSelected) null else option.colorHex,
                                                )
                                            },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Bar: New Tab + New Private Tab
        Surface(
            color = if (showIncognitoSection) Color(0xFF131823) else MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { onNewTab(true) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("new_incognito_tab_button"),
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Private", maxLines = 1)
                }
                Button(
                    onClick = { onNewTab(false) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(52.dp)
                        .testTag("new_tab_button"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_new_tab))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.new_tab),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}
