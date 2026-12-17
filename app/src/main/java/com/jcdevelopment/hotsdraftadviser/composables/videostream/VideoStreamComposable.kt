package com.jcdevelopment.hotsdraftadviser.composables.videostream

import android.graphics.Bitmap
import android.util.Log
import android.widget.ImageButton
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import android.content.pm.ApplicationInfo
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.jcdevelopment.hotsdraftadviser.dataStore.GameSettingLanguageEnum
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Locale


@Composable
fun VideoStreamComposable(
    viewModel: VideoStreamViewModel = viewModel(),
    toggleStreaming: () -> Unit = {},
    isCollapsed: Boolean = false,
    onToggleCollapse: () -> Unit = {},
    onRecognizedOwnTeamPicks: (List<List<String>>) -> Unit = {},
    onRecognizedTheirTeamPicks: (List<List<String>>) -> Unit = {},
    onRecognizedMapsText: (List<String>) -> Unit = {},
    onLanguageChanged: (String) -> Unit,
    isLandscape: Boolean = false
) {
    LaunchedEffect(Unit) {
        viewModel.resetState()
    }

    // Hole den Player aus dem ViewModel. collectAsState sorgt für Recomposition bei Änderungen.
    val playerInstance by viewModel.player.collectAsState()
    val isPlayerActuallyPlaying: Boolean by viewModel.isActuallyPlaying.collectAsState()
    val isStreaming by viewModel.isStreaming.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    // ... (State-Variablen wie zuvor: playerInstance, isStreaming, errorMessage) ...
    val featureMatchResults by viewModel.featureMatchResults.collectAsState()
    // Referenz zur PlayerView, um sie an das ViewModel zu übergeben
    var playerViewRef: PlayerView? by remember { mutableStateOf(null) }

    val recognizedTexts by viewModel.recognizedTexts.collectAsState()
    val recognizedTextsLeft by viewModel.recognizedTextsLeft.collectAsState()
    val recognizedTextsRight by viewModel.recognizedTextsRight.collectAsState()
    val recognizedTextsTop by viewModel.recognizedTextsTop.collectAsState()

    val debugBitmap by viewModel.debugMaskedBitmap.collectAsState()

    val contrast by viewModel.streamImageContrastSetting.collectAsState()

    val currentLanguage by viewModel.currentLanguage.collectAsState()
    val detectedLanguage by viewModel.detectedLanguage.collectAsState()

    val isFirstStart by viewModel.isFirstVideoStreamStart.collectAsState()


    VideoStreamComposable(
        onRecognizedOwnTeamPicks = { it -> onRecognizedOwnTeamPicks(it) },
        onRecognizedTheirTeamPicks = { it -> onRecognizedTheirTeamPicks(it) },
        onRecognizedMapsText = { it -> onRecognizedMapsText(it) },
        playerInstance = playerInstance,
        isPlayerActuallyPlaying = isPlayerActuallyPlaying,
        isStreaming = isStreaming,
        errorMessage = errorMessage,
        featureMatchResults = featureMatchResults,
        playerViewRef = playerViewRef,
        recognizedTexts = recognizedTexts,
        recognizedTextsLeft = recognizedTextsLeft,
        recognizedTextsRight = recognizedTextsRight,
        recognizedTextsTop = recognizedTextsTop,
        debugBitmap = debugBitmap,
        stopFrameProcessing = { viewModel.stopFrameProcessing() },
        startFrameProcessing = { playerView -> viewModel.startFrameProcessing(playerView) },
        stopStreaming = { viewModel.stopStreaming() },
        startStreaming = { viewModel.startStreaming() },
        toggleStreaming = {
            toggleStreaming()
            viewModel.stopStreaming()
        },
        isCollapsed = isCollapsed,
        onToggleCollapse = onToggleCollapse,
        onBrightnessChanged = { viewModel.onBrightnessChanged(it) },
        onContrastChanged = { viewModel.onContrastChanged(it) },
        currentLanguage = currentLanguage,
        onThresholdChanged = { viewModel.onThresholdChanged(it) },
        onLanguageChanged = { it -> onLanguageChanged(it) },
        contrast = contrast,
        isFirstStart = isFirstStart,
        onCompleteFirstStart = { viewModel.completeFirstVideoStreamStart() },
        detectedLanguage = detectedLanguage,
        isLandscape = isLandscape
    )
}

