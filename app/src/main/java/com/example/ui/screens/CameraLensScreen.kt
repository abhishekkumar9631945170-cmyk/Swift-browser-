package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.ai.LensMode
import com.example.ai.WorldLanguages
import com.example.ai.resolveLocaleForLanguage
import com.example.ui.components.PillSearchFilterField
import com.example.ui.lens.decodeScaledBitmapFromUri
import com.example.ui.lens.imageProxyToScaledBitmap
import kotlinx.coroutines.launch

private const val TAG = "CameraLensScreen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraLensScreen(
    mode: LensMode,
    targetLanguage: String,
    capturedBitmap: Bitmap?,
    resultText: String,
    isAnalyzing: Boolean,
    errorMessage: String?,
    onSelectMode: (LensMode) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onAnalyzeBitmap: (Bitmap) -> Unit,
    onResetLens: () -> Unit,
    onSearchOnWeb: (String) -> Unit,
    onAskFollowUp: (String) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        if (capturedBitmap != null) {
            onResetLens()
        } else {
            onBack()
        }
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    var torchEnabled by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }
    var cameraInstance by remember { mutableStateOf<Camera?>(null) }
    var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }
    var isCapturing by remember { mutableStateOf(false) }

    // On-device Text-to-Speech for reading scanned / translated text aloud
    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = resolveLocaleForLanguage(targetLanguage)
            }
        }
        instance
    }

    LaunchedEffect(targetLanguage) {
        try {
            tts.language = resolveLocaleForLanguage(targetLanguage)
        } catch (_: Exception) {
            // Device may lack specific voice pack; safely keep default
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                tts.stop()
                tts.shutdown()
            } catch (_: Exception) {
                // Safely ignore shutdown errors
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasCameraPermission = granted
    }

    // Zero-permission Android Photo Picker
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bitmap = decodeScaledBitmapFromUri(context, uri)
                if (bitmap != null) {
                    onAnalyzeBitmap(bitmap)
                } else {
                    onNotify("Could not open selected image")
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val openGallery: () -> Unit = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
    }

    val triggerCapture: () -> Unit = {
        val capture = imageCaptureRef
        if (capture != null && !isCapturing && !isAnalyzing) {
            isCapturing = true
            capture.takePicture(
                ContextCompat.getMainExecutor(context),
                object : ImageCapture.OnImageCapturedCallback() {
                    override fun onCaptureSuccess(image: ImageProxy) {
                        try {
                            val scaled = imageProxyToScaledBitmap(image)
                            onAnalyzeBitmap(scaled)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to process captured frame", e)
                            onNotify("Could not capture image. Please retry.")
                        } finally {
                            image.close()
                            isCapturing = false
                        }
                    }

                    override fun onError(exception: ImageCaptureException) {
                        Log.e(TAG, "Camera capture failed", exception)
                        onNotify("Camera capture failed. Try gallery picker.")
                        isCapturing = false
                    }
                },
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF060A12)),
    ) {
        // Live Camera Preview OR Frozen Captured Photo OR Permission Card
        when {
            capturedBitmap != null -> {
                Image(
                    bitmap = capturedBitmap.asImageBitmap(),
                    contentDescription = "Captured scan preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x55060A12)),
                )
            }

            hasCameraPermission -> {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val provider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val imageCapture = ImageCapture.Builder()
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .build()
                                imageCaptureRef = imageCapture
                                provider.unbindAll()
                                cameraInstance = provider.bindToLifecycle(
                                    lifecycleOwner,
                                    CameraSelector.DEFAULT_BACK_CAMERA,
                                    preview,
                                    imageCapture,
                                )
                            } catch (e: Exception) {
                                Log.e(TAG, "CameraX bind failed", e)
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                )

                // Optical Scanner Reticle Overlay
                ScannerReticleOverlay(
                    modifier = Modifier.fillMaxSize(),
                    accentColor = MaterialTheme.colorScheme.primary,
                )
            }

            else -> {
                PermissionFallbackCard(
                    onAllowCamera = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    onPickGallery = openGallery,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 24.dp),
                )
            }
        }

        // Top Bar Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = {
                    if (capturedBitmap != null) onResetLens() else onBack()
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0x990B111E))
                    .testTag("lens_back_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White,
                )
            }

            Spacer(Modifier.width(10.dp))

            // Language Selector Pill
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable { showLanguageSheet = true }
                    .testTag("lens_language_button"),
                shape = RoundedCornerShape(50),
                color = Color(0xBB0B111E),
                border = BorderStroke(1.dp, Color(0x4D72A8FF)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        tint = Color(0xFF72A8FF),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "To: $targetLanguage",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            if (hasCameraPermission && capturedBitmap == null) {
                IconButton(
                    onClick = {
                        val next = !torchEnabled
                        torchEnabled = next
                        cameraInstance?.cameraControl?.enableTorch(next)
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x990B111E))
                        .testTag("lens_flash_button"),
                ) {
                    Icon(
                        imageVector = if (torchEnabled) Icons.Rounded.FlashOn else Icons.Rounded.FlashOff,
                        contentDescription = "Toggle flash",
                        tint = if (torchEnabled) Color(0xFFFBBF24) else Color.White,
                    )
                }
            } else {
                Spacer(Modifier.size(48.dp))
            }
        }

        // Bottom Area: Live Result Card OR Camera Shutter Dock
        if (capturedBitmap != null) {
            AnimatedVisibility(
                visible = true,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                LensResultSheetCard(
                    mode = mode,
                    targetLanguage = targetLanguage,
                    resultText = resultText,
                    isAnalyzing = isAnalyzing,
                    errorMessage = errorMessage,
                    isSpeaking = isSpeaking,
                    onSelectMode = onSelectMode,
                    onCopy = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Swift Lens", resultText))
                        onNotify("Text copied")
                    },
                    onToggleListen = {
                        if (isSpeaking) {
                            tts.stop()
                            isSpeaking = false
                        } else if (resultText.isNotBlank()) {
                            tts.language = resolveLocaleForLanguage(targetLanguage)
                            tts.speak(resultText, TextToSpeech.QUEUE_FLUSH, null, "lens_tts")
                            isSpeaking = true
                        }
                    },
                    onSearchWeb = {
                        val snippet = resultText.lineSequence()
                            .firstOrNull { it.isNotBlank() }
                            ?.take(80)
                            .orEmpty()
                        if (snippet.isNotBlank()) onSearchOnWeb(snippet)
                    },
                    onAskFollowUp = {
                        if (resultText.isNotBlank()) {
                            onAskFollowUp("Explain this simply in $targetLanguage:\n${resultText.take(400)}")
                        }
                    },
                    onRetry = { onAnalyzeBitmap(capturedBitmap) },
                    onScanAgain = {
                        tts.stop()
                        isSpeaking = false
                        onResetLens()
                    },
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(Color(0xB8060A12))
                    .navigationBarsPadding()
                    .padding(top = 14.dp, bottom = 18.dp, start = 16.dp, end = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Mode Switcher Pills: Scan | Read Text | Translate
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LensModePill(
                        icon = Icons.Rounded.CenterFocusStrong,
                        label = stringResource(R.string.lens_mode_scan),
                        selected = mode == LensMode.SCAN,
                        onClick = { onSelectMode(LensMode.SCAN) },
                        testTag = "lens_mode_scan",
                    )
                    LensModePill(
                        icon = Icons.Rounded.DocumentScanner,
                        label = stringResource(R.string.lens_mode_read),
                        selected = mode == LensMode.READ_TEXT,
                        onClick = { onSelectMode(LensMode.READ_TEXT) },
                        testTag = "lens_mode_read",
                    )
                    LensModePill(
                        icon = Icons.Rounded.Translate,
                        label = stringResource(R.string.lens_mode_translate),
                        selected = mode == LensMode.TRANSLATE,
                        onClick = { onSelectMode(LensMode.TRANSLATE) },
                        testTag = "lens_mode_translate",
                    )
                }

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Gallery Picker Button (Zero-permission Photo Picker)
                    IconButton(
                        onClick = openGallery,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFFFFF))
                            .testTag("lens_gallery_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = stringResource(R.string.lens_pick_photo),
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }

                    // Primary Capture Shutter
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .border(4.dp, Color.White, CircleShape)
                            .clickable(
                                enabled = hasCameraPermission && !isCapturing,
                                onClick = triggerCapture,
                            )
                            .padding(6.dp)
                            .clip(CircleShape)
                            .background(if (hasCameraPermission) Color.White else Color(0x55FFFFFF))
                            .testTag("lens_shutter_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isCapturing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(28.dp),
                                strokeWidth = 3.dp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = "Capture photo",
                                tint = Color(0xFF0F62FE),
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }

                    // Language Picker Quick Icon
                    IconButton(
                        onClick = { showLanguageSheet = true },
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFFFFF))
                            .testTag("lens_quick_language_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = "Choose world language",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp),
                        )
                    }
                }
            }
        }
    }

    if (showLanguageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            WorldLanguagePickerSheet(
                selectedLanguage = targetLanguage,
                onSelect = { language ->
                    onSelectLanguage(language)
                    showLanguageSheet = false
                },
            )
        }
    }
}

