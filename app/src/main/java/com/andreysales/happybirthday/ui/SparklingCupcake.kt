package com.andreysales.happybirthday.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.andreysales.happybirthday.cupcake.CupcakeView

@Composable
fun SparklingCupcake(stage: Rect, modifier: Modifier = Modifier) {
    if (LocalInspectionMode.current) return

    val context = LocalContext.current
    val cupcakeView = remember(context) { CupcakeView(context) }

    LifecycleResumeEffect(cupcakeView) {
        cupcakeView.onResume()
        onPauseOrDispose { cupcakeView.onPause() }
    }

    AndroidView(
        factory = { cupcakeView },
        modifier = modifier,
        update = { it.setStage(stage.left, stage.top, stage.right, stage.bottom) },
    )
}
