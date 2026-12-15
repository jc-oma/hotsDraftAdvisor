package com.jcdevelopment.hotsdraftadviser.composables.segmentedButton

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jcdevelopment.hotsdraftadviser.R
import com.jcdevelopment.hotsdraftadviser.SortState
import com.jcdevelopment.hotsdraftadviser.ui.theme.PrimaryCyan

@Composable
fun AutoSizeText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign = TextAlign.Center,
    maxLines: Int = 1,
    minFontSize: TextUnit = 8.sp,
    maxFontSize: TextUnit = 13.sp,
    style: TextStyle = MaterialTheme.typography.bodySmall
) {
    var scaledFontSize by remember(text, maxFontSize) { mutableStateOf(maxFontSize) }
    var readyToDraw by remember(text, maxFontSize) { mutableStateOf(false) }

    Text(
        text = text,
        modifier = modifier.drawWithContent {
            if (readyToDraw) {
                drawContent()
            }
        },
        color = color,
        fontWeight = fontWeight,
        textAlign = textAlign,
        maxLines = maxLines,
        softWrap = false,
        overflow = TextOverflow.Clip,
        style = style.copy(fontSize = scaledFontSize),
        onTextLayout = { textLayoutResult ->
            if (textLayoutResult.didOverflowWidth || textLayoutResult.didOverflowHeight) {
                if (scaledFontSize > minFontSize) {
                    scaledFontSize = (scaledFontSize.value - 0.5f).coerceAtLeast(minFontSize.value).sp
                } else {
                    readyToDraw = true
                }
            } else {
                readyToDraw = true
            }
        }
    )
}

@Composable
fun StitchesSegmentedButtonToOrderChamplistComposable(
    modifier: Modifier = Modifier,
    setSortState: (SortState) -> Unit,
    sortState: SortState,
    onButtonClick: () -> Unit
) {
    val sortOptions = listOf(SortState.OWNPOINTS, SortState.THEIRPOINTS)
    val labels = listOf(
        stringResource(R.string.segment_button_best_pick),
        stringResource(R.string.segment_button_best_ban)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentWidth(Alignment.CenterHorizontally)
            .widthIn(max = 440.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(32.dp),
                ambientColor = PrimaryCyan.copy(alpha = 0.3f),
                spotColor = Color.Black.copy(alpha = 0.6f)
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF222838).copy(alpha = 0.88f),
                        Color(0xFF121622).copy(alpha = 0.95f)
                    )
                ),
                shape = RoundedCornerShape(32.dp)
            )
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.4f),
                            Color.Transparent,
                            PrimaryCyan.copy(alpha = 0.65f)
                        )
                    )
                ),
                shape = RoundedCornerShape(32.dp)
            )
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            for ((i, state) in sortOptions.withIndex()) {
                val labelText = labels[i]
                val isSelected = state == sortState
                SegmentedButton(
                    modifier = Modifier.heightIn(min = 44.dp),
                    shape = when (i) {
                        0 -> RoundedCornerShape(topStart = 26.dp, bottomStart = 26.dp, topEnd = 12.dp, bottomEnd = 12.dp)
                        else -> RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp, topEnd = 26.dp, bottomEnd = 26.dp)
                    },
                    icon = {},
                    onClick = {
                        setSortState(state)
                        onButtonClick()
                    },
                    selected = isSelected,
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = PrimaryCyan,
                        activeContentColor = Color.Black,
                        inactiveContainerColor = Color.Transparent,
                        inactiveContentColor = Color(0xFF9EA4B0),
                        activeBorderColor = Color.Transparent,
                        inactiveBorderColor = Color.Transparent
                    ),
                    label = {
                        AutoSizeText(
                            text = labelText,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B0E14)
@Composable
private fun SegmentedPreview() {
    StitchesSegmentedButtonToOrderChamplistComposable(
        setSortState = {},
        sortState = SortState.OWNPOINTS,
        onButtonClick = {}
    )
}
