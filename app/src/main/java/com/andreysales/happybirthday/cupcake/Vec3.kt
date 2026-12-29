package com.andreysales.happybirthday.cupcake

import kotlin.math.abs
import kotlin.math.sqrt

data class Vec3(val x: Float, val y: Float, val z: Float) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)

    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)

    operator fun times(scale: Float) = Vec3(x * scale, y * scale, z * scale)

    fun cross(other: Vec3) = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x,
    )

    fun length() = sqrt(x * x + y * y + z * z)

    fun normalized(fallback: Vec3 = Up): Vec3 {
        val length = length()
        return if (length < 1e-9f) fallback else this * (1f / length)
    }

    fun perpendicular(): Vec3 {
        val reference = if (abs(y) < 0.9f) Up else Vec3(1f, 0f, 0f)
        return cross(reference).normalized()
    }

    companion object {
        val Up = Vec3(0f, 1f, 0f)

        fun rgb(hex: Int) = Vec3(
            (hex shr 16 and 0xFF) / 255f,
            (hex shr 8 and 0xFF) / 255f,
            (hex and 0xFF) / 255f,
        )

        fun lerp(from: Vec3, to: Vec3, amount: Float) = from + (to - from) * amount
    }
}
