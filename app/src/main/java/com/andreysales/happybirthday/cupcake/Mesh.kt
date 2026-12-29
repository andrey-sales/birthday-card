package com.andreysales.happybirthday.cupcake

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class Mesh(val vertices: FloatArray, val indices: IntArray) {
    companion object {
        const val FLOATS_PER_VERTEX = 11
    }
}

enum class Material(val gloss: Float) {
    CANDY(0.35f),
    CREAM(0.10f),
    CAKE(0f),
    PAPER(0.05f),
    STAND(0.06f),
    WAX(0.45f),
}

class MeshBuilder {
    private var vertices = FloatArray(1 shl 16)
    private var indices = IntArray(1 shl 16)
    private var vertexSize = 0
    private var indexSize = 0

    fun surface(
        columns: Int,
        rows: Int,
        material: Material,
        color: (Float, Float) -> Vec3,
        position: (Float, Float) -> Vec3,
    ) {
        val base = vertexSize / Mesh.FLOATS_PER_VERTEX
        for (row in 0..rows) {
            val v = row / rows.toFloat()
            val lowV = (v - NORMAL_STEP).coerceAtLeast(0f)
            val highV = (v + NORMAL_STEP).coerceAtMost(1f)
            for (column in 0..columns) {
                val u = column / columns.toFloat()
                val lowU = (u - NORMAL_STEP).coerceAtLeast(0f)
                val highU = (u + NORMAL_STEP).coerceAtMost(1f)
                val alongU = position(highU, v) - position(lowU, v)
                val alongV = position(u, highV) - position(u, lowV)
                addVertex(position(u, v), alongV.cross(alongU).normalized(), color(u, v), material)
            }
        }
        val stride = columns + 1
        for (row in 0 until rows) {
            for (column in 0 until columns) {
                val corner = base + row * stride + column
                addTriangle(corner, corner + stride, corner + 1)
                addTriangle(corner + 1, corner + stride, corner + stride + 1)
            }
        }
    }

    fun revolve(
        center: Vec3,
        axis: Vec3,
        columns: Int,
        rows: Int,
        material: Material,
        color: (Float, Float) -> Vec3,
        radius: (Float) -> Float,
        height: (Float) -> Float,
    ) {
        val side = axis.perpendicular()
        val front = side.cross(axis)
        surface(columns, rows, material, color) { u, v ->
            val angle = u * TAU
            center + axis * height(v) + (side * cos(angle) + front * sin(angle)) * radius(v)
        }
    }

    fun build() = Mesh(vertices.copyOf(vertexSize), indices.copyOf(indexSize))

    private fun addVertex(position: Vec3, normal: Vec3, color: Vec3, material: Material) {
        if (vertexSize + Mesh.FLOATS_PER_VERTEX > vertices.size) {
            vertices = vertices.copyOf(vertices.size * 2)
        }
        for (vector in arrayOf(position, normal, color)) {
            vertices[vertexSize++] = vector.x
            vertices[vertexSize++] = vector.y
            vertices[vertexSize++] = vector.z
        }
        vertices[vertexSize++] = material.gloss
        vertices[vertexSize++] = material.ordinal.toFloat()
    }

    private fun addTriangle(first: Int, second: Int, third: Int) {
        if (indexSize + 3 > indices.size) {
            indices = indices.copyOf(indices.size * 2)
        }
        indices[indexSize++] = first
        indices[indexSize++] = second
        indices[indexSize++] = third
    }

    companion object {
        const val TAU = (2 * PI).toFloat()
        private const val NORMAL_STEP = 0.0008f
    }
}