@Composable
private fun ScannerReticleOverlay(
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val boxWidth = size.width * 0.72f
        val boxHeight = size.height * 0.38f
        val left = (size.width - boxWidth) / 2f
        val top = (size.height - boxHeight) / 2.25f
        val cornerLen = 36.dp.toPx()
        val stroke = 4.dp.toPx()

        // Subtle inner rounded frame outline
        drawRoundRect(
            color = Color.White.copy(alpha = 0.22f),
            topLeft = Offset(left, top),
            size = Size(boxWidth, boxHeight),
            cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
            style = Stroke(width = 1.5.dp.toPx()),
        )

        val cornerColor = Color.White
        // Top-left
        drawLine(cornerColor, Offset(left, top + cornerLen), Offset(left, top), stroke, StrokeCap.Round)
        drawLine(cornerColor, Offset(left, top), Offset(left + cornerLen, top), stroke, StrokeCap.Round)
        // Top-right
        drawLine(accentColor, Offset(left + boxWidth - cornerLen, top), Offset(left + boxWidth, top), stroke, StrokeCap.Round)
        drawLine(accentColor, Offset(left + boxWidth, top), Offset(left + boxWidth, top + cornerLen), stroke, StrokeCap.Round)
        // Bottom-left
        drawLine(accentColor, Offset(left, top + boxHeight - cornerLen), Offset(left, top + boxHeight), stroke, StrokeCap.Round)
        drawLine(accentColor, Offset(left, top + boxHeight), Offset(left + cornerLen, top + boxHeight), stroke, StrokeCap.Round)
        // Bottom-right
        drawLine(cornerColor, Offset(left + boxWidth - cornerLen, top + boxHeight), Offset(left + boxWidth, top + boxHeight), stroke, StrokeCap.Round)
        drawLine(cornerColor, Offset(left + boxWidth, top + boxHeight), Offset(left + boxWidth, top + boxHeight - cornerLen), stroke, StrokeCap.Round)
    }
}

