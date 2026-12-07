package com.jcdevelopment.hotsdraftadviser.composables.videostream

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jcdevelopment.hotsdraftadviser.dataStore.GameSettingLanguageEnum
import java.net.NetworkInterface
import java.util.Collections
import java.util.Locale

private object OcrTuningColors {
    val Background = Color(0xFF0B1218)
    val PrimaryCyan = Color(0xFF00C8EC)
    val TextPrimary = Color.White
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)

    // Pro Tip Box
    val ProTipBackground = Color(0xFF220C38)
    val ProTipText = Color(0xFFE2E8F0)

    // Stream Preview Box
    val PreviewBackground = Color(0xFF05090C)
    val PreviewBorder = Color(0xFF162F3F)
    val NoStreamIcon = Color(0xFF4A6070)
    val NoStreamText = Color(0xFFCBD5E1)

    // Contrast Slider Container
    val CardBackground = Color(0xFF131F2A)
    val SliderTrackInactive = Color(0xFF263645)

    // Action Buttons
    val LanguageButtonBg = Color(0xFF1E293B)
    val CloseButtonBg = Color(0xFF00C8EC)
    val CloseButtonText = Color(0xFF002535)
}

@Composable
fun AdjustVideoStreamSettingsComposable(
    debugBitmap: Bitmap?,
    isExpanded: Boolean,
    toggleExpanded: () -> Unit,
    contrast: Float,
    onContrastChanged: (Float) -> Unit,
    currentLanguage: GameSettingLanguageEnum,
    onLanguageChanged: (String) -> Unit
) {
    // Position des FABs (Standard: unten rechts)
    val fabSize = 56.dp
    val padding = 16.dp

    // Wir animieren die Größe der Box von FAB-Größe zu Bildschirmgröße
    val animatedSize: Dp by animateDpAsState(
        targetValue = if (isExpanded) LocalConfiguration.current.screenHeightDp.dp else fabSize,
        animationSpec = tween(durationMillis = 200),
        label = "sizeAnimation"
    )

    // Wir animieren die Position der Box von der FAB-Position zur Mitte des Bildschirms
    val animatedOffsetX: Dp by animateDpAsState(
        targetValue = if (isExpanded) 0.dp else (LocalConfiguration.current.screenWidthDp.dp / 2) - (fabSize / 2) - padding,
        animationSpec = tween(durationMillis = 200),
        label = "offsetXAnimation"
    )
    val animatedOffsetY: Dp by animateDpAsState(
        targetValue = if (isExpanded) 0.dp else (LocalConfiguration.current.screenHeightDp.dp / 2) - (fabSize / 2) - padding,
        animationSpec = tween(durationMillis = 200),
        label = "offsetYAnimation"
    )

    if (isExpanded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.BottomEnd // FAB-Standardposition
        ) {
            // Der Container, der seine Größe und Position animiert
            Box(
                modifier = Modifier
                    .offset(x = -animatedOffsetX, y = -animatedOffsetY) // Animiere zur Mitte
                    .size(animatedSize) // Animiere die Größe
                    .clip(RoundedCornerShape(24.dp))
                    .background(OcrTuningColors.Background),
                contentAlignment = Alignment.Center
            ) {
                // Inhalt des Menüs, wird sichtbar, wenn das Menü ausgeklappt ist
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = fadeIn(animationSpec = tween(delayMillis = 150)),
                    exit = fadeOut(animationSpec = tween(durationMillis = 50))
                ) {
                    var sliderContr by remember { mutableFloatStateOf(contrast) }
                    LaunchedEffect(contrast) {
                        sliderContr = contrast
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Title
                        Text(
                            text = "OCR Tuning",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = OcrTuningColors.TextPrimary,
                                fontSize = 28.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        // Device Wi-Fi IP Address with cyan dot
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(OcrTuningColors.PrimaryCyan, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Device Wi-Fi IP Address: ${getDeviceIpAddress()}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = OcrTuningColors.PrimaryCyan,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        // Description paragraph
                        Text(
                            text = "First chose the current in game language then adjust the slider until the hero names are clearly visible. A clean, high-contrast image significantly improves recognition accuracy.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = OcrTuningColors.TextSecondary,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // Pro Tip Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(OcrTuningColors.ProTipBackground)
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Text(
                                    text = "💡",
                                    fontSize = 16.sp,
                                    modifier = Modifier.padding(end = 10.dp)
                                )
                                Text(
                                    text = buildAnnotatedString {
                                        withStyle(
                                            SpanStyle(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        ) {
                                            append("Pro Tip: ")
                                        }
                                        withStyle(
                                            SpanStyle(
                                                color = OcrTuningColors.ProTipText
                                            )
                                        ) {
                                            append("Use two fingers to pinch and zoom into the name labels of the Heroes for fine-tuning.")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 13.sp,
                                        lineHeight = 18.sp
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))

                        // Video Stream Preview Container
                        var scale by remember { mutableFloatStateOf(1f) }
                        var offset by remember { mutableStateOf(Offset.Zero) }
                        val state = rememberTransformableState { zoomChange, offsetChange, _ ->
                            scale = (scale * zoomChange).coerceIn(1f, 5f)
                            if (scale > 1f) {
                                offset += offsetChange
                            } else {
                                offset = Offset.Zero
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16 / 9f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(OcrTuningColors.PreviewBackground)
                                .border(1.dp, OcrTuningColors.PreviewBorder, RoundedCornerShape(16.dp))
                                .transformable(state = state),
                            contentAlignment = Alignment.Center
                        ) {
                            if (debugBitmap != null) {
                                Image(
                                    bitmap = debugBitmap.asImageBitmap(),
                                    contentDescription = "Vorschau",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer(
                                            scaleX = scale,
                                            scaleY = scale,
                                            translationX = offset.x,
                                            translationY = offset.y
                                        )
                                )
                            } else {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VideocamOff,
                                        contentDescription = "No Stream",
                                        tint = OcrTuningColors.NoStreamIcon,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "Currently no stream receiving",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = OcrTuningColors.NoStreamText,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Normal
                                        )
                                    )
                                }
                            }

                            // Overlay HUD Corner Brackets
                            HudCornersOverlay(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                color = OcrTuningColors.PrimaryCyan,
                                strokeWidth = 2.dp,
                                bracketSize = 18.dp
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))

                        // Contrast Slider Box
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(OcrTuningColors.CardBackground)
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = buildAnnotatedString {
                                        append("Contrast: ")
                                        withStyle(
                                            SpanStyle(
                                                color = OcrTuningColors.PrimaryCyan,
                                                fontWeight = FontWeight.Bold
                                            )
                                        ) {
                                            append(String.format(Locale.GERMAN, "%.2f", sliderContr))
                                        }
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                )
                                Text(
                                    text = "0.50 — 2.50",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = OcrTuningColors.TextMuted,
                                        fontSize = 14.sp
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Slider(
                                value = sliderContr,
                                onValueChange = { sliderContr = it },
                                onValueChangeFinished = { onContrastChanged(sliderContr) },
                                valueRange = 0.50f..2.50f,
                                colors = SliderDefaults.colors(
                                    thumbColor = OcrTuningColors.PrimaryCyan,
                                    activeTrackColor = OcrTuningColors.PrimaryCyan,
                                    inactiveTrackColor = OcrTuningColors.SliderTrackInactive
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))

                        // Action Buttons Row
                        var expanded by remember { mutableStateOf(false) }
                        var selectedLanguageCode by remember { mutableStateOf(currentLanguage.displayName) }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Language Selector Button
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(OcrTuningColors.LanguageButtonBg)
                                    .clickable { expanded = !expanded },
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Language options",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = selectedLanguageCode,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 15.sp
                                        )
                                    )
                                }

                                DropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false },
                                    modifier = Modifier.background(OcrTuningColors.CardBackground)
                                ) {
                                    GameSettingLanguageEnum.entries.forEach { language ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = language.displayName,
                                                    color = Color.White
                                                )
                                            },
                                            onClick = {
                                                selectedLanguageCode = language.displayName
                                                expanded = false
                                                onLanguageChanged(language.isoCode)
                                            }
                                        )
                                    }
                                }
                            }

                            // Close Button
                            Button(
                                onClick = { toggleExpanded() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OcrTuningColors.CloseButtonBg,
                                    contentColor = OcrTuningColors.CloseButtonText
                                )
                            ) {
                                Text(
                                    text = "Close",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HudCornersOverlay(
    modifier: Modifier = Modifier,
    color: Color = OcrTuningColors.PrimaryCyan,
    strokeWidth: Dp = 2.dp,
    bracketSize: Dp = 18.dp
) {
    Canvas(modifier = modifier) {
        val stroke = strokeWidth.toPx()
        val len = bracketSize.toPx()
        val w = size.width
        val h = size.height

        // Top-Left ┌
        drawLine(color, Offset(0f, 0f), Offset(len, 0f), strokeWidth = stroke)
        drawLine(color, Offset(0f, 0f), Offset(0f, len), strokeWidth = stroke)

        // Top-Right ┐
        drawLine(color, Offset(w, 0f), Offset(w - len, 0f), strokeWidth = stroke)
        drawLine(color, Offset(w, 0f), Offset(w, len), strokeWidth = stroke)

        // Bottom-Left └
        drawLine(color, Offset(0f, h), Offset(len, h), strokeWidth = stroke)
        drawLine(color, Offset(0f, h), Offset(0f, h - len), strokeWidth = stroke)

        // Bottom-Right ┘
        drawLine(color, Offset(w, h), Offset(w - len, h), strokeWidth = stroke)
        drawLine(color, Offset(w, h), Offset(w, h - len), strokeWidth = stroke)
    }
}

private fun getDeviceIpAddress(): String {
    try {
        val interfaces = NetworkInterface.getNetworkInterfaces()
        for (intf in Collections.list(interfaces)) {
            val addrs = intf.inetAddresses
            for (addr in Collections.list(addrs)) {
                if (!addr.isLoopbackAddress) {
                    val sAddr = addr.hostAddress ?: continue
                    val isIPv4 = sAddr.indexOf(':') < 0
                    if (isIPv4) {
                        if (intf.name.contains("wlan", ignoreCase = true) || intf.name.contains("wifi", ignoreCase = true)) {
                            return sAddr
                        }
                    }
                }
            }
        }
        val interfaces2 = NetworkInterface.getNetworkInterfaces()
        for (intf in Collections.list(interfaces2)) {
            val addrs = intf.inetAddresses
            for (addr in Collections.list(addrs)) {
                if (!addr.isLoopbackAddress) {
                    val sAddr = addr.hostAddress ?: continue
                    if (sAddr.indexOf(':') < 0) {
                        return sAddr
                    }
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return "192.168.2.113"
}

@Preview
@Composable
private fun AdjustVideoStreamSettingsComposablePreview() {
    AdjustVideoStreamSettingsComposable(
        debugBitmap = null,
        toggleExpanded = {},
        isExpanded = true,
        contrast = 1.55f,
        onContrastChanged = {},
        onLanguageChanged = {},
        currentLanguage = GameSettingLanguageEnum.GERMAN
    )
}
