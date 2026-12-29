package com.andreysales.happybirthday.cupcake

import kotlin.math.max

data class Stage(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width get() = right - left
    val height get() = bottom - top
}

data class Framing(val distance: Float, val shiftX: Float, val shiftY: Float) {
    companion object {
        const val FOCUS_HEIGHT = 0.38f
        const val HALF_WIDTH = 1.3f
        const val HALF_HEIGHT = 2.68f

        fun fit(surfaceWidth: Int, surfaceHeight: Int, stage: Stage?, slope: Float): Framing {
            val target = stage?.takeIf { it.width > 0f && it.height > 0f }
                ?: Stage(0f, 0f, surfaceWidth.toFloat(), surfaceHeight.toFloat())
            val unitsPerPixel = max(2f * HALF_WIDTH / target.width, 2f * HALF_HEIGHT / target.height)
            return Framing(
                distance = unitsPerPixel * surfaceHeight / (2f * slope),
                shiftX = (target.left + target.right) / surfaceWidth - 1f,
                shiftY = 1f - (target.top + target.bottom) / surfaceHeight,
            )
        }
    }
}