@Composable
private fun LensModePill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(50),
        color = if (selected) Color(0xFF0F62FE) else Color(0x2EFFFFFF),
        border = BorderStroke(
            1.dp,
            if (selected) Color(0xFF72A8FF) else Color(0x33FFFFFF),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun PermissionFallbackCard(
    onAllowCamera: () -> Unit,
    onPickGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.lens_permission_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.lens_permission_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = onAllowCamera,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text(stringResource(R.string.lens_allow_camera))
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onPickGallery,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.lens_pick_photo))
            }
        }
    }
}

@Composable
private fun LensResultSheetCard(
    mode: LensMode,
    targetLanguage: String,
    resultText: String,
    isAnalyzing: Boolean,
    errorMessage: String?,
    isSpeaking: Boolean,
    onSelectMode: (LensMode) -> Unit,
    onCopy: () -> Unit,
    onToggleListen: () -> Unit,
    onSearchWeb: () -> Unit,
    onAskFollowUp: () -> Unit,
    onRetry: () -> Unit,
    onScanAgain: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            // Quick Mode Re-run Pills
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LensMode.entries.forEach { entry ->
                    val active = entry == mode
                    Surface(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = !isAnalyzing) { onSelectMode(entry) },
                        shape = RoundedCornerShape(50),
                        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = entry.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (errorMessage != null) Icons.Rounded.ErrorOutline else Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = if (errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (isAnalyzing) {
                        stringResource(R.string.lens_analyzing)
                    } else if (errorMessage != null) {
                        "Scan issue"
                    } else {
                        "${mode.label} • $targetLanguage"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                )
                if (isAnalyzing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp, max = 260.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                when {
                    errorMessage != null -> Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                    resultText.isBlank() && isAnalyzing -> Text(
                        text = "Reading details and translating...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    else -> Text(
                        text = resultText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (errorMessage != null) {
                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Retry")
                    }
                } else {
                    SmallResultAction(Icons.Rounded.ContentCopy, "Copy", onCopy, Modifier.weight(1f))
                    SmallResultAction(
                        icon = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                        label = stringResource(if (isSpeaking) R.string.lens_stop_audio else R.string.lens_listen),
                        onClick = onToggleListen,
                        modifier = Modifier.weight(1f),
                    )
                    SmallResultAction(Icons.Rounded.Public, "Search", onSearchWeb, Modifier.weight(1f))
                    SmallResultAction(Icons.Rounded.AutoAwesome, "Ask", onAskFollowUp, Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onScanAgain,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text(stringResource(R.string.lens_scan_again))
            }
        }
    }
}

@Composable
private fun SmallResultAction(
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
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WorldLanguagePickerSheet(
    selectedLanguage: String,
    onSelect: (String) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    val filtered by remember(query) {
        derivedStateOf {
            val q = query.trim()
            if (q.isEmpty()) {
                WorldLanguages
            } else {
                WorldLanguages.filter {
                    it.name.contains(q, ignoreCase = true) ||
                        it.nativeLabel.contains(q, ignoreCase = true)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 20.dp)
            .padding(bottom = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.lens_language_sheet_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(12.dp))
        PillSearchFilterField(
            query = query,
            onQueryChange = { query = it },
            hint = stringResource(R.string.lens_language_search_hint),
            testTag = "lens_language_search_input",
        )
        Spacer(Modifier.height(10.dp))

        // Allow selecting ANY custom world language typed by the user!
        val trimmed = query.trim()
        if (trimmed.isNotEmpty() && filtered.none { it.name.equals(trimmed, ignoreCase = true) }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onSelect(trimmed) },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Translate to \"$trimmed\"",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(filtered, key = { it.name }) { lang ->
                val isSelected = lang.name.equals(selectedLanguage, ignoreCase = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else Color.Transparent,
                        )
                        .clickable { onSelect(lang.name) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = lang.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = lang.nativeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
