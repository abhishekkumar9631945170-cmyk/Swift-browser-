package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CuratedWorldWebApps
import com.example.data.WebAppCategories
import com.example.data.WorldWebApp
import com.example.data.buildMonogram
import com.example.data.extractDomain
import com.example.data.local.CustomWebAppEntity
import com.example.ui.components.SubScreenTopBar
import com.example.ui.pinWebAppShortcut

private val CustomAppPalette = listOf(
    0xFF0F62FE,
    0xFF008B8B,
    0xFFDC2626,
    0xFF7C3AED,
    0xFF16A34A,
    0xFFD97706,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AllAppsScreen(
    customApps: List<CustomWebAppEntity>,
    pinnedAppIds: Set<String>,
    onOpenApp: (WorldWebApp, Boolean, Boolean) -> Unit,
    onOpenCustomUrl: (String, String) -> Unit,
    onAddCustomApp: (String, String, String, Boolean, Long, Boolean) -> Unit,
    onDeleteCustomApp: (Long) -> Unit,
    onTogglePinApp: (String) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    initialCategory: String = "All",
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember(initialCategory) { mutableStateOf(initialCategory) }
    var manageMode by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedAppForOptions by remember { mutableStateOf<WorldWebApp?>(null) }

    val mappedCustomApps = remember(customApps) {
        customApps.map { entity ->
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
        }
    }

    val allApps = remember(mappedCustomApps) {
        mappedCustomApps + CuratedWorldWebApps
    }

    val filteredApps = remember(allApps, searchQuery, selectedCategory, pinnedAppIds) {
        val q = searchQuery.trim().lowercase()
        allApps.filter { app ->
            val categoryMatch = when (selectedCategory) {
                "All" -> true
                "Pinned" -> pinnedAppIds.contains(app.id)
                else -> app.category.equals(selectedCategory, ignoreCase = true)
            }
            val queryMatch = if (q.isEmpty()) {
                true
            } else {
                app.name.lowercase().contains(q) ||
                    app.url.lowercase().contains(q) ||
                    app.category.lowercase().contains(q) ||
                    app.description.lowercase().contains(q)
            }
            categoryMatch && queryMatch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        SubScreenTopBar(
            title = stringResource(R.string.all_apps_title),
            subtitle = "${allApps.size} apps • ${stringResource(R.string.all_apps_subtitle)}",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = { manageMode = !manageMode },
                    modifier = Modifier.testTag("all_apps_manage_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Manage pinned apps",
                        tint = if (manageMode) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.testTag("all_apps_add_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.all_apps_add),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            },
        )

        // Search or Direct Web App URL Input
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(50.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = stringResource(R.string.all_apps_search_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                if (searchQuery.isNotBlank()) {
                                    if (filteredApps.size == 1 && !searchQuery.contains('.')) {
                                        onOpenApp(filteredApps.first(), true, false)
                                    } else {
                                        onOpenCustomUrl(extractDomain(searchQuery), searchQuery)
                                    }
                                }
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("all_apps_search_input"),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Instant "Launch any URL as App" chip when user types something
        if (searchQuery.isNotBlank()) {
            val trimmed = searchQuery.trim()
            val label = if (trimmed.contains('.')) "Open $trimmed as Web App" else "Search & open \"$trimmed\""
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        onOpenCustomUrl(
                            trimmed.substringBefore('/').ifBlank { "Web App" },
                            trimmed,
                        )
                    }
                    .testTag("all_apps_launch_url_chip"),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Category Chips Row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(WebAppCategories) { category ->
                val selected = selectedCategory == category
                val label = if (category == "Pinned") "Pinned (${pinnedAppIds.size})" else category
                FilterChip(
                    selected = selected,
                    onClick = { selectedCategory = category },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.testTag("apps_cat_${category.lowercase().replace(' ', '_')}"),
                )
            }
        }

        if (selectedCategory == "Govt Sites" || selectedCategory == "Govt Apps") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            ) {
                Text(
                    text = "Official government portals open directly over HTTPS (.gov.in, .nic.in, .gov, .int).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        } else if (selectedCategory == "Consoles") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
            ) {
                Text(
                    text = "Developer, cloud, store, SEO & business consoles open in Desktop Mode inside Swift Browse for full dashboard access.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        if (manageMode) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
            ) {
                Text(
                    text = "Tap any app to Pin, Add to Home screen, or run in Desktop mode.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.all_apps_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.all_apps_empty_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.all_apps_add))
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(filteredApps, key = { it.id }) { app ->
                    val isPinned = pinnedAppIds.contains(app.id)
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .combinedClickable(
                                onClick = {
                                    if (manageMode) {
                                        selectedAppForOptions = app
                                    } else {
                                        onOpenApp(app, true, false)
                                    }
                                },
                                onLongClick = { selectedAppForOptions = app },
                            )
                            .padding(vertical = 8.dp, horizontal = 2.dp)
                            .testTag("world_app_${app.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isPinned) 1.5.dp else 1.dp,
                                    color = if (isPinned) app.color.copy(alpha = 0.55f)
                                    else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                tonalElevation = 1.dp,
                                modifier = Modifier.size(56.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(app.color.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = app.monogram,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = app.color,
                                    )
                                }
                            }
                            if (isPinned) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                        .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PushPin,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(9.dp),
                                    )
                                }
                            } else if (app.isOfficialGovt || app.isConsole) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (app.isOfficialGovt) MaterialTheme.colorScheme.secondary
                                            else MaterialTheme.colorScheme.tertiary,
                                        )
                                        .border(1.dp, MaterialTheme.colorScheme.background, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (app.isOfficialGovt) "GOV" else "DEV",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = androidx.compose.ui.unit.TextUnit(8f, androidx.compose.ui.unit.TextUnitType.Sp),
                                        ),
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = app.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }

    val targetApp = selectedAppForOptions
    if (targetApp != null) {
        val isPinned = pinnedAppIds.contains(targetApp.id)
        ModalBottomSheet(
            onDismissRequest = { selectedAppForOptions = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(targetApp.color.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = targetApp.monogram,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = targetApp.color,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = targetApp.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = when {
                                targetApp.isOfficialGovt -> "Official Govt Portal • "
                                targetApp.isConsole -> "Console Dashboard • "
                                else -> ""
                            } + "${targetApp.region} • ${extractDomain(targetApp.url)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                AppOptionRow(Icons.Rounded.Public, "Open in App Mode") {
                    selectedAppForOptions = null
                    onOpenApp(targetApp, true, false)
                }
                AppOptionRow(Icons.Rounded.DesktopWindows, "Open in Desktop Mode") {
                    selectedAppForOptions = null
                    onOpenApp(targetApp, true, true)
                }
                AppOptionRow(Icons.Rounded.OpenInBrowser, "Open in Regular Browser Tab") {
                    selectedAppForOptions = null
                    onOpenApp(targetApp, false, false)
                }
                AppOptionRow(
                    Icons.Rounded.PushPin,
                    if (isPinned) "Unpin from Start Page" else "Pin to Start Page",
                ) {
                    onTogglePinApp(targetApp.id)
                    selectedAppForOptions = null
                }
                AppOptionRow(
                    Icons.Rounded.AddToHomeScreen,
                    stringResource(R.string.all_apps_home_shortcut),
                ) {
                    val pinned = pinWebAppShortcut(
                        context = context,
                        id = targetApp.id,
                        appName = targetApp.name,
                        url = targetApp.url,
                        desktopPreferred = targetApp.desktopPreferred,
                    )
                    onNotify(
                        if (pinned) "Shortcut requested for ${targetApp.name}"
                        else "Home screen pinning not supported on this launcher",
                    )
                    selectedAppForOptions = null
                }
                if (targetApp.isCustom) {
                    AppOptionRow(Icons.Rounded.Delete, "Remove custom app") {
                        val dbId = targetApp.id.removePrefix("custom_").toLongOrNull()
                        if (dbId != null) onDeleteCustomApp(dbId)
                        selectedAppForOptions = null
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddCustomWebAppDialog(
            prefillUrl = if (searchQuery.contains('.')) searchQuery.trim() else "",
            onDismiss = { showAddDialog = false },
            onSave = { name, url, category, desktop, colorHex, pin ->
                onAddCustomApp(name, url, category, desktop, colorHex, pin)
                showAddDialog = false
            },
        )
    }
}

@Composable
private fun AppOptionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 13.dp),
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
private fun AddCustomWebAppDialog(
    prefillUrl: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Boolean, Long, Boolean) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf(prefillUrl) }
    var category by remember { mutableStateOf("Productivity") }
    var desktopMode by remember { mutableStateOf(false) }
    var pinToStart by remember { mutableStateOf(true) }
    var selectedColor by remember { mutableLongStateOf(CustomAppPalette.first()) }

    val selectableCategories = remember {
        WebAppCategories.filter { it != "All" && it != "Pinned" }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.all_apps_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.all_apps_field_name)) },
                    placeholder = { Text("e.g. Zoom, TikTok, My Portal") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_app_name_input"),
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(stringResource(R.string.all_apps_field_url)) },
                    placeholder = { Text("https://example.com") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_app_url_input"),
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(selectableCategories) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CustomAppPalette.forEach { hex ->
                        val isChosen = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (isChosen) 3.dp else 0.dp,
                                    color = if (isChosen) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape,
                                )
                                .clickable { selectedColor = hex },
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { desktopMode = !desktopMode },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.all_apps_desktop_toggle),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = desktopMode, onCheckedChange = { desktopMode = it })
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { pinToStart = !pinToStart },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Pin to Start Page",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = pinToStart, onCheckedChange = { pinToStart = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, url, category, desktopMode, selectedColor, pinToStart) },
                enabled = url.isNotBlank(),
                modifier = Modifier.testTag("custom_app_save_button"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