@Composable
fun VideoStreamComposable(
    onRecognizedOwnTeamPicks: (List<List<String>>) -> Unit = {},
    onRecognizedTheirTeamPicks: (List<List<String>>) -> Unit = {},
    onRecognizedMapsText: (List<String>) -> Unit = {},
    playerInstance: ExoPlayer?,
    isPlayerActuallyPlaying: Boolean,
    isStreaming: Boolean,
    errorMessage: String?,
    featureMatchResults: Map<String, Int>,
    playerViewRef: PlayerView?,
    recognizedTexts: List<String>,
    recognizedTextsLeft: List<List<String>>,
    recognizedTextsRight: List<List<String>>,
    recognizedTextsTop: List<String>,
    debugBitmap: Bitmap?,
    stopFrameProcessing: () -> Unit,
    startFrameProcessing: (PlayerView) -> Unit,
    stopStreaming: () -> Unit,
    startStreaming: () -> Unit,
    toggleStreaming: () -> Unit = {},
    isCollapsed: Boolean = false,
    onToggleCollapse: () -> Unit = {},
    onBrightnessChanged: (Float) -> Unit = {},
    onContrastChanged: (Float) -> Unit = {},
    onThresholdChanged: (Float) -> Unit = {},
    currentLanguage: GameSettingLanguageEnum,
    onLanguageChanged: (String) -> Unit,
    contrast: Float,
    isFirstStart: Boolean = false,
    onCompleteFirstStart: () -> Unit = {},
    detectedLanguage: GameSettingLanguageEnum,
    isLandscape: Boolean = false
) {
    var playerViewRefTmp by remember { mutableStateOf(playerViewRef) }
    var isSettingsExpanded by remember { mutableStateOf(false) }
    var isDebugOverlayVisible by remember { mutableStateOf(true) }
    val context = LocalContext.current
    val isDebug = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    LaunchedEffect(isFirstStart) {
        if (isFirstStart) {
            isSettingsExpanded = true
            onCompleteFirstStart()
        }
    }

    LaunchedEffect(recognizedTextsLeft, recognizedTextsRight, recognizedTextsTop) {
        onRecognizedOwnTeamPicks(recognizedTextsLeft)
        onRecognizedTheirTeamPicks(recognizedTextsRight)
        onRecognizedMapsText(recognizedTextsTop)
    }

    AdjustVideoStreamSettingsComposable(
        debugBitmap = debugBitmap,
        isExpanded = isSettingsExpanded,
        toggleExpanded = { isSettingsExpanded = !isSettingsExpanded },
        contrast = contrast,
        onContrastChanged = onContrastChanged,
        onLanguageChanged = onLanguageChanged,
        currentLanguage = currentLanguage
    )

    // Lebenszyklus-Management für den PlayerView und den ExoPlayer
    // (besonders wichtig, wenn der Player nicht im ViewModel wäre, aber gute Praxis)
    val lifecycleOwner = LocalLifecycleOwner.current
    // Lifecycle Management für Player Pause/Resume und Zerstörung
    DisposableEffect(
        lifecycleOwner,
        playerInstance
    ) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> {
                    playerInstance?.pause()
                    stopFrameProcessing()
                }

                Lifecycle.Event.ON_RESUME -> {
                    // Player ggf. wieder starten, wenn er playWhenReady hat
                    if (playerInstance?.playWhenReady == true &&
                        !playerInstance.isPlaying &&
                        playerInstance.playbackState != Player.STATE_ENDED &&
                        playerInstance.playbackState != Player.STATE_IDLE // Nicht starten, wenn er gestoppt wurde
                    ) {
                        playerInstance.play()
                    }
                    // Das eigentliche Starten der Frame-Verarbeitung wird nun vom LaunchedEffect unten gehandhabt
                }

                Lifecycle.Event.ON_DESTROY -> {
                    stopFrameProcessing()
                    // Player wird im VM onCleared freigegeben
                }

                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        startStreaming()
    }

    DisposableEffect(Unit) {
        onDispose {
            stopStreaming()
        }
    }

    //TODO CAMERA & TensorFloor
    LaunchedEffect(isPlayerActuallyPlaying, playerViewRef) {
        val viewAvailable = playerViewRefTmp != null
        if (isPlayerActuallyPlaying && viewAvailable) {
            Log.d(
                "VideoStreamingScreen",
                "LaunchedEffect: Player IS ACTUALLY playing AND view is available. Starting frame processing."
            )
            playerViewRefTmp?.let { startFrameProcessing(it) }
        } else {
            Log.d(
                "VideoStreamingScreen",
                "LaunchedEffect: Conditions not met (isActuallyPlaying=$isPlayerActuallyPlaying, viewAvailable=$viewAvailable). Stopping frame processing."
            )
            stopFrameProcessing()
        }
    }

    val boxModifier = if (isCollapsed) {
        Modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                // 1. Messe das Composable mit den gegebenen Constraints.
                val placeable = measurable.measure(constraints)

                // 2. Platziere das Composable im Layout, aber gib ihm eine Höhe von 0.
                // Es wird platziert (und ist daher aktiv), nimmt aber keinen vertikalen Platz ein.
                layout(placeable.width, 0) {
                    placeable.placeRelative(0, 0)
                }
            }
            .drawWithContent {}
    } else {
        // Der normale, sichtbare Zustand
        Modifier
            .fillMaxWidth()
            .aspectRatio(16 / 9f)
    }

    Column {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

    if (isLandscape) {
        // Compact Landscape layout for embedding inside the Left Column pink box
        Box(
            modifier = boxModifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0B0E14))
                .border(1.5.dp, Color(0xFFFF007F).copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                .then(
                    if (isDebug) {
                        Modifier.clickable { isDebugOverlayVisible = !isDebugOverlayVisible }
                    } else {
                        Modifier
                    }
                )
        ) {
            if (playerInstance != null) {
                Column {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                player = playerInstance
                                useController = false
                            }.also { view ->
                                Log.d(
                                    "VideoStreamingScreen",
                                    "AndroidView Factory: PlayerView created and ref set."
                                )
                                playerViewRefTmp = view
                            }
                        },
                        update = { view ->
                            view.player = playerInstance
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (!playerInstance.isPlaying) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.8f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Warte auf Stream...",
                                color = Color.White,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "Player wird initialisiert...",
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            if (isDebug && isDebugOverlayVisible) {
                DebugOcrOverlay(
                    recognizedTextsLeft = recognizedTextsLeft,
                    recognizedTextsRight = recognizedTextsRight,
                    detectedLanguage = detectedLanguage,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }

            if (!isCollapsed) {
                // Top-Left Badge: LIVE STREAM (Pink glowing dot)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "LivePulse")
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.3f,
                        targetValue = 1.0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 800, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "pulseAlpha"
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .graphicsLayer { alpha = pulseAlpha }
                            .background(Color(0xFFFF007F), shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LIVE STREAM",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Bottom-Right: Settings and Collapse overlay controls
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Settings",
                        modifier = Modifier
                            .size(18.dp)
                            .clickable {
                                isSettingsExpanded = !isSettingsExpanded
                            },
                        tint = Color(0xFF00C8EC)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropUp,
                        contentDescription = "Collapse stream",
                        tint = Color.White,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(onClick = onToggleCollapse)
                    )
                }
            }
        }
    } else {
        // Standard Portrait layout
        Column {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                if (!isCollapsed) {
                    Spacer(modifier = Modifier.height(48.dp))
                    Row(horizontalArrangement = Arrangement.Center) {
                        Text("Currently in ${currentLanguage.displayName} Streaming Mode")
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
                // PlayerView einbetten
                Box(
                    modifier = boxModifier
                        .then(
                            if (isDebug) {
                                Modifier.clickable { isDebugOverlayVisible = !isDebugOverlayVisible }
                            } else {
                                Modifier
                            }
                        )
                ) {
                    if (playerInstance != null) {
                        Column {
                            AndroidView(
                                factory = { ctx ->
                                    PlayerView(ctx).apply {
                                        player = playerInstance
                                        useController = false
                                    }.also { view ->
                                        Log.d(
                                            "VideoStreamingScreen",
                                            "AndroidView Factory: PlayerView created and ref set."
                                        )
                                        playerViewRefTmp = view // WICHTIG: Referenz hier setzen
                                        // Kein direkter Start mehr hier, LaunchedEffect übernimmt das
                                    }
                                },
                                update = { view ->
                                    Log.d(
                                        "VideoStreamingScreen",
                                        "AndroidView Update: view.player = playerInstance."
                                    )
                                    view.player = playerInstance
                                    // Kein direkter Start mehr hier, LaunchedEffect übernimmt das
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (!playerInstance.isPlaying) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.8f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Warte auf Stream...",
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    } else {
                        Text("Player wird initialisiert...")
                    }

                    if (isDebug && isDebugOverlayVisible) {
                        DebugOcrOverlay(
                            recognizedTextsLeft = recognizedTextsLeft,
                            recognizedTextsRight = recognizedTextsRight,
                            detectedLanguage = detectedLanguage,
                            modifier = Modifier.align(Alignment.TopEnd)
                        )
                    }
                }

                if (!isCollapsed) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Spacer(modifier = Modifier.weight(0.1f))
                        Icon(
                            imageVector = Icons.Default.ArrowDropUp,
                            contentDescription = "Collapse stream",
                            tint = Color.White,
                            modifier = Modifier
                                .clickable(onClick = onToggleCollapse)
                                .weight(0.4f),
                        )
                        Spacer(modifier = Modifier.weight(0.05f))
                        Button(
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF00C8EC),
                                contentColor = Color(0xFF002535)
                            ),
                            onClick = {
                                toggleStreaming()
                            }) {
                            Text(
                                text = "Manual Mode",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(modifier = Modifier.weight(0.1f))
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Settings",
                            modifier = Modifier
                                .weight(0.4f)
                                .clickable {
                                    isSettingsExpanded = !isSettingsExpanded
                                },
                            tint = Color(0xFF00C8EC)
                        )
                        Spacer(modifier = Modifier.weight(0.1f))
                    }
                }

                //TODO Debug Error if necessary
                /*
                errorMessage?.let {
                    Text(
                        text = it,
                        color = Color.Red,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }*/
            }
        }
    }

            //TODO Debug Error if necessary
            /*
            errorMessage?.let {
                Text(
                    text = it,
                    color = Color.Red,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }*/
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VideoStreamViewModelPreview() {
    VideoStreamComposable(
        onRecognizedOwnTeamPicks = {},
        onRecognizedTheirTeamPicks = {},
        onRecognizedMapsText = {},
        onLanguageChanged = {},
        playerInstance = null,
        isPlayerActuallyPlaying = true,
        isStreaming = true,
        errorMessage = "Alles kaputt",
        featureMatchResults = emptyMap(),
        playerViewRef = null,
        recognizedTexts = listOf<String>("Abathur"),
        recognizedTextsLeft = listOf(listOf("Abathur")),
        recognizedTextsRight = listOf(listOf("Abathur")),
        recognizedTextsTop = listOf<String>("Hanamura"),
        stopFrameProcessing = {},
        startFrameProcessing = {},
        stopStreaming = {},
        startStreaming = {},
        debugBitmap = null,
        contrast = 1f,
        currentLanguage = GameSettingLanguageEnum.ENGLISH,
        detectedLanguage = GameSettingLanguageEnum.ENGLISH
    )
}

@Composable
private fun DebugOcrOverlay(
    recognizedTextsLeft: List<List<String>>,
    recognizedTextsRight: List<List<String>>,
    detectedLanguage: GameSettingLanguageEnum,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isDebug = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    if (!isDebug) return

    var intervalSeconds by remember { mutableFloatStateOf(2f) }
    var displayedOwnTexts by remember { mutableStateOf<List<List<String>>>(emptyList()) }
    var displayedTheirTexts by remember { mutableStateOf<List<List<String>>>(emptyList()) }

    LaunchedEffect(intervalSeconds, recognizedTextsLeft, recognizedTextsRight) {
        while (isActive) {
            displayedOwnTexts = recognizedTextsLeft
            displayedTheirTexts = recognizedTextsRight
            delay((intervalSeconds.coerceIn(1f, 5f) * 1000f).toLong())
        }
    }

    Box(
        modifier = modifier
            .padding(6.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.85f))
            .border(1.dp, Color(0xFF00C8EC).copy(alpha = 0.6f), RoundedCornerShape(8.dp))
            .padding(6.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(0.6f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DEBUG (${String.format(Locale.US, "%.1fs", intervalSeconds)})",
                        color = Color(0xFF00C8EC),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Detected Lang: ${detectedLanguage.displayName} (${detectedLanguage.isoCode})",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "1s",
                        fontSize = 8.sp,
                        color = Color.Gray
                    )
                    Slider(
                        value = intervalSeconds,
                        onValueChange = { intervalSeconds = it },
                        valueRange = 1f..5f,
                        steps = 3,
                        modifier = Modifier.width(50.dp).height(14.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFF00C8EC),
                            activeTrackColor = Color(0xFF00C8EC),
                            inactiveTrackColor = Color.DarkGray
                        )
                    )
                    Text(
                        text = "5s",
                        fontSize = 8.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column {
                    Text(
                        text = "OWN",
                        color = Color(0xFF4CAF50),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    (0..4).forEach { index ->
                        val text = displayedOwnTexts.getOrNull(index)?.joinToString(" ")?.ifBlank { "-" } ?: "-"
                        Text(
                            text = "${index + 1}: $text",
                            color = Color.White,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Column {
                    Text(
                        text = "ENEMY",
                        color = Color(0xFFE57373),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                    (0..4).forEach { index ->
                        val text = displayedTheirTexts.getOrNull(index)?.joinToString(" ")?.ifBlank { "-" } ?: "-"
                        Text(
                            text = "${index + 1}: $text",
                            color = Color.White,
                            fontSize = 9.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}