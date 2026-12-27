package com.jcdevelopment.hotsdraftadviser.composables.stitches

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.jcdevelopment.hotsdraftadviser.composables.menus.DisclaimerComposable
import com.jcdevelopment.hotsdraftadviser.composables.menus.tutorial.TutorialCarouselComposable
import com.jcdevelopment.hotsdraftadviser.composables.videostream.VideoStreamComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.content.res.Configuration
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jcdevelopment.hotsdraftadviser.MainActivityViewModel
import com.jcdevelopment.hotsdraftadviser.R
import com.jcdevelopment.hotsdraftadviser.RoleEnum
import com.jcdevelopment.hotsdraftadviser.SortState
import com.jcdevelopment.hotsdraftadviser.TeamSide
import com.jcdevelopment.hotsdraftadviser.Utilitys
import com.jcdevelopment.hotsdraftadviser.composables.advertisement.MainWindowAdInterstitial
import com.jcdevelopment.hotsdraftadviser.composables.segmentedButton.StitchesSegmentedButtonToOrderChamplistComposable
import com.jcdevelopment.hotsdraftadviser.dataclasses.ChampData
import com.jcdevelopment.hotsdraftadviser.dataclasses.exampleChampDataAbathur
import com.jcdevelopment.hotsdraftadviser.dataclasses.exampleChampDataAuriel
import com.jcdevelopment.hotsdraftadviser.dataclasses.exampleChampDataSgtHammer
import com.jcdevelopment.hotsdraftadviser.featuretoggle.FeatureToggle
import com.jcdevelopment.hotsdraftadviser.featuretoggle.FeatureToggles
import com.jcdevelopment.hotsdraftadviser.ui.theme.PrimaryCyan

fun getShortChampName(fullName: String): String {
    return when (fullName.lowercase()) {
        "the lost vikings", "lostvikings" -> "Vikings"
        "lieutenant morales", "lt. morales", "ltmorales" -> "Morales"
        "kelthuzad", "kel'thuzad" -> "Kel'Thuzad"
        "sgthammer", "sergeant hammer" -> "Hammer"
        "alexstrasza" -> "Alex"
        else -> if (fullName.length > 9) fullName.take(8) + "…" else fullName
    }
}


fun getShortRoleName(role: String): String {
    return when (role.trim().lowercase()) {
        "ranged assassin" -> "Ranged"
        "melee assassin" -> "Melee"
        else -> role
    }
}

@Composable
fun StitchesWinRateArrowIndicator(
    winRateStr: String,
    modifier: Modifier = Modifier
) {
    val numStr = winRateStr.replace("%", "").trim()
    val wr = numStr.toFloatOrNull() ?: 50.0f

    val minWr = 40.0f
    val maxWr = 60.0f
    val clampedWr = wr.coerceIn(minWr, maxWr)
    val fraction = (clampedWr - minWr) / (maxWr - minWr)
    val rotation = (1f - fraction) * 180f

    val color = when {
        wr >= 57.1f -> Color(0xFF81C784)
        wr >= 53.5f -> Color(0xFF00E5FF)
        wr >= 49.9f -> Color(0xFFFFD700)
        wr >= 46.3f -> Color(0xFFFF8A65)
        else -> Color(0xFFE57373)
    }

    Icon(
        imageVector = Icons.Default.ArrowUpward,
        contentDescription = "Win Rate Trend",
        tint = color,
        modifier = modifier
            .size(18.dp)
            .graphicsLayer(rotationZ = rotation)
    )
}

fun mapRoleNameToDrawable(roleName: String): Int? {
    return when (roleName.lowercase().trim()) {
        "tank" -> R.drawable.tank
        "ranged assassin", "ranged" -> R.drawable.icon_ranged
        "melee assassin", "melee" -> R.drawable.icon_melee
        "healer", "heal" -> R.drawable.icon_heiler
        "offlaner", "bruiser" -> R.drawable.icon_bruiser
        "support" -> R.drawable.support
        else -> null
    }
}

@Composable
fun StitchesIcvRolesRow(champ: ChampData) {
    val icvRoles = champ.ChampRoleICV

    if (icvRoles.isNotEmpty()) {
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            icvRoles.forEach { icv ->
                val tierColor = when (icv.Tier.uppercase()) {
                    "S" -> Color(0xFFFFD700)
                    "A" -> Color(0xFFA333FF)
                    "B" -> PrimaryCyan
                    "C" -> Color(0xFF4CAF50)
                    "D" -> Color(0xFFE57373)
                    else -> PrimaryCyan
                }
                val textColor = Color.White
                val roleName = getShortRoleName(icv.Role)
                val iconRes = mapRoleNameToDrawable(icv.Role)

                Surface(
                    color = tierColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, tierColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (iconRes != null) {
                            Icon(
                                painter = painterResource(id = iconRes),
                                contentDescription = roleName,
                                tint = tierColor,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = "$roleName (${icv.Tier.uppercase()}-Tier)",
                            color = textColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

val HexagonShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    lineTo(w * 0.933f, h * 0.25f)
    lineTo(w * 0.933f, h * 0.75f)
    lineTo(w * 0.5f, h)
    lineTo(w * 0.067f, h * 0.75f)
    lineTo(w * 0.067f, h * 0.25f)
    close()
}

@Composable
fun NexusLoadingScreen(
    viewModel: MainActivityViewModel? = null
) {
    val loadingProgress by (viewModel?.loadingProgress?.collectAsState() ?: remember { mutableFloatStateOf(0.66f) })
    val defaultStatusText = stringResource(id = R.string.nexus_init_heroes_maps)
    val loadingStatusText by (viewModel?.loadingStatusText?.collectAsState() ?: remember { mutableStateOf(defaultStatusText) })

    val animatedProgress by animateFloatAsState(
        targetValue = loadingProgress,
        animationSpec = tween(durationMillis = 400),
        label = "LoadingProgressAnimation"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "NexusLoading")

    val spinSlow by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SpinSlow"
    )

    val spinReverse by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "SpinReverse"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0E14))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        // Background atmospheric glows with radial gradient blur reaching further into the screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    onDrawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF69DAFF).copy(alpha = 0.14f), Color.Transparent),
                                center = Offset(0f, 0f),
                                radius = 700f
                            ),
                            radius = 700f,
                            center = Offset(0f, 0f)
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0xFF8B00E7).copy(alpha = 0.24f), Color.Transparent),
                                center = Offset(size.width, size.height),
                                radius = 850f
                            ),
                            radius = 850f,
                            center = Offset(size.width, size.height)
                        )
                    }
                }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF69DAFF))
                )
                Text(
                    text = stringResource(id = R.string.nexus_assistant),
                    color = Color(0xFFA9ABB3),
                    style = MaterialTheme.typography.labelSmall,
                    letterSpacing = 4.sp
                )
            }

            // Center Animation & Text Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.weight(1f)
            ) {
                // Central Graphic Container
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .scale(pulseScale),
                    contentAlignment = Alignment.Center
                ) {
                    // Outer Dashed Rotating Ring
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationZ = spinSlow }
                    ) {
                        drawCircle(
                            color = Color(0xFF69DAFF).copy(alpha = 0.25f),
                            radius = size.minDimension / 2 - 4f,
                            style = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                            )
                        )
                    }

                    // Inner Reverse Rotating Ring with gradient border
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                            .graphicsLayer { rotationZ = spinReverse }
                            .border(
                                width = 2.dp,
                                brush = Brush.sweepGradient(
                                    listOf(
                                        Color(0xFF69DAFF),
                                        Color.Transparent,
                                        Color(0xFFC280FF),
                                        Color.Transparent
                                    )
                                ),
                                shape = CircleShape
                            )
                    )

                    // Center Glass Circle
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10131A).copy(alpha = 0.85f)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Hexagon Container
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(HexagonShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            Color(0xFF69DAFF).copy(alpha = 0.25f),
                                            Color(0xFF1C2028),
                                            Color(0xFF8B00E7).copy(alpha = 0.35f)
                                        )
                                    )
                                )
                                .padding(1.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(HexagonShape)
                                    .background(Color(0xFF161A21)),
                                contentAlignment = Alignment.Center
                            ) {
                                // Hexagon icon drawn via Canvas
                                Canvas(modifier = Modifier.size(36.dp)) {
                                    val path = Path().apply {
                                        val w = size.width
                                        val h = size.height
                                        moveTo(w * 0.5f, 0f)
                                        lineTo(w * 0.933f, h * 0.25f)
                                        lineTo(w * 0.933f, h * 0.75f)
                                        lineTo(w * 0.5f, h)
                                        lineTo(w * 0.067f, h * 0.75f)
                                        lineTo(w * 0.067f, h * 0.25f)
                                        close()
                                    }
                                    drawPath(
                                        path = path,
                                        color = Color(0xFF69DAFF),
                                        style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                            }
                        }
                    }

                    // Top indicator dot (cyan)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF69DAFF))
                    )

                    // Bottom indicator dot (purple)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFC280FF))
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Title & Subtitle
                Text(
                    text = stringResource(id = R.string.nexus_json_loading),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFECEDF6),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = loadingStatusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFA9ABB3),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Progress Bar Section
                Column(
                    modifier = Modifier.width(240.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22262F))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedProgress.coerceIn(0.05f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFFC280FF),
                                            Color(0xFF69DAFF),
                                            Color(0xFF00C0EA)
                                        )
                                    )
                                )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.nexus_system_sync),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF73757D),
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "${(animatedProgress * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF69DAFF),
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                    }
                }
            }

            // Footer
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = Color(0xFF69DAFF).copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = stringResource(id = R.string.nexus_tactical_draft_engine),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFA9ABB3).copy(alpha = 0.6f),
                    letterSpacing = 3.sp
                )
            }
        }
    }
}

