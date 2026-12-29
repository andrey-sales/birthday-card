package com.andreysales.happybirthday.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.andreysales.happybirthday.R
import com.andreysales.happybirthday.ui.theme.HappyBirthdayTheme

@Composable
fun BirthdayCard(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.androidparty),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(16.dp),
        ) {
            Text(
                text = stringResource(R.string.happy_birthday_andrey),
                modifier = Modifier.align(Alignment.TopStart),
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.displaySmall,
            )
            Text(
                text = stringResource(R.string.from_father),
                modifier = Modifier.align(Alignment.BottomEnd),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.End,
                style = MaterialTheme.typography.displaySmall,
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun BirthdayCardPreview() {
    HappyBirthdayTheme {
        BirthdayCard()
    }
}
