package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.speech.tts.TextToSpeech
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SslCertInfo
import com.example.data.resolveWorldLocale

private enum class ReaderTheme(val label: String, val bg: Color, val fg: Color, val muted: Color) {
    LIGHT("Paper", Color(0xFFFAF9F6), Color(0xFF1F2937), Color(0xFF6B7280)),
    SEPIA("Sepia", Color(0xFFF4ECD8), Color(0xFF3E2F1C), Color(0xFF7A6548)),
    DARK("Night", Color(0xFF111827), Color(0xFFE5E7EB), Color(0xFF9CA3AF)),
}

@Composable
fun ReaderModeSheetContent(
    title: String,
    url: String,
    articleText: String,
    appLanguage: String,
    onSaveToReadingList: () -> Unit,
    onNotify: (String) -> Unit,
) {
    val context = LocalContext.current
    var fontSizeSp by remember { mutableIntStateOf(16) }
    var paperTheme by remember { mutableStateOf(ReaderTheme.LIGHT) }
    var isSpeaking by remember { mutableStateOf(false) }

    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = resolveWorldLocale(appLanguage)
            }
        }
        instance
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                tts.stop()
                tts.shutdown()
            } catch (_: Exception) {
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
            .padding(bottom = 20.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Reader Mode",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { fontSizeSp = (fontSizeSp - 2).coerceAtLeast(12) },
                    modifier = Modifier.testTag("reader_font_minus"),
                ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Smaller text")
                }
                Text(
                    text = "${fontSizeSp}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
                IconButton(
                    onClick = { fontSizeSp = (fontSizeSp + 2).coerceAtMost(26) },
                    modifier = Modifier.testTag("reader_font_plus"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Larger text")
                }
            }
        }

        // Paper Theme Picker
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReaderTheme.entries.forEach { mode ->
                val selected = paperTheme == mode
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = mode.bg,
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { paperTheme = mode }
                        .testTag("reader_theme_${mode.name.lowercase()}"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = mode.fg,
                        )
                    }
                }
            }
        }

        // Clean Reading Surface
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = paperTheme.bg,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 220.dp, max = 420.dp),
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
            ) {
                Text(
                    text = title.ifBlank { "Article" },
                    fontSize = (fontSizeSp + 5).sp,
                    lineHeight = (fontSizeSp + 12).sp,
                    fontWeight = FontWeight.Bold,
                    color = paperTheme.fg,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = url,
                    style = MaterialTheme.typography.labelSmall,
                    color = paperTheme.muted,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = articleText.ifBlank { "No readable article text was detected on this page." },
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp + 9).sp,
                    color = paperTheme.fg,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        // Action Row: Read Aloud, Copy, Save
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    if (isSpeaking) {
                        tts.stop()
                        isSpeaking = false
                    } else if (articleText.isNotBlank()) {
                        try {
                            tts.language = resolveWorldLocale(appLanguage)
                            tts.speak(
                                articleText.take(3800),
                                TextToSpeech.QUEUE_FLUSH,
                                null,
                                "swift_reader_tts",
                            )
                            isSpeaking = true
                        } catch (_: Exception) {
                            onNotify("Read Aloud unavailable on this device")
                        }
                    }
                },
                enabled = articleText.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1.2f)
                    .height(48.dp)
                    .testTag("reader_tts_button"),
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(if (isSpeaking) "Stop" else "Read Aloud")
            }

            FilledTonalButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText(title, articleText))
                    onNotify("Article text copied")
                },
                enabled = articleText.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(0.9f)
                    .height(48.dp)
                    .testTag("reader_copy_button"),
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
                Text("Copy")
            }

            FilledTonalButton(
                onClick = onSaveToReadingList,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(0.9f)
                    .height(48.dp)
                    .testTag("reader_save_button"),
            ) {
                Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
                Text("Save")
            }
        }
    }
}

@Composable
fun SslCertificateDialog(
    info: SslCertInfo,
    adBlockEnabled: Boolean,
    blockedAdsTotal: Int,
    onToggleAdBlock: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (info.isSecure) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                contentDescription = null,
                tint = if (info.isSecure) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error,
            )
        },
        title = {
            Text(
                text = if (info.isSecure) "Connection is Secure" else "Connection Not Encrypted",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = info.host,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        CertDetailLine("Protocol", if (info.isSecure) "HTTPS (TLS Encrypted)" else "HTTP (Unencrypted)")
                        if (info.issuedTo.isNotBlank()) CertDetailLine("Issued to", info.issuedTo)
                        if (info.issuedBy.isNotBlank()) CertDetailLine("Issued by", info.issuedBy)
                        if (info.validUntil.isNotBlank()) CertDetailLine("Valid until", info.validUntil)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Swift Shield",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$blockedAdsTotal ads & trackers blocked",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = adBlockEnabled,
                            onCheckedChange = onToggleAdBlock,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("ssl_dialog_done_button"),
            ) {
                Text("Done")
            }
        },
    )
}

@Composable
private fun CertDetailLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
