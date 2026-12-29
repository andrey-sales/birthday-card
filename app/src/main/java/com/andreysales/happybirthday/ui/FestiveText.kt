package com.andreysales.happybirthday.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val OutlineWidth = 9.dp

private fun roundStroke(width: Float) = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)

@Composable
fun FestiveText(
    text: String,
    color: Color,
    style: TextStyle,
    textAlign: TextAlign,
    maxFontSize: TextUnit,
    maxLines: Int,
    modifier: Modifier = Modifier,
) {
    val outline = with(LocalDensity.current) { roundStroke(OutlineWidth.toPx()) }
    val autoSize = TextAutoSize.StepBased(minFontSize = 18.sp, maxFontSize = maxFontSize, stepSize = 1.sp)
    val aligned = style.copy(textAlign = textAlign)

    Box(modifier = modifier) {
        BasicText(
            text = text,
            modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
            style = aligned.copy(color = Color.White, drawStyle = outline),
            maxLines = maxLines,
            autoSize = autoSize,
        )
        BasicText(
            text = text,
            modifier = Modifier.fillMaxWidth(),
            style = aligned.copy(color = color),
            maxLines = maxLines,
            autoSize = autoSize,
        )
    }
}
