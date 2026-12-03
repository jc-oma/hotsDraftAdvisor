package com.jcdevelopment.hotsdraftadviser.composables.segmentedButton

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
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
    setSortState: (SortState) -> Unit,
    sortState: SortState,
    onButtonClick: () -> Unit
) {
    var selectedIndex by remember { mutableIntStateOf(sortState.ordinal) }
    val labels = listOf(
        stringResource(R.string.segment_button_best_pick),
        stringResource(R.string.segment_button_best_ban),
        stringResource(R.string.segment_button_name)
    )

    SingleChoiceSegmentedButtonRow(
        modifier = Modifier.fillMaxWidth()
    ) {
        for ((i, state) in SortState.entries.withIndex()) {
            val labelText = labels[i]
            val isSelected = i == selectedIndex
            SegmentedButton(
                modifier = Modifier.heightIn(min = 40.dp),
                shape = when (i) {
                    0 -> RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 2.dp, bottomEnd = 2.dp)
                    SortState.entries.size - 1 -> RoundedCornerShape(topStart = 2.dp, bottomStart = 2.dp, topEnd = 4.dp, bottomEnd = 4.dp)
                    else -> RoundedCornerShape(2.dp)
                },
                icon = {},
                onClick = {
                    selectedIndex = i
                    setSortState(state)
                    onButtonClick()
                },
                selected = isSelected,
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = PrimaryCyan,
                    activeContentColor = Color.Black,
                    inactiveContainerColor = Color(0xFF1E2229),
                    inactiveContentColor = Color.Gray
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

@Preview
@Composable
private fun SegmentedPreview() {
    StitchesSegmentedButtonToOrderChamplistComposable(
        setSortState = {},
        sortState = SortState.OWNPOINTS,
        onButtonClick = {}
    )
}
