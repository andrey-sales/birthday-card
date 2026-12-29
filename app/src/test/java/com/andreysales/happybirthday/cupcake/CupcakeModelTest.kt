package com.andreysales.happybirthday.cupcake

import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CupcakeModelTest {
    private val mesh = CupcakeModel.build()
    private val vertexCount = mesh.vertices.size / Mesh.FLOATS_PER_VERTEX

    @Test
    fun indicesReferenceExistingVertices() {
        assertEquals(0, mesh.indices.size % 3)
        assertTrue(mesh.indices.all { it in 0 until vertexCount })
    }

    @Test
    fun verticesAreFiniteWithUnitNormals() {
        assertTrue(mesh.vertices.all(Float::isFinite))
        for (vertex in 0 until vertexCount) {
            val offset = vertex * Mesh.FLOATS_PER_VERTEX + 3
            val (x, y, z) = mesh.vertices.slice(offset until offset + 3)
            assertEquals(1f, sqrt(x * x + y * y + z * z), 0.001f)
        }
    }

    @Test
    fun candleIsTheHighestPoint() {
        val highest = (0 until vertexCount).maxOf { mesh.vertices[it * Mesh.FLOATS_PER_VERTEX + 1] }
        assertEquals(CupcakeModel.CANDLE_TIP, highest, 0.001f)
    }
}
