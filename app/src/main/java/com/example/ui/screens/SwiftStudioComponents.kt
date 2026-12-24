package com.example.ui.screens

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.local.StudioProjectEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class StudioTemplate(
    val title: String,
    val subtitle: String,
    val prompt: String,
    val accent: Color,
)

val StudioStarterTemplates = listOf(
    StudioTemplate(
        title = "Portfolio Website",
        subtitle = "Projects, skills & contact",
        prompt = "Build a sleek modern personal developer portfolio website with a hero section, animated skills bars, project cards grid, and a working contact form with confirmation message.",
        accent = Color(0xFF0F62FE),
    ),
    StudioTemplate(
        title = "Expense Tracker",
        subtitle = "Daily budget in INR ₹",
        prompt = "Build a mobile-friendly daily expense tracker app in Indian Rupees (₹) where users can add income or expense with category, delete entries, see total balance, and save data in localStorage.",
        accent = Color(0xFF008B8B),
    ),
    StudioTemplate(
        title = "Smart Calculator",
        subtitle = "Buttons, % & history",
        prompt = "Build a beautiful modern calculator app with smooth rounded buttons, percentages, clear/backspace, keyboard support, and a collapsible calculation history list.",
        accent = Color(0xFF7C3AED),
    ),
    StudioTemplate(
        title = "Quiz Game",
        subtitle = "Timer, score & answers",
        prompt = "Build an interactive Science & GK quiz game with 10 real questions, a countdown timer, instant green/red feedback, final score summary, and a Play Again button.",
        accent = Color(0xFFEA580C),
    ),
    StudioTemplate(
        title = "Study Todo App",
        subtitle = "Tasks, filters & progress",
        prompt = "Build a clean study task manager app with add/complete/delete tasks, priority badges, All/Pending/Done filters, a visual progress bar, and localStorage persistence.",
        accent = Color(0xFF15803D),
    ),
    StudioTemplate(
        title = "Business Landing",
        subtitle = "Hero, pricing & booking",
        prompt = "Build a responsive landing page for a modern digital studio & cafe with a gradient hero banner, services/menu cards, customer reviews, pricing section, and a quick inquiry modal.",
        accent = Color(0xFFDB2777),
    ),
)

