package com.andreysales.happybirthday.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.andreysales.happybirthday.R
import com.andreysales.happybirthday.ui.theme.HappyBirthdayTheme

@Composable
fun BirthdayCard(modifier: Modifier = Modifier) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    var stage by remember { mutableStateOf(Rect.Zero) }
    val stageDescription = stringResource(R.string.cupcake_description)
    val stageModifier = Modifier
        .onGloballyPositioned { stage = it.boundsInRoot() }
        .semantics { contentDescription = stageDescription }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { origin = it.positionInRoot() },
    ) {
        Image(
            painter = painterResource(R.drawable.party_background),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        SparklingCupcake(
            stage = stage.translate(-origin),
            modifier = Modifier.matchParentSize(),
        )
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(16.dp),
        ) {
            if (maxWidth > maxHeight) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Greeting(modifier = Modifier.weight(1f))
                    Box(modifier = stageModifier.weight(1f).fillMaxHeight())
                    Signature(modifier = Modifier.weight(1f).align(Alignment.Bottom))
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Greeting(modifier = Modifier.fillMaxWidth())
                    Box(modifier = stageModifier.weight(1f).fillMaxWidth())
                    Signature(modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun Greeting(modifier: Modifier = Modifier) {
    FestiveText(
        text = stringResource(R.string.happy_birthday_andrey),
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.displayLarge,
        textAlign = TextAlign.Center,
        maxFontSize = 54.sp,
        maxLines = 2,
        modifier = modifier,
    )
}

@Composable
private fun Signature(modifier: Modifier = Modifier) {
    FestiveText(
        text = stringResource(R.string.from_father),
        color = MaterialTheme.colorScheme.secondary,
        style = MaterialTheme.typography.displayLarge,
        textAlign = TextAlign.End,
        maxFontSize = 36.sp,
        maxLines = 1,
        modifier = modifier,
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun BirthdayCardPreview() {
    HappyBirthdayTheme {
        BirthdayCard()
    }
}