@Composable
fun StitchesDraftingAssistantScreen(
    viewModel: MainActivityViewModel? = null,
    onBackClick: () -> Unit = {},
    onResetClick: () -> Unit = {}
) {
    val choosenMap by (viewModel?.choosenMap?.collectAsState() ?: remember { mutableStateOf("") })
    val isStreamingEnabled by (viewModel?.isStreamingEnabled?.collectAsState() ?: remember { mutableStateOf(false) })
    val userSlotIndex by (viewModel?.userSlotIndex?.collectAsState() ?: remember { mutableStateOf(null) })
    val isListMode by (viewModel?.isListMode?.collectAsState() ?: remember { mutableStateOf(false) })
    val isStarRatingMode by (viewModel?.isStarRatingMode?.collectAsState() ?: remember { mutableStateOf(false) })
    val isDisclaymerShown by (viewModel?.isDisclaymerShown?.collectAsState() ?: remember { mutableStateOf(false) })
    val isTutorialShown by (viewModel?.isTutorialShown?.collectAsState() ?: remember { mutableStateOf(false) })
    val isLoading by (viewModel?.isLoading?.collectAsState() ?: remember { mutableStateOf(false) })
    val isKeepScreenOn by (viewModel?.isKeepScreenOn?.collectAsState() ?: remember { mutableStateOf(true) })

    var isStreamCollapsed by remember { mutableStateOf(false) }
    var videoStreamResetKey by remember { mutableIntStateOf(0) }

    val handleFullReset = {
        onResetClick()
        videoStreamResetKey++
        Unit
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0B0E14))) {
        if (isLoading) {
            NexusLoadingScreen(viewModel = viewModel)
        } else {
            if (isLandscape) {
                // Persistent Landscape Layout: VideoStreamComposable is created once in Left Column and stays active
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 4.dp,
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        )
                ) {
                    MainWindowAdInterstitial { showAd ->
                        StitchesTopHeaderBar(
                            onBackClick = onBackClick,
                            onRefreshClick = {
                                handleFullReset()
                                val freeResetCount = 5
                                val adPeriod = 300
                                val resetCounter = viewModel?.resetCounter?.value ?: 0
                                if (resetCounter > freeResetCount && resetCounter % adPeriod == 0) {
                                    showAd()
                                }
                            },
                            isStreamingEnabled = isStreamingEnabled,
                            isStreamCollapsed = isStreamCollapsed,
                            onToggleCollapse = { isStreamCollapsed = !isStreamCollapsed },
                            onToggleStreaming = { viewModel?.toggleStreaming() },
                            isListMode = isListMode,
                            onToggleListMode = { viewModel?.toggleListMode() },
                            isStarRatingMode = isStarRatingMode,
                            onToggleStarRating = { viewModel?.toggleStarRateMode() },
                            onTutorial = { viewModel?.toggleTutorial() },
                            onDisclaimer = { viewModel?.toggleDisclaymer() },
                            isKeepScreenOn = isKeepScreenOn,
                            onToggleKeepScreenOn = { viewModel?.toggleKeepScreenOn() }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (choosenMap.isEmpty() && !isStreamingEnabled) {
                        // When map is empty AND streaming mode is disabled: map selection takes FULL WIDTH
                        StitchesMapSelectionGridContent(viewModel = viewModel, isFullWidth = true)
                    } else {
                        // Two-column layout when streaming is enabled OR when map is chosen
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Left Column (Map Card, Video Stream, Teams/Bans/Stats)
                            Column(
                                modifier = Modifier
                                    .weight(0.42f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (choosenMap.isNotEmpty()) {
                                    StitchesMapCard(
                                        mapName = choosenMap,
                                        onMapClick = {
                                            viewModel?.clearChoosenMap()
                                        }
                                    )
                                }

                                if (isStreamingEnabled) {
                                    key(videoStreamResetKey) {
                                        VideoStreamComposable(
                                            isCollapsed = isStreamCollapsed,
                                            onToggleCollapse = { isStreamCollapsed = !isStreamCollapsed },
                                            onRecognizedOwnTeamPicks = { champList ->
                                                viewModel?.pickByTextRecognition(champList, TeamSide.OWN)
                                            },
                                            onRecognizedTheirTeamPicks = { champList ->
                                                viewModel?.pickByTextRecognition(champList, TeamSide.THEIR)
                                            },
                                            onRecognizedMapsText = { mapList ->
                                                if (mapList.isNotEmpty()) {
                                                    viewModel?.setChosenMapByTextRecognition(mapList.first())
                                                }
                                            },
                                            toggleStreaming = { viewModel?.toggleStreaming() },
                                            onLanguageChanged = { viewModel?.setLanguage(it) },
                                            isLandscape = true
                                        )
                                    }
                                }

                                if (choosenMap.isNotEmpty()) {
                                    StitchesDraftingAssistantLeftTeamStatsContent(viewModel = viewModel)
                                }
                            }

                            // Right Column (Map Grid when empty, Champ recommendations when map chosen)
                            Box(
                                modifier = Modifier
                                    .weight(0.58f)
                                    .fillMaxHeight()
                            ) {
                                AnimatedContent(
                                    targetState = choosenMap.isEmpty(),
                                    transitionSpec = {
                                        fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.95f, animationSpec = tween(400)) togetherWith
                                                fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 1.05f, animationSpec = tween(300))
                                    },
                                    label = "RightContentTransition"
                                ) { isMapEmpty ->
                                    if (isMapEmpty) {
                                        StitchesMapSelectionGridContent(viewModel = viewModel, isFullWidth = false)
                                    } else {
                                        StitchesDraftingAssistantMainRightContent(viewModel = viewModel)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Portrait Layout
                Column(modifier = Modifier.fillMaxSize()) {
                    if (isStreamingEnabled) {
                        key(videoStreamResetKey) {
                            VideoStreamComposable(
                                isCollapsed = isStreamCollapsed,
                                onToggleCollapse = { isStreamCollapsed = !isStreamCollapsed },
                                onRecognizedOwnTeamPicks = { champList ->
                                    viewModel?.pickByTextRecognition(champList, TeamSide.OWN)
                                },
                                onRecognizedTheirTeamPicks = { champList ->
                                    viewModel?.pickByTextRecognition(champList, TeamSide.THEIR)
                                },
                                onRecognizedMapsText = { mapList ->
                                    if (mapList.isNotEmpty()) {
                                        viewModel?.setChosenMapByTextRecognition(mapList.first())
                                    }
                                },
                                toggleStreaming = { viewModel?.toggleStreaming() },
                                onLanguageChanged = { viewModel?.setLanguage(it) },
                                isLandscape = false
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = choosenMap.isEmpty(),
                        transitionSpec = {
                            fadeIn(animationSpec = tween(400)) + scaleIn(initialScale = 0.95f, animationSpec = tween(400)) togetherWith
                                    fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 1.05f, animationSpec = tween(300))
                        },
                        label = "MapTransition"
                    ) { isMapEmpty ->
                        if (isMapEmpty) {
                            StitchesMapSelectionScreen(
                                viewModel = viewModel,
                                isStreamingEnabled = isStreamingEnabled,
                                isStreamCollapsed = isStreamCollapsed,
                                onToggleCollapse = { isStreamCollapsed = !isStreamCollapsed },
                                onToggleStreaming = { viewModel?.toggleStreaming() },
                                isListMode = isListMode,
                                onToggleListMode = { viewModel?.toggleListMode() },
                                isStarRatingMode = isStarRatingMode,
                                onToggleStarRating = { viewModel?.toggleStarRateMode() },
                                onTutorial = { viewModel?.toggleTutorial() },
                                onDisclaimer = { viewModel?.toggleDisclaymer() },
                                onRefreshClick = handleFullReset
                            )
                        } else {
                            StitchesDraftingAssistantMainContent(
                                viewModel = viewModel,
                                choosenMap = choosenMap,
                                onBackClick = onBackClick,
                                onResetClick = handleFullReset,
                                isStreamingEnabled = isStreamingEnabled,
                                isStreamCollapsed = isStreamCollapsed,
                                onToggleCollapse = { isStreamCollapsed = !isStreamCollapsed },
                                onToggleStreaming = { viewModel?.toggleStreaming() },
                                isListMode = isListMode,
                                onToggleListMode = { viewModel?.toggleListMode() },
                                isStarRatingMode = isStarRatingMode,
                                onToggleStarRating = { viewModel?.toggleStarRateMode() },
                                onTutorial = { viewModel?.toggleTutorial() },
                                onDisclaimer = { viewModel?.toggleDisclaymer() }
                            )
                        }
                    }
                }
            }
        }

        if (isDisclaymerShown) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.height(48.dp))
                DisclaimerComposable(onClose = { viewModel?.toggleDisclaymer() })
            }
        }
    }
}

@Composable
fun StitchesDraftingAssistantLeftTeamStatsContent(
    viewModel: MainActivityViewModel?
) {
    val ownPicks by (viewModel?.pickedOwnTeamChamps?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val theirPicks by (viewModel?.pickedTheirTeamChamps?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val ownBans by (viewModel?.ownBannedChamps?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val theirsBans by (viewModel?.theirsBannedChamps?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val isStreamingEnabled by (viewModel?.isStreamingEnabled?.collectAsState() ?: remember { mutableStateOf(false) })
    val userSlotIndex by (viewModel?.userSlotIndex?.collectAsState() ?: remember { mutableStateOf(null) })

    val (synergyScore, counterScore, advantageScore) = rememberDraftStats(ownPicks, theirPicks)
    val advantageColor = when {
        advantageScore.startsWith("+") -> Color(0xFF4CAF50)
        advantageScore.startsWith("-") -> Color(0xFFE57373)
        else -> Color(0xFFA333FF)
    }

    StitchesTeamSelectionRow(
        ownTeamPicks = ownPicks,
        enemyTeamPicks = theirPicks,
        onRemoveOwnPick = { index ->
            viewModel?.removePick(index, TeamSide.OWN)
        },
        onRemoveEnemyPick = { index ->
            viewModel?.removePick(index, TeamSide.THEIR)
        },
        isVertical = false,
        isStreamingEnabled = isStreamingEnabled,
        userSlotIndex = userSlotIndex,
        onSelectUserSlot = { slotIdx ->
            viewModel?.toggleUserSlotIndex(slotIdx)
        }
    )

    StitchesBansSummaryBar(
        ownBans = ownBans,
        enemyBans = theirsBans,
        onRemoveOwnBan = { index ->
            viewModel?.removeBan(index, TeamSide.BANNEDOWN)
        },
        onRemoveEnemyBan = { index ->
            viewModel?.removeBan(index, TeamSide.BANNEDTHEIR)
        }
    )

    StitchesStatsSummaryBar(
        synergyText = synergyScore,
        counterText = counterScore,
        advantageText = advantageScore,
        advantageColor = advantageColor
    )
}

@Composable
fun StitchesDraftingAssistantMainRightContent(
    viewModel: MainActivityViewModel?
) {
    val ownPicks by (viewModel?.pickedOwnTeamChamps?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val theirPicks by (viewModel?.pickedTheirTeamChamps?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val choosableChamps by (viewModel?.distinctChosableChampList?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val sortState by (viewModel?.sortState?.collectAsState(SortState.OWNPOINTS) ?: remember { mutableStateOf(SortState.OWNPOINTS) })

    val searchQueryOwnTChamps by (viewModel?.filterOwnChampString?.collectAsState() ?: remember { mutableStateOf("") })
    val roleFilter by (viewModel?.roleFilter?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val favFilter by (viewModel?.favFilter?.collectAsState(false) ?: remember { mutableStateOf(false) })
    val userSlotIndex by (viewModel?.userSlotIndex?.collectAsState() ?: remember { mutableStateOf(null) })

    val topPick = choosableChamps.firstOrNull()
    val alternativePicks = choosableChamps.drop(1)

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StitchesSearchAndFilterRowForChampsSmall(
                searchQueryOwnTChamps = searchQueryOwnTChamps,
                roleFilter = roleFilter,
                favFilter = favFilter,
                setRoleFilter = { role -> viewModel?.setRoleFilter(role) },
                updateChampSearchQuery = { query -> viewModel?.updateChampSearchQuery(query) },
                toggleFavFilter = { viewModel?.toggleFavFilter() }
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 76.dp)
            ) {
                item {
                    if (topPick != null) {
                        StitchesTopRecommendationCard(
                            champ = topPick,
                            sortState = sortState,
                            ownPicks = ownPicks,
                            theirPicks = theirPicks,
                            onLockInOwn = {
                                val idx = choosableChamps.indexOfFirst { it.ChampName == topPick.ChampName }
                                if (idx != -1) {
                                    if (sortState == SortState.THEIRPOINTS) {
                                        viewModel?.setBansPerTeam(idx, TeamSide.BANNEDOWN)
                                    } else {
                                        viewModel?.pickChampForTeam(idx, TeamSide.OWN)
                                    }
                                }
                            },
                            onLockInEnemy = {
                                val idx = choosableChamps.indexOfFirst { it.ChampName == topPick.ChampName }
                                if (idx != -1) {
                                    if (sortState == SortState.THEIRPOINTS) {
                                        viewModel?.setBansPerTeam(idx, TeamSide.BANNEDTHEIR)
                                    } else {
                                        viewModel?.pickChampForTeam(idx, TeamSide.THEIR)
                                    }
                                }
                            },
                            onToggleFavorite = {
                                viewModel?.toggleFavoriteStatus(topPick.ChampName)
                            },
                            userSlotIndex = userSlotIndex
                        )
                    }
                }

                if (alternativePicks.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(id = R.string.stitches_alternative_options),
                            color = Color.Gray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    items(alternativePicks) { champ ->
                        StitchesAlternativeOptionItem(
                            champ = champ,
                            sortState = sortState,
                            onSelectOwn = {
                                val idx = choosableChamps.indexOfFirst { it.ChampName == champ.ChampName }
                                if (idx != -1) {
                                    if (sortState == SortState.THEIRPOINTS) {
                                        viewModel?.setBansPerTeam(idx, TeamSide.BANNEDOWN)
                                    } else {
                                        viewModel?.pickChampForTeam(idx, TeamSide.OWN)
                                    }
                                }
                            },
                            onSelectEnemy = {
                                val idx = choosableChamps.indexOfFirst { it.ChampName == champ.ChampName }
                                if (idx != -1) {
                                    if (sortState == SortState.THEIRPOINTS) {
                                        viewModel?.setBansPerTeam(idx, TeamSide.BANNEDTHEIR)
                                    } else {
                                        viewModel?.pickChampForTeam(idx, TeamSide.THEIR)
                                    }
                                }
                            },
                            onToggleFavorite = {
                                viewModel?.toggleFavoriteStatus(champ.ChampName)
                            }
                        )
                    }
                }
            }
        }

        // Floating Segmented Button at the very bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 4.dp)
        ) {
            StitchesAiTacticalPicksSection(
                sortState = sortState,
                setSortState = { viewModel?.setSortState(it) }
            )
        }
    }
}

@Composable
fun StitchesMapSelectionGridContent(
    viewModel: MainActivityViewModel? = null,
    isFullWidth: Boolean = false
) {
    val maps by (viewModel?.filteredMaps?.collectAsState(emptyList()) ?: remember { mutableStateOf(emptyList()) })
    val searchQuery by (viewModel?.filterMapsString?.collectAsState() ?: remember { mutableStateOf("") })

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel?.updateMapsSearchQuery(it) },
            placeholder = { Text(stringResource(id = R.string.stitches_search_map), color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryCyan,
                unfocusedBorderColor = Color(0xFF1E2633),
                focusedContainerColor = Color(0xFF141A23),
                unfocusedContainerColor = Color(0xFF141A23),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        val gridColumns = if (isFullWidth) GridCells.Fixed(4) else GridCells.Fixed(2)

        LazyVerticalGrid(
            columns = gridColumns,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(maps) { mapName ->
                StitchesMapTile(
                    mapName = mapName,
                    onClick = {
                        viewModel?.setChosenMapByName(mapName)
                    }
                )
            }
        }
    }
}

@Composable
fun StitchesMapSelectionScreen(
    viewModel: MainActivityViewModel? = null,
    isStreamingEnabled: Boolean = false,
    isStreamCollapsed: Boolean = false,
    onToggleCollapse: () -> Unit = {},
    onToggleStreaming: () -> Unit = {},
    isListMode: Boolean = false,
    onToggleListMode: () -> Unit = {},
    isStarRatingMode: Boolean = false,
    onToggleStarRating: () -> Unit = {},
    onTutorial: () -> Unit = {},
    onDisclaimer: () -> Unit = {},
    onRefreshClick: () -> Unit = {}
) {
    val isKeepScreenOn by (viewModel?.isKeepScreenOn?.collectAsState() ?: remember { mutableStateOf(true) })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0E14))
            .padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 4.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = 16.dp
            )
    ) {
        StitchesTopHeaderBar(
            onBackClick = {},
            onRefreshClick = onRefreshClick,
            isStreamingEnabled = isStreamingEnabled,
            isStreamCollapsed = isStreamCollapsed,
            onToggleCollapse = onToggleCollapse,
            onToggleStreaming = onToggleStreaming,
            isListMode = isListMode,
            onToggleListMode = onToggleListMode,
            isStarRatingMode = isStarRatingMode,
            onToggleStarRating = onToggleStarRating,
            onTutorial = onTutorial,
            onDisclaimer = onDisclaimer,
            isKeepScreenOn = isKeepScreenOn,
            onToggleKeepScreenOn = { viewModel?.toggleKeepScreenOn() }
        )

        Spacer(modifier = Modifier.height(12.dp))

        StitchesMapSelectionGridContent(viewModel = viewModel)
    }
}

@Composable
fun StitchesMapTile(
    mapName: String,
    onClick: () -> Unit
) {
    val drawableRes = Utilitys.mapMapNameToDrawable(mapName)
    val stringRes = Utilitys.mapMapNameToStringResource(mapName)

    Box(
        modifier = Modifier
            .height(110.dp)
            .fillMaxWidth()
            .background(Color(0xFF141A23), shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF1E2633), shape = RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.BottomCenter
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = mapName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            colorFilter = ColorFilter.tint(
                Color.Black.copy(alpha = 0.4f),
                blendMode = BlendMode.Darken
            )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                    )
                )
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(id = stringRes),
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
fun rememberDraftStats(
    ownPicks: List<ChampData>,
    theirPicks: List<ChampData>
): Triple<String, String, String> {
    return remember(ownPicks, theirPicks) {
        var synergySum = 0
        for (i in ownPicks.indices) {
            for (j in i + 1 until ownPicks.size) {
                val champA = ownPicks[i]
                val champB = ownPicks[j]
                val synergyEntry = champA.GoodTeamWith.find { it.ChampName == champB.ChampName }
                if (synergyEntry != null) {
                    synergySum += synergyEntry.ScoreValue
                } else {
                    val reverseEntry = champB.GoodTeamWith.find { it.ChampName == champA.ChampName }
                    if (reverseEntry != null) {
                        synergySum += reverseEntry.ScoreValue
                    }
                }
            }
        }
        val synergyText = if (ownPicks.size < 2) {
            "-"
        } else {
            "${(synergySum * 100 / 300).coerceIn(0, 100)}%"
        }

        var counterSum = 0
        for (own in ownPicks) {
            for (enemy in theirPicks) {
                val strongAgainst = own.StrongAgainst.find { it.ChampName == enemy.ChampName }
                if (strongAgainst != null) {
                    counterSum += strongAgainst.ScoreValue
                }
                val weakAgainst = own.WeakAgainst.find { it.ChampName == enemy.ChampName }
                if (weakAgainst != null) {
                    counterSum -= weakAgainst.ScoreValue
                }
            }
        }
        val counterText = if (ownPicks.isEmpty() || theirPicks.isEmpty()) {
            "-"
        } else {
            val valPercent = (50 + (counterSum / 5)).coerceIn(0, 100)
            "$valPercent%"
        }

        val ownTotalScore = ownPicks.sumOf { it.scoreOwn }
        val theirTotalScore = theirPicks.sumOf { it.scoreTheir }
        val totalScoreSum = ownTotalScore + theirTotalScore
        val advantageText = if (ownPicks.isEmpty() && theirPicks.isEmpty()) {
            "-"
        } else if (totalScoreSum > 0) {
            val netDiff = (((ownTotalScore - theirTotalScore).toFloat() / totalScoreSum) * 100).toInt()
            "${if (netDiff > 0) "+" else ""}$netDiff%"
        } else {
            "0%"
        }

        Triple(synergyText, counterText, advantageText)
    }
}



@Composable
fun StitchesLinearScoreIndicator(
    score: Int,
    modifier: Modifier = Modifier
) {
    val clampedScore = score.coerceIn(0, 100)
    val scoreColor = when {
        clampedScore >= 70 -> PrimaryCyan
        clampedScore >= 50 -> Color(0xFFFFD700)
        else -> Color(0xFFE57373)
    }

    Column(
        modifier = modifier.width(100.dp),
        horizontalAlignment = Alignment.End
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "$clampedScore",
                color = scoreColor,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "/100",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { clampedScore / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = scoreColor,
            trackColor = Color(0xFF1E2633),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StitchesSearchAndFilterRowForChampsSmall(
    searchQueryOwnTChamps: String,
    roleFilter: List<RoleEnum>,
    favFilter: Boolean,
    setRoleFilter: (RoleEnum?) -> Unit,
    updateChampSearchQuery: (String) -> Unit,
    toggleFavFilter: () -> Unit
) {
    var isSearchVisible by remember { mutableStateOf(searchQueryOwnTChamps.isNotEmpty()) }

    Column(modifier = Modifier.fillMaxWidth()) {
        AnimatedVisibility(
            visible = isSearchVisible,
            enter = expandVertically(animationSpec = tween(300)) + fadeIn(animationSpec = tween(300)),
            exit = shrinkVertically(animationSpec = tween(300)) + fadeOut(animationSpec = tween(300))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = searchQueryOwnTChamps,
                    onValueChange = updateChampSearchQuery,
                    placeholder = { Text(stringResource(id = R.string.stitches_search_champ), color = Color.Gray, fontSize = 13.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryCyan,
                        unfocusedBorderColor = Color(0xFF1E2633),
                        focusedContainerColor = Color(0xFF141A23),
                        unfocusedContainerColor = Color(0xFF141A23),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    singleLine = true,
                    trailingIcon = {
                        if (searchQueryOwnTChamps.isNotEmpty()) {
                            IconButton(onClick = { updateChampSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val roles = listOf(
                Triple(RoleEnum.tank, R.drawable.tank, "Tank"),
                Triple(RoleEnum.ranged, R.drawable.icon_ranged, "Ranged"),
                Triple(RoleEnum.melee, R.drawable.icon_melee, "Melee"),
                Triple(RoleEnum.heal, R.drawable.icon_heiler, "Heal"),
                Triple(RoleEnum.bruiser, R.drawable.icon_bruiser, "Bruiser"),
                Triple(RoleEnum.support, R.drawable.support, "Support")
            )

            roles.forEach { (role, iconRes, desc) ->
                val selected = roleFilter.contains(role)
                FilterChip(
                    selected = selected,
                    onClick = { setRoleFilter(role) },
                    label = {},
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = desc,
                            modifier = Modifier.size(16.dp),
                            tint = if (selected) Color.Black else Color.LightGray
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = Color(0xFF141A23),
                        selectedContainerColor = PrimaryCyan,
                        selectedLabelColor = Color.Black
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selected,
                        borderColor = Color(0xFF1E2633),
                        selectedBorderColor = PrimaryCyan
                    )
                )
            }

            val favSelected = favFilter
            FilterChip(
                selected = favSelected,
                onClick = toggleFavFilter,
                label = {},
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = "Favorite",
                        modifier = Modifier.size(16.dp),
                        tint = if (favSelected) Color.White else Color.LightGray
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color(0xFF141A23),
                    selectedContainerColor = Color(0xFFA333FF),
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp),
                shape = RoundedCornerShape(8.dp),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = favSelected,
                    borderColor = Color(0xFF1E2633),
                    selectedBorderColor = Color(0xFFA333FF)
                )
            )

            val searchSelected = isSearchVisible || searchQueryOwnTChamps.isNotEmpty()
            FilterChip(
                selected = searchSelected,
                onClick = { isSearchVisible = !isSearchVisible },
                label = {},
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        modifier = Modifier.size(16.dp),
                        tint = if (searchSelected) Color.Black else Color.LightGray
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color(0xFF141A23),
                    selectedContainerColor = PrimaryCyan,
                    selectedLabelColor = Color.Black
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp),
                shape = RoundedCornerShape(8.dp),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = searchSelected,
                    borderColor = Color(0xFF1E2633),
                    selectedBorderColor = PrimaryCyan
                )
            )
        }
    }
}

@Composable
fun StitchesDraftingAssistantMainContent(
    viewModel: MainActivityViewModel? = null,
    choosenMap: String,
    onBackClick: () -> Unit,
    onResetClick: () -> Unit,
    isStreamingEnabled: Boolean = false,
    isStreamCollapsed: Boolean = false,
    onToggleCollapse: () -> Unit = {},
    onToggleStreaming: () -> Unit = {},
    isListMode: Boolean = false,
    onToggleListMode: () -> Unit = {},
    isStarRatingMode: Boolean = false,
    onToggleStarRating: () -> Unit = {},
    onTutorial: () -> Unit = {},
    onDisclaimer: () -> Unit = {}
) {
    val ownPicks by (viewModel?.pickedOwnTeamChamps?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val theirPicks by (viewModel?.pickedTheirTeamChamps?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val ownBans by (viewModel?.ownBannedChamps?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val theirsBans by (viewModel?.theirsBannedChamps?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val choosableChamps by (viewModel?.distinctChosableChampList?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val sortState by (viewModel?.sortState?.collectAsState(SortState.OWNPOINTS) ?: remember { mutableStateOf(SortState.OWNPOINTS) })
    val resetCounter by (viewModel?.resetCounter?.collectAsState() ?: remember { mutableStateOf(0) })

    val searchQueryOwnTChamps by (viewModel?.filterOwnChampString?.collectAsState() ?: remember { mutableStateOf("") })
    val roleFilter by (viewModel?.roleFilter?.collectAsState() ?: remember { mutableStateOf(emptyList()) })
    val favFilter by (viewModel?.favFilter?.collectAsState(false) ?: remember { mutableStateOf(false) })
    val isKeepScreenOn by (viewModel?.isKeepScreenOn?.collectAsState() ?: remember { mutableStateOf(true) })
    val userSlotIndex by (viewModel?.userSlotIndex?.collectAsState() ?: remember { mutableStateOf(null) })

    val topPick = choosableChamps.firstOrNull()
    val alternativePicks = choosableChamps.drop(1)

    val (synergyScore, counterScore, advantageScore) = rememberDraftStats(ownPicks, theirPicks)
    val advantageColor = when {
        advantageScore.startsWith("+") -> Color(0xFF4CAF50)
        advantageScore.startsWith("-") -> Color(0xFFE57373)
        else -> Color(0xFFA333FF)
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0E14))
            .padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 4.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = 16.dp
            )
    ) {
        // Top Header Bar wrapped with MainWindowAdInterstitial to include full FAB functionality (reset + ads)
        MainWindowAdInterstitial { showAd ->
            StitchesTopHeaderBar(
                onBackClick = onBackClick,
                onRefreshClick = {
                    onResetClick()
                    val freeResetCount = 5
                    val adPeriod = 300
                    if (resetCounter > freeResetCount && resetCounter % adPeriod == 0) {
                        showAd()
                    }
                },
                isStreamingEnabled = isStreamingEnabled,
                isStreamCollapsed = isStreamCollapsed,
                onToggleCollapse = onToggleCollapse,
                onToggleStreaming = onToggleStreaming,
                isListMode = isListMode,
                onToggleListMode = onToggleListMode,
                isStarRatingMode = isStarRatingMode,
                onToggleStarRating = onToggleStarRating,
                onTutorial = onTutorial,
                onDisclaimer = onDisclaimer,
                isKeepScreenOn = isKeepScreenOn,
                onToggleKeepScreenOn = { viewModel?.toggleKeepScreenOn() }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left Column (Map, VideoStream, Teams, Bans, Stats)
                Column(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StitchesMapCard(
                        mapName = choosenMap,
                        onMapClick = {
                            viewModel?.clearChoosenMap()
                        }
                    )

                    if (isStreamingEnabled) {
                        VideoStreamComposable(
                            isCollapsed = isStreamCollapsed,
                            onToggleCollapse = onToggleCollapse,
                            onRecognizedOwnTeamPicks = { champList ->
                                viewModel?.pickByTextRecognition(champList, TeamSide.OWN)
                            },
                            onRecognizedTheirTeamPicks = { champList ->
                                viewModel?.pickByTextRecognition(champList, TeamSide.THEIR)
                            },
                            onRecognizedMapsText = { mapList ->
                                if (mapList.isNotEmpty()) {
                                    viewModel?.setChosenMapByTextRecognition(mapList.first())
                                }
                            },
                            toggleStreaming = { viewModel?.toggleStreaming() },
                            onLanguageChanged = { viewModel?.setLanguage(it) },
                            isLandscape = true
                        )
                    }

                    StitchesTeamSelectionRow(
                        ownTeamPicks = ownPicks,
                        enemyTeamPicks = theirPicks,
                        onRemoveOwnPick = { index ->
                            viewModel?.removePick(index, TeamSide.OWN)
                        },
                        onRemoveEnemyPick = { index ->
                            viewModel?.removePick(index, TeamSide.THEIR)
                        },
                        isVertical = false,
                        isStreamingEnabled = isStreamingEnabled,
                        userSlotIndex = userSlotIndex,
                        onSelectUserSlot = { slotIdx ->
                            viewModel?.toggleUserSlotIndex(slotIdx)
                        }
                    )

                    StitchesBansSummaryBar(
                        ownBans = ownBans,
                        enemyBans = theirsBans,
                        onRemoveOwnBan = { index ->
                            viewModel?.removeBan(index, TeamSide.BANNEDOWN)
                        },
                        onRemoveEnemyBan = { index ->
                            viewModel?.removeBan(index, TeamSide.BANNEDTHEIR)
                        }
                    )

                    StitchesStatsSummaryBar(
                        synergyText = synergyScore,
                        counterText = counterScore,
                        advantageText = advantageScore,
                        advantageColor = advantageColor
                    )
                }

                // Right Column (Segmented Button, Filters, Recommendations, Alternatives)
                Box(
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight()
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StitchesSearchAndFilterRowForChampsSmall(
                            searchQueryOwnTChamps = searchQueryOwnTChamps,
                            roleFilter = roleFilter,
                            favFilter = favFilter,
                            setRoleFilter = { role -> viewModel?.setRoleFilter(role) },
                            updateChampSearchQuery = { query -> viewModel?.updateChampSearchQuery(query) },
                            toggleFavFilter = { viewModel?.toggleFavFilter() }
                        )

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 76.dp)
                        ) {
                            item {
                                if (topPick != null) {
                                    StitchesTopRecommendationCard(
                                        champ = topPick,
                                        sortState = sortState,
                                        ownPicks = ownPicks,
                                        theirPicks = theirPicks,
                                        onLockInOwn = {
                                            val idx = choosableChamps.indexOfFirst { it.ChampName == topPick.ChampName }
                                            if (idx != -1) {
                                                if (sortState == SortState.THEIRPOINTS) {
                                                    viewModel?.setBansPerTeam(idx, TeamSide.BANNEDOWN)
                                                } else {
                                                    viewModel?.pickChampForTeam(idx, TeamSide.OWN)
                                                }
                                            }
                                        },
                                        onLockInEnemy = {
                                            val idx = choosableChamps.indexOfFirst { it.ChampName == topPick.ChampName }
                                            if (idx != -1) {
                                                if (sortState == SortState.THEIRPOINTS) {
                                                    viewModel?.setBansPerTeam(idx, TeamSide.BANNEDTHEIR)
                                                } else {
                                                    viewModel?.pickChampForTeam(idx, TeamSide.THEIR)
                                                }
                                            }
                                        },
                                        onToggleFavorite = {
                                            viewModel?.toggleFavoriteStatus(topPick.ChampName)
                                        },
                                        userSlotIndex = userSlotIndex
                                    )
                                }
                            }

                            if (alternativePicks.isNotEmpty()) {
                                item {
                                    Text(
                                        text = stringResource(id = R.string.stitches_alternative_options),
                                        color = Color.Gray,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                }
                                items(alternativePicks) { champ ->
                                    StitchesAlternativeOptionItem(
                                        champ = champ,
                                        sortState = sortState,
                                        onSelectOwn = {
                                            val idx = choosableChamps.indexOfFirst { it.ChampName == champ.ChampName }
                                            if (idx != -1) {
                                                if (sortState == SortState.THEIRPOINTS) {
                                                    viewModel?.setBansPerTeam(idx, TeamSide.BANNEDOWN)
                                                } else {
                                                    viewModel?.pickChampForTeam(idx, TeamSide.OWN)
                                                }
                                            }
                                        },
                                        onSelectEnemy = {
                                            val idx = choosableChamps.indexOfFirst { it.ChampName == champ.ChampName }
                                            if (idx != -1) {
                                                if (sortState == SortState.THEIRPOINTS) {
                                                    viewModel?.setBansPerTeam(idx, TeamSide.BANNEDTHEIR)
                                                } else {
                                                    viewModel?.pickChampForTeam(idx, TeamSide.THEIR)
                                                }
                                            }
                                        },
                                        onToggleFavorite = {
                                            viewModel?.toggleFavoriteStatus(champ.ChampName)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Floating Segmented Button at the very bottom (Z-axis above StitchesAlternativeOptionItem)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(bottom = 4.dp)
                    ) {
                        StitchesAiTacticalPicksSection(
                            sortState = sortState,
                            setSortState = { viewModel?.setSortState(it) }
                        )
                    }
                }
            }
        } else {
            // Portrait Layout
            StitchesMapCard(
                mapName = choosenMap,
                onMapClick = {
                    viewModel?.clearChoosenMap()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            StitchesTeamSelectionRow(
                ownTeamPicks = ownPicks,
                enemyTeamPicks = theirPicks,
                onRemoveOwnPick = { index ->
                    viewModel?.removePick(index, TeamSide.OWN)
                },
                onRemoveEnemyPick = { index ->
                    viewModel?.removePick(index, TeamSide.THEIR)
                },
                isVertical = false,
                isStreamingEnabled = isStreamingEnabled,
                userSlotIndex = userSlotIndex,
                onSelectUserSlot = { slotIdx ->
                    viewModel?.toggleUserSlotIndex(slotIdx)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            StitchesBansSummaryBar(
                ownBans = ownBans,
                enemyBans = theirsBans,
                onRemoveOwnBan = { index ->
                    viewModel?.removeBan(index, TeamSide.BANNEDOWN)
                },
                onRemoveEnemyBan = { index ->
                    viewModel?.removeBan(index, TeamSide.BANNEDTHEIR)
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            StitchesStatsSummaryBar(
                synergyText = synergyScore,
                counterText = counterScore,
                advantageText = advantageScore,
                advantageColor = advantageColor
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StitchesSearchAndFilterRowForChampsSmall(
                        searchQueryOwnTChamps = searchQueryOwnTChamps,
                        roleFilter = roleFilter,
                        favFilter = favFilter,
                        setRoleFilter = { role -> viewModel?.setRoleFilter(role) },
                        updateChampSearchQuery = { query -> viewModel?.updateChampSearchQuery(query) },
                        toggleFavFilter = { viewModel?.toggleFavFilter() }
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 76.dp)
                    ) {
                        item {
                            if (topPick != null) {
                                StitchesTopRecommendationCard(
                                    champ = topPick,
                                    sortState = sortState,
                                    ownPicks = ownPicks,
                                    theirPicks = theirPicks,
                                    onLockInOwn = {
                                        val idx = choosableChamps.indexOfFirst { it.ChampName == topPick.ChampName }
                                        if (idx != -1) {
                                            if (sortState == SortState.THEIRPOINTS) {
                                                viewModel?.setBansPerTeam(idx, TeamSide.BANNEDOWN)
                                            } else {
                                                viewModel?.pickChampForTeam(idx, TeamSide.OWN)
                                            }
                                        }
                                    },
                                    onLockInEnemy = {
                                        val idx = choosableChamps.indexOfFirst { it.ChampName == topPick.ChampName }
                                        if (idx != -1) {
                                            if (sortState == SortState.THEIRPOINTS) {
                                                viewModel?.setBansPerTeam(idx, TeamSide.BANNEDTHEIR)
                                            } else {
                                                viewModel?.pickChampForTeam(idx, TeamSide.THEIR)
                                            }
                                        }
                                    },
                                    onToggleFavorite = {
                                        viewModel?.toggleFavoriteStatus(topPick.ChampName)
                                    },
                                    userSlotIndex = userSlotIndex
                                )
                            }
                        }

                        if (alternativePicks.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(id = R.string.stitches_alternative_options),
                                    color = Color.Gray,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            items(alternativePicks) { champ ->
                                StitchesAlternativeOptionItem(
                                    champ = champ,
                                    sortState = sortState,
                                    onSelectOwn = {
                                        val idx = choosableChamps.indexOfFirst { it.ChampName == champ.ChampName }
                                        if (idx != -1) {
                                            if (sortState == SortState.THEIRPOINTS) {
                                                viewModel?.setBansPerTeam(idx, TeamSide.BANNEDOWN)
                                            } else {
                                                viewModel?.pickChampForTeam(idx, TeamSide.OWN)
                                            }
                                        }
                                    },
                                    onSelectEnemy = {
                                        val idx = choosableChamps.indexOfFirst { it.ChampName == champ.ChampName }
                                        if (idx != -1) {
                                            if (sortState == SortState.THEIRPOINTS) {
                                                viewModel?.setBansPerTeam(idx, TeamSide.BANNEDTHEIR)
                                            } else {
                                                viewModel?.pickChampForTeam(idx, TeamSide.THEIR)
                                            }
                                        }
                                    },
                                    onToggleFavorite = {
                                        viewModel?.toggleFavoriteStatus(champ.ChampName)
                                    }
                                )
                            }
                        }
                    }
                }

                // Floating Segmented Button at the very bottom (Z-axis above StitchesAlternativeOptionItem)
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = 4.dp)
                ) {
                    StitchesAiTacticalPicksSection(
                        sortState = sortState,
                        setSortState = { viewModel?.setSortState(it) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun StitchesAiTacticalPicksSection(
    sortState: SortState,
    setSortState: (SortState) -> Unit
) {
    StitchesSegmentedButtonToOrderChamplistComposable(
        setSortState = setSortState,
        sortState = sortState,
        onButtonClick = {}
    )
}

@Composable
fun StitchesTopHeaderBar(
    onBackClick: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    isStreamingEnabled: Boolean = false,
    isStreamCollapsed: Boolean = false,
    onToggleCollapse: () -> Unit = {},
    onToggleStreaming: () -> Unit = {},
    isListMode: Boolean = false,
    onToggleListMode: () -> Unit = {},
    isStarRatingMode: Boolean = false,
    onToggleStarRating: () -> Unit = {},
    onTutorial: () -> Unit = {},
    onDisclaimer: () -> Unit = {},
    isKeepScreenOn: Boolean = true,
    onToggleKeepScreenOn: () -> Unit = {}
) {
    var expandedSettings by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(id = R.string.stitches_drafting_assistant),
                color = PrimaryCyan,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (FeatureToggles.isEnabled(FeatureToggle.STREAMING_MODE) && isStreamingEnabled) {
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF1E2633))
                        .clickable { onToggleCollapse() }
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    val infiniteTransition = rememberInfiniteTransition(label = "RedDotPulse")
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.2f,
                        targetValue = 1.0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 900, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "pulseAlpha"
                    )

                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .graphicsLayer { alpha = pulseAlpha }
                            .background(Color.Red, shape = CircleShape)
                            .border(0.5.dp, Color(0xFFFF8A8A), shape = CircleShape)
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = "LIVE",
                        color = Color.Red,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.width(2.dp))

                    Icon(
                        imageVector = if (isStreamCollapsed) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                        contentDescription = if (isStreamCollapsed) "Expand" else "Collapse",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(Color(0xFF0F151E), shape = RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF1E2633), shape = RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { expandedSettings = !expandedSettings },
                    contentAlignment = Alignment.Center
                ) {
                    if (expandedSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = PrimaryCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                DropdownMenu(
                    expanded = expandedSettings,
                    onDismissRequest = { expandedSettings = false },
                    containerColor = Color(0xFF0E141D),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PrimaryCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.width(280.dp)
                ) {
                    if (FeatureToggles.isEnabled(FeatureToggle.STREAMING_MODE)) {
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = stringResource(R.string.main_acitivity_menu_streaming_mode),
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Switch(
                                        checked = isStreamingEnabled,
                                        onCheckedChange = {
                                            onToggleStreaming()
                                            expandedSettings = false
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = PrimaryCyan,
                                            checkedTrackColor = PrimaryCyan.copy(alpha = 0.4f),
                                            uncheckedThumbColor = Color.Gray,
                                            uncheckedTrackColor = Color(0xFF1E2633),
                                            checkedBorderColor = PrimaryCyan,
                                            uncheckedBorderColor = Color(0xFF1E2633)
                                        )
                                    )
                                }
                            },
                            onClick = {
                                onToggleStreaming()
                                expandedSettings = false
                            }
                        )
                        HorizontalDivider(color = Color(0xFF1E2633), thickness = 1.dp)
                    }
                    /*DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isStarRatingMode) stringResource(R.string.main_acitivity_menu_number_rating) else stringResource(R.string.main_acitivity_menu_starrating),
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = isStarRatingMode,
                                    onCheckedChange = {
                                        onToggleStarRating()
                                        expandedSettings = false
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PrimaryCyan,
                                        checkedTrackColor = PrimaryCyan.copy(alpha = 0.4f),
                                        uncheckedThumbColor = Color.Gray,
                                        uncheckedTrackColor = Color(0xFF1E2633),
                                        checkedBorderColor = PrimaryCyan,
                                        uncheckedBorderColor = Color(0xFF1E2633)
                                    )
                                )
                            }
                        },
                        onClick = {
                            onToggleStarRating()
                            expandedSettings = false
                        }
                    )
                    HorizontalDivider(color = Color(0xFF1E2633), thickness = 1.dp)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.main_acitivity_menu_tutorial),
                                color = Color.White,
                                fontSize = 15.sp
                            )
                        },
                        onClick = {
                            onTutorial()
                            expandedSettings = false
                        }
                    )
                    HorizontalDivider(color = Color(0xFF1E2633), thickness = 1.dp)
                    */

                    DropdownMenuItem(
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.main_activity_menu_keep_screen_on),
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = isKeepScreenOn,
                                    onCheckedChange = {
                                        onToggleKeepScreenOn()
                                        expandedSettings = false
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PrimaryCyan,
                                        checkedTrackColor = PrimaryCyan.copy(alpha = 0.4f),
                                        uncheckedThumbColor = Color.Gray,
                                        uncheckedTrackColor = Color(0xFF1E2633),
                                        checkedBorderColor = PrimaryCyan,
                                        uncheckedBorderColor = Color(0xFF1E2633)
                                    )
                                )
                            }
                        },
                        onClick = {
                            onToggleKeepScreenOn()
                            expandedSettings = false
                        }
                    )
                    HorizontalDivider(color = Color(0xFF1E2633), thickness = 1.dp)

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.main_acitivity_menu_disclaimer),
                                color = Color.White,
                                fontSize = 15.sp
                            )
                        },
                        onClick = {
                            onDisclaimer()
                            expandedSettings = false
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(Color(0xFF0F151E), shape = RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF1E2633), shape = RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onRefreshClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun StitchesMapCard(mapName: String, onMapClick: () -> Unit) {
    val drawableRes = Utilitys.mapMapNameToDrawable(mapName)
    val stringRes = Utilitys.mapMapNameToStringResource(mapName)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(Color(0xFF141A23), shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF1E2633), shape = RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onMapClick),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = mapName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            colorFilter = ColorFilter.tint(
                Color.Black.copy(alpha = 0.5f),
                blendMode = BlendMode.Darken
            )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(id = stringRes).uppercase(),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                color = Color(0xFF1E2633),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.stitches_change),
                    color = PrimaryCyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

fun getChampForSlot(teamPicks: List<ChampData>, slotIndex: Int): ChampData? {
    val targetPickPos = slotIndex + 1
    val hasPositionedPicks = teamPicks.any { it.pickPos in 1..5 }
    return if (hasPositionedPicks) {
        teamPicks.firstOrNull { it.pickPos == targetPickPos }
    } else {
        teamPicks.getOrNull(slotIndex)
    }
}

@Composable
fun StitchesTeamSelectionRow(
    ownTeamPicks: List<ChampData>,
    enemyTeamPicks: List<ChampData>,
    onRemoveOwnPick: (Int) -> Unit,
    onRemoveEnemyPick: (Int) -> Unit,
    isVertical: Boolean = false,
    isStreamingEnabled: Boolean = false,
    userSlotIndex: Int? = null,
    onSelectUserSlot: (Int) -> Unit = {}
) {
    val yourTeamCard = @Composable {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141A23), shape = RoundedCornerShape(12.dp))
                .border(
                    1.dp,
                    if (userSlotIndex != null) Color(0xFFFFD700).copy(alpha = 0.6f) else PrimaryCyan.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(8.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.stitches_your_team),
                        color = PrimaryCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${ownTeamPicks.size}/5",
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 0 until 5) {
                        val pick = getChampForSlot(ownTeamPicks, i)
                        val isUserSlot = (userSlotIndex == i)
                        Box(modifier = Modifier.weight(1f)) {
                            StitchesTeamSlotItem(
                                champ = pick,
                                isOwn = true,
                                isUserSlot = isUserSlot,
                                clickableEnabled = if (isStreamingEnabled) true else (pick != null),
                                onClick = {
                                    if (isStreamingEnabled) {
                                        onSelectUserSlot(i)
                                    } else {
                                        if (pick != null) {
                                            val idx = ownTeamPicks.indexOf(pick)
                                            if (idx != -1) {
                                                onRemoveOwnPick(idx)
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    val enemyTeamCard = @Composable {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141A23), shape = RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFFA333FF).copy(alpha = 0.4f), shape = RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${enemyTeamPicks.size}/5",
                        color = Color.Gray,
                        fontSize = 10.sp
                    )
                    Text(
                        text = stringResource(id = R.string.stitches_enemy_team),
                        color = Color(0xFFA333FF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    for (i in 0 until 5) {
                        val pick = getChampForSlot(enemyTeamPicks, i)
                        Box(modifier = Modifier.weight(1f)) {
                            StitchesTeamSlotItem(
                                champ = pick,
                                isOwn = false,
                                onClick = {
                                    if (pick != null) {
                                        val idx = enemyTeamPicks.indexOf(pick)
                                        if (idx != -1) {
                                            onRemoveEnemyPick(idx)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (isVertical) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            yourTeamCard()
            enemyTeamCard()
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) { yourTeamCard() }
            Box(modifier = Modifier.weight(1f)) { enemyTeamCard() }
        }
    }
}

@Composable
fun StitchesTeamSlotItem(
    champ: ChampData?,
    isOwn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isUserSlot: Boolean = false,
    clickableEnabled: Boolean = true
) {
    val goldAccent = Color(0xFFFFD700)
    val borderColor = when {
        isUserSlot -> goldAccent
        isOwn -> PrimaryCyan
        else -> Color(0xFFA333FF)
    }
    val borderWidth = if (isUserSlot) 2.5.dp else 1.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(
                if (isUserSlot) Color(0xFF262110) else Color(0xFF1E2633),
                shape = RoundedCornerShape(6.dp)
            )
            .border(borderWidth, if (isUserSlot || champ != null) borderColor else Color.DarkGray, shape = RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .clickable(enabled = clickableEnabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (champ != null) {
            val newPickslotImgRes = Utilitys.mapChampNameToNewPickslotDrawable(champ.ChampName)
            val fallbackImgRes = Utilitys.mapChampNameToPortraitDrawable(champ.ChampName)
            val imgRes = newPickslotImgRes ?: fallbackImgRes

            if (imgRes != null) {
                Image(
                    painter = painterResource(id = imgRes),
                    contentDescription = champ.localName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(6.dp))
                )
            } else {
                Text(text = getShortChampName(champ.localName), color = Color.White, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        } else {
            Text(text = "+", color = if (isUserSlot) goldAccent else Color.Gray, fontSize = 14.sp)
        }

        if (isUserSlot) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(goldAccent.copy(alpha = 0.12f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .background(goldAccent, shape = RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.stitches_you),
                    color = Color.Black,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun StitchesBanProhibitionIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFFFF5252)
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val strokeWidth = (size.minDimension * 0.12f).coerceAtLeast(1.5f)
        val center = Offset(size.width / 2f, size.height / 2f)

        drawCircle(
            color = tint,
            radius = radius - strokeWidth / 2f,
            center = center,
            style = Stroke(width = strokeWidth)
        )

        val inset = strokeWidth / 2f
        val angle = Math.toRadians(45.0)
        val dx = ((radius - inset) * Math.cos(angle)).toFloat()
        val dy = ((radius - inset) * Math.sin(angle)).toFloat()

        drawLine(
            color = tint,
            start = Offset(center.x - dx, center.y - dy),
            end = Offset(center.x + dx, center.y + dy),
            strokeWidth = strokeWidth
        )
    }
}

@Composable
fun StitchesBanSlotItem(
    champ: ChampData?,
    isOwn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = if (isOwn) PrimaryCyan else Color(0xFFA333FF)

    Box(
        modifier = modifier
            .size(36.dp)
            .then(
                if (champ != null) {
                    Modifier
                        .background(Color(0xFF1E2633), shape = RoundedCornerShape(6.dp))
                        .border(1.dp, accentColor.copy(alpha = 0.6f), shape = RoundedCornerShape(6.dp))
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                        .drawWithContent {
                            drawContent()
                            val strokeWidthPx = 1.dp.toPx()
                            val cornerRadiusPx = 6.dp.toPx()
                            drawRoundRect(
                                color = accentColor.copy(alpha = 0.4f),
                                style = Stroke(
                                    width = strokeWidthPx,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                ),
                                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx)
                            )
                        }
                        .background(Color(0xFF141A23), shape = RoundedCornerShape(6.dp))
                        .clip(RoundedCornerShape(6.dp))
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (champ != null) {
            val newPickslotImgRes = Utilitys.mapChampNameToNewPickslotDrawable(champ.ChampName)
            val fallbackImgRes = Utilitys.mapChampNameToPortraitDrawable(champ.ChampName)
            val imgRes = newPickslotImgRes ?: fallbackImgRes

            if (imgRes != null) {
                Image(
                    painter = painterResource(id = imgRes),
                    contentDescription = champ.localName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                )
            } else {
                Text(
                    text = getShortChampName(champ.localName),
                    color = Color.White,
                    fontSize = 8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            StitchesBanProhibitionIcon(
                modifier = Modifier.size(16.dp),
                tint = accentColor
            )
        } else {
            Text(
                text = "-",
                color = accentColor.copy(alpha = 0.5f),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun StitchesBansSummaryBar(
    ownBans: List<ChampData>,
    enemyBans: List<ChampData>,
    onRemoveOwnBan: (Int) -> Unit,
    onRemoveEnemyBan: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF141A23), shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF1E2633), shape = RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Your Team Bans
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(16.dp)
                        .background(PrimaryCyan, shape = RoundedCornerShape(2.dp))
                )
                Spacer(modifier = Modifier.width(2.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 0 until 3) {
                        val banChamp = ownBans.getOrNull(i)
                        StitchesBanSlotItem(
                            champ = banChamp,
                            isOwn = true,
                            onClick = {
                                if (banChamp != null) {
                                    onRemoveOwnBan(i)
                                }
                            }
                        )
                    }
                }
            }

            // Enemy Team Bans
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (i in 0 until 3) {
                        val banChamp = enemyBans.getOrNull(i)
                        StitchesBanSlotItem(
                            champ = banChamp,
                            isOwn = false,
                            onClick = {
                                if (banChamp != null) {
                                    onRemoveEnemyBan(i)
                                }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.width(2.dp))
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(16.dp)
                        .background(Color(0xFFA333FF), shape = RoundedCornerShape(2.dp))
                )
            }
        }
    }
}

@Composable
fun StitchesStatsSummaryBar(
    synergyText: String,
    counterText: String,
    advantageText: String,
    advantageColor: Color = Color(0xFFA333FF)
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF141A23), shape = RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StitchesStatItem(label = stringResource(id = R.string.stitches_synergy), value = synergyText, valueColor = PrimaryCyan)
        StitchesStatItem(label = stringResource(id = R.string.stitches_counter), value = counterText, valueColor = Color(0xFF4CAF50))
        StitchesStatItem(label = stringResource(id = R.string.stitches_advantage), value = advantageText, valueColor = advantageColor)
    }
}

@Composable
fun StitchesStatItem(label: String, value: String, valueColor: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = value, color = valueColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun StitchesTopRecommendationCard(
    champ: ChampData,
    sortState: SortState,
    ownPicks: List<ChampData>,
    theirPicks: List<ChampData>,
    onLockInOwn: () -> Unit,
    onLockInEnemy: () -> Unit,
    onToggleFavorite: () -> Unit,
    userSlotIndex: Int? = null
) {
    val imgRes = Utilitys.mapChampNameToPortraitDrawable(champ.ChampName)

    val isBanMode = sortState == SortState.THEIRPOINTS
    val baseScore = if (isBanMode) champ.scoreTheir else champ.scoreOwn

    val ownPicksForSynergy = if (!isBanMode && userSlotIndex != null) {
        val userChamp = getChampForSlot(ownPicks, userSlotIndex)
        if (userChamp != null) {
            ownPicks.filterNot { it.ChampName.equals(userChamp.ChampName, ignoreCase = true) }
        } else {
            ownPicks
        }
    } else {
        ownPicks
    }

    val synergyMatches = if (!isBanMode) {
        champ.GoodTeamWith.filter { gw ->
            gw.ScoreValue > 50 && ownPicksForSynergy.any { it.ChampName.equals(gw.ChampName, ignoreCase = true) }
        }
    } else {
        emptyList()
    }

    val counterMatches = if (!isBanMode) {
        champ.StrongAgainst.filter { sa ->
            sa.ScoreValue > 50 && theirPicks.any { it.ChampName.equals(sa.ChampName, ignoreCase = true) }
        }
    } else {
        champ.StrongAgainst.filter { sa ->
            sa.ScoreValue > 50 && ownPicks.any { it.ChampName.equals(sa.ChampName, ignoreCase = true) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF141A23), shape = RoundedCornerShape(16.dp))
            .border(
                1.5f.dp,
                if (isBanMode) Color(0xFFA333FF).copy(alpha = 0.8f) else PrimaryCyan.copy(alpha = 0.6f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Portrait with Favorite Button
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(Color.Black, shape = RoundedCornerShape(12.dp))
                            .border(1.dp, if (isBanMode) Color(0xFFA333FF) else PrimaryCyan, shape = RoundedCornerShape(12.dp))
                    ) {
                        if (imgRes != null) {
                            Image(
                                painter = painterResource(id = imgRes),
                                contentDescription = champ.localName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = getShortChampName(champ.localName).uppercase(),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = "Favorite",
                                    tint = if (champ.isAFavoriteChamp) Color.Red else Color.Gray,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = champ.origin?.name ?: "Nexus Hero",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        // ICV Alternative Roles Row
                        StitchesIcvRolesRow(champ = champ)
                    }
                }
                StitchesLinearScoreIndicator(
                    score = baseScore
                )
            }

            if (synergyMatches.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = Color(0xFF141A23),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, PrimaryCyan.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "Synergy",
                            tint = PrimaryCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Synergy with ${synergyMatches.joinToString(", ") { getShortChampName(it.ChampName) }}",
                            color = PrimaryCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (counterMatches.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                val counterColor = if (isBanMode) Color(0xFFA333FF) else Color(0xFFFF8A65)
                Surface(
                    color = Color(0xFF141A23),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, counterColor.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Counter",
                            tint = counterColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBanMode) {
                                "Counters own team: ${counterMatches.joinToString(", ") { getShortChampName(it.ChampName) }}"
                            } else {
                                "Counters ${counterMatches.joinToString(", ") { getShortChampName(it.ChampName) }}"
                            },
                            color = counterColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.stitches_win_rate),
                        color = Color.Gray,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                    StitchesWinRateArrowIndicator(
                        winRateStr = champ.current_winrate
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isBanMode) {
                        Button(
                            onClick = onLockInOwn,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2229)),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            modifier = Modifier.height(28.dp),
                            border = BorderStroke(1.dp, PrimaryCyan)
                        ) {
                            Icon(Icons.Default.Block, contentDescription = "Ban Own", tint = PrimaryCyan, modifier = Modifier.size(16.dp))
                        }
                        Button(
                            onClick = onLockInEnemy,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2229)),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                            modifier = Modifier.height(28.dp),
                            border = BorderStroke(1.dp, Color(0xFFA333FF))
                        ) {
                            Icon(Icons.Default.Block, contentDescription = "Ban Enemy", tint = Color(0xFFA333FF), modifier = Modifier.size(16.dp))
                        }
                    } else {
                        Button(
                            onClick = onLockInOwn,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryCyan),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.Black, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(id = R.string.stitches_pick),
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                        Button(
                            onClick = onLockInEnemy,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA333FF)),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(id = R.string.stitches_enemy),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StitchesAlternativeOptionItem(
    champ: ChampData,
    sortState: SortState,
    onSelectOwn: () -> Unit,
    onSelectEnemy: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val imgRes = Utilitys.mapChampNameToPortraitDrawable(champ.ChampName)

    val isBanMode = sortState == SortState.THEIRPOINTS
    val baseScore = if (isBanMode) champ.scoreTheir else champ.scoreOwn

    val scoreColor = when {
        baseScore >= 70 -> PrimaryCyan
        baseScore >= 50 -> Color(0xFFFFD700)
        else -> Color(0xFFE57373)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF141A23), shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF1E2633), shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.Black, shape = RoundedCornerShape(8.dp))
                ) {
                    if (imgRes != null) {
                        Image(
                            painter = painterResource(id = imgRes),
                            contentDescription = champ.localName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = getShortChampName(champ.localName).uppercase(),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Favorite",
                                tint = if (champ.isAFavoriteChamp) Color.Red else Color.Gray,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.stitches_win_rate),
                            color = Color.Gray,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                        StitchesWinRateArrowIndicator(
                            winRateStr = champ.current_winrate
                        )
                    }

                    // ICV Alternative Roles Row for Alternatives
                    StitchesIcvRolesRow(champ = champ)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "$baseScore",
                    color = scoreColor,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 4.dp)
                )
                if (isBanMode) {
                    Button(
                        onClick = onSelectOwn,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2229)),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp),
                        border = BorderStroke(1.dp, PrimaryCyan)
                    ) {
                        Icon(Icons.Default.Block, contentDescription = "Ban Own", tint = PrimaryCyan, modifier = Modifier.size(14.dp))
                    }
                    Button(
                        onClick = onSelectEnemy,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2229)),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp),
                        border = BorderStroke(1.dp, Color(0xFFA333FF))
                    ) {
                        Icon(Icons.Default.Block, contentDescription = "Ban Enemy", tint = Color(0xFFA333FF), modifier = Modifier.size(14.dp))
                    }
                } else {
                    Button(
                        onClick = onSelectOwn,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E2633)),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.stitches_select),
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onSelectEnemy,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFA333FF).copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                        modifier = Modifier.height(26.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.stitches_enemy),
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun StitchesTopHeaderBarPreview() {
    StitchesTopHeaderBar(onBackClick = {}, onRefreshClick = {})
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun StitchesMapTilePreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        StitchesMapTile(mapName = "Cursed Hollow", onClick = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun StitchesStatsSummaryBarPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        StitchesStatsSummaryBar(
            synergyText = "75%",
            counterText = "60%",
            advantageText = "+15%"
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun StitchesBansSummaryBarPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        StitchesBansSummaryBar(
            ownBans = listOf(exampleChampDataSgtHammer),
            enemyBans = listOf(exampleChampDataAbathur),
            onRemoveOwnBan = { _ -> },
            onRemoveEnemyBan = { _ -> }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun StitchesTeamSelectionRowPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        StitchesTeamSelectionRow(
            ownTeamPicks = listOf(exampleChampDataSgtHammer, exampleChampDataAuriel),
            enemyTeamPicks = listOf(exampleChampDataAbathur),
            onRemoveOwnPick = { _ -> },
            onRemoveEnemyPick = { _ -> }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun StitchesWinRateArrowIndicatorPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        StitchesWinRateArrowIndicator(winRateStr = "58.5%")
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun StitchesLinearScoreIndicatorPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        StitchesLinearScoreIndicator(score = 85)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun StitchesTopRecommendationCardPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        StitchesTopRecommendationCard(
            champ = exampleChampDataSgtHammer,
            sortState = SortState.OWNPOINTS,
            ownPicks = emptyList(),
            theirPicks = emptyList(),
            onLockInOwn = {},
            onLockInEnemy = {},
            onToggleFavorite = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun StitchesAlternativeOptionItemPreview() {
    Box(modifier = Modifier.padding(16.dp)) {
        StitchesAlternativeOptionItem(
            champ = exampleChampDataSgtHammer,
            sortState = SortState.OWNPOINTS,
            onSelectOwn = {},
            onSelectEnemy = {},
            onToggleFavorite = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun StitchesDraftingAssistantScreenPreview() {
    StitchesDraftingAssistantScreen()
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14, widthDp = 400, heightDp = 800)
@Composable
private fun NexusLoadingScreenPreview() {
    NexusLoadingScreen()
}