val StudioQuickTweaks = listOf(
    "Switch to sleek dark mode",
    "Add smooth animations & hover effects",
    "Translate all labels into Hindi",
    "Improve mobile spacing & buttons",
    "Add a search bar & filter",
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun StudioPreviewPane(
    htmlCode: String,
    reloadToken: Int,
    desktopPreview: Boolean,
    isFullscreen: Boolean,
    onToggleDesktop: () -> Unit,
    onReload: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onShareCode: () -> Unit,
    onGoToBuild: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (htmlCode.isBlank()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(64.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Web,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "No live preview yet",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Describe a website or app in the Build tab to run it live right here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = onGoToBuild,
                    modifier = Modifier.testTag("studio_preview_go_build"),
                ) {
                    Text("Go to Build")
                }
            }
        }
        return
    }

    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var lastLoadedSignature by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Preview Toolbar
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF16A34A)),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (desktopPreview) "Desktop Preview" else "Live Mobile Preview",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(
                    onClick = onToggleDesktop,
                    modifier = Modifier.testTag("studio_toggle_viewport"),
                ) {
                    Icon(
                        imageVector = if (desktopPreview) Icons.Rounded.Smartphone else Icons.Rounded.DesktopWindows,
                        contentDescription = if (desktopPreview) "Switch to mobile preview" else "Switch to desktop preview",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(
                    onClick = onReload,
                    modifier = Modifier.testTag("studio_reload_preview"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reload live preview",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(
                    onClick = onToggleFullscreen,
                    modifier = Modifier.testTag("studio_fullscreen_preview"),
                ) {
                    Icon(
                        imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                        contentDescription = if (isFullscreen) "Exit fullscreen" else "Fullscreen preview",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(
                    onClick = onShareCode,
                    modifier = Modifier.testTag("studio_share_preview"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share HTML code",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Sandboxed WebView Live Preview
        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color.White),
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    settings.setSupportZoom(true)
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false
                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    webChromeClient = WebChromeClient()
                    webViewClient = WebViewClient()
                    webViewRef = this
                }
            },
            update = { webView ->
                webView.settings.useWideViewPort = desktopPreview
                webView.settings.loadWithOverviewMode = desktopPreview
                val signature = "${htmlCode.hashCode()}|$reloadToken|$desktopPreview"
                if (signature != lastLoadedSignature) {
                    lastLoadedSignature = signature
                    val viewportHtml = if (desktopPreview && htmlCode.contains("width=device-width")) {
                        htmlCode.replace("width=device-width, initial-scale=1.0", "width=1024")
                    } else {
                        htmlCode
                    }
                    webView.loadDataWithBaseURL(
                        "https://swift.studio.local/",
                        viewportHtml,
                        "text/html",
                        "UTF-8",
                        null,
                    )
                }
            },
        )
    }
}

@Composable
fun StudioCodePane(
    htmlCode: String,
    isStreaming: Boolean,
    onCopyCode: (String) -> Unit,
    onSaveEditedCode: (String, Boolean) -> Unit,
    onShareCode: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isEditing by remember { mutableStateOf(false) }
    var draftCode by remember(htmlCode, isEditing) { mutableStateOf(htmlCode) }

    LaunchedEffect(isStreaming) {
        if (isStreaming) isEditing = false
    }

    val displayed = if (isEditing) draftCode else htmlCode
    val sizeKb = String.format(Locale.US, "%.1f KB", displayed.toByteArray().size / 1024.0)
    val lineCount = if (displayed.isBlank()) 0 else displayed.count { it == '\n' } + 1

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0B111E)),
    ) {
        // Code Header Bar
        Surface(
            color = Color(0xFF131C2E),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = null,
                    tint = Color(0xFF60A5FA),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "index.html",
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = FontFamily.Monospace),
                        color = Color.White,
                    )
                    Text(
                        text = "$lineCount lines • $sizeKb",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8),
                    )
                }
                if (!isStreaming && htmlCode.isNotBlank()) {
                    if (isEditing) {
                        TextButton(
                            onClick = {
                                onSaveEditedCode(draftCode, true)
                                isEditing = false
                            },
                            modifier = Modifier.testTag("studio_code_save_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = null,
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Run", color = Color(0xFF4ADE80))
                        }
                    } else {
                        IconButton(
                            onClick = {
                                draftCode = htmlCode
                                isEditing = true
                            },
                            modifier = Modifier.testTag("studio_code_edit_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit HTML code",
                                tint = Color(0xFFCBD5E1),
                            )
                        }
                    }
                    IconButton(
                        onClick = { onCopyCode(displayed) },
                        modifier = Modifier.testTag("studio_code_copy_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy HTML code",
                            tint = Color(0xFFCBD5E1),
                        )
                    }
                    IconButton(
                        onClick = { onShareCode(displayed) },
                        modifier = Modifier.testTag("studio_code_share_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share HTML code",
                            tint = Color(0xFF60A5FA),
                        )
                    }
                }
            }
        }

        if (displayed.isBlank()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Generated HTML, CSS & JavaScript code will appear here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF94A3B8),
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
            ) {
                if (isEditing) {
                    BasicTextField(
                        value = draftCode,
                        onValueChange = { draftCode = it },
                        textStyle = TextStyle(
                            color = Color(0xFFE2E8F0),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        ),
                        cursorBrush = SolidColor(Color(0xFF60A5FA)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_code_editor_field"),
                    )
                } else {
                    Text(
                        text = displayed,
                        style = TextStyle(
                            color = Color(0xFFE2E8F0),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                        ),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioProjectsSheet(
    projects: List<StudioProjectEntity>,
    activeProjectId: Long,
    onDismiss: () -> Unit,
    onNewProject: () -> Unit,
    onSelectProject: (StudioProjectEntity) -> Unit,
    onDeleteProject: (Long) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Your Studio Projects",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${projects.size} saved locally on device",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(
                    onClick = {
                        onNewProject()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("studio_sheet_new_project"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("New")
                }
            }

            Spacer(Modifier.height(14.dp))

            if (projects.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "No saved projects yet. Build your first website or app with Swift Studio!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp),
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(projects, key = { it.id }) { project ->
                        val isActive = project.id == activeProjectId
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    onSelectProject(project)
                                    onDismiss()
                                }
                                .testTag("studio_project_${project.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isActive) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                            border = BorderStroke(
                                width = if (isActive) 1.5.dp else 1.dp,
                                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = project.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (project.prompt.isNotBlank()) {
                                        Text(
                                            text = project.prompt,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = formatter.format(Date(project.updatedAt)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteProject(project.id) },
                                    modifier = Modifier.testTag("studio_delete_project_${project.id}"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete project",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RenameStudioProjectDialog(
    currentTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var titleDraft by remember { mutableStateOf(currentTitle) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename project") },
        text = {
            OutlinedTextField(
                value = titleDraft,
                onValueChange = { titleDraft = it },
                singleLine = true,
                label = { Text("Project name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_rename_input"),
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(titleDraft)
                    onDismiss()
                },
                enabled = titleDraft.isNotBlank(),
                modifier = Modifier.testTag("studio_rename_confirm"),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
