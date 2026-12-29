package com.andreysales.happybirthday.cupcake

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FramingTest {
    private val slope = 0.2867f

    @Test
    fun centersOnStage() {
        val framing = Framing.fit(1000, 2000, Stage(100f, 200f, 500f, 1000f), slope)
        assertEquals(-0.4f, framing.shiftX, 0.0001f)
        assertEquals(0.4f, framing.shiftY, 0.0001f)
    }

    @Test
    fun contentFitsInsideStage() {
        val stages = listOf(Stage(32f, 200f, 790f, 1500f), Stage(600f, 32f, 1180f, 780f), Stage(0f, 0f, 300f, 300f))
        for (stage in stages) {
            val height = 2000
            val pixelsPerUnit = height / (2f * slope * Framing.fit(1800, height, stage, slope).distance)
            assertTrue(2f * Framing.HALF_WIDTH * pixelsPerUnit <= stage.width + 0.01f)
            assertTrue(2f * Framing.HALF_HEIGHT * pixelsPerUnit <= stage.height + 0.01f)
        }
    }

    @Test
    fun usesWholeSurfaceWithoutStage() {
        val framing = Framing.fit(1000, 2000, null, slope)
        assertEquals(0f, framing.shiftX, 0.0001f)
        assertEquals(0f, framing.shiftY, 0.0001f)
    }
}
