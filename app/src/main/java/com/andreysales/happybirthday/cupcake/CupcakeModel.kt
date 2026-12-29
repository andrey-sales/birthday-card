package com.andreysales.happybirthday.cupcake

import com.andreysales.happybirthday.cupcake.MeshBuilder.Companion.TAU
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

object CupcakeModel {
    const val BASE_HEIGHT = -1.1f
    const val STAND_BOTTOM = -1.85f
    const val CANDLE_TIP = 1.86f
    const val SPARK_COUNT = 640
    const val SPARK_FLOATS_PER_VERTEX = 6
    const val SPARK_VERTICES = 6

    private const val WRAPPER_TOP = 0.02f
    private const val PLEATS = 36
    private const val FOLDS = 7
    private const val FOLD_TWIST = 2.5f
    private const val SPRINKLE_COUNT = 64
    private const val SPRINKLE_SPACING = 0.15f
    private const val STAND_HALF_SIZE = 0.95f
    private const val STAND_BEVEL = 0.025f
    private const val STAND_YAW = 0.48f
    private const val CANDLE_BASE = 0.95f
    private const val CANDLE_RADIUS = 0.055f

    private val paperColor = Vec3.rgb(0xFFF6F0)
    private val bakedColor = Vec3.rgb(0xF2B65A)
    private val cakeColor = Vec3.rgb(0xF3BE6C)
    private val frostingColor = Vec3.rgb(0xFFF4DF)
    private val frostingShade = Vec3.rgb(0xDDAE70)
    private val goldColor = Vec3.rgb(0xF5B921)
    private val creamColor = Vec3.rgb(0xFFF6E0)
    private val nozzleColor = Vec3.rgb(0x6B4A2A)
    private val standColor = Vec3.rgb(0xF4629C)
    private val sprinkleColors = listOf(
        0xF255B5,
        0xF26A1B,
        0xFFDD10,
        0x1E86D8,
        0xE8402A,
        0xA5C61C,
        0xFFF9EC,
    ).map(Vec3::rgb)

    private val frostingProfile = listOf(
        0.60f to 0.12f,
        0.80f to 0.15f,
        0.86f to 0.30f,
        0.80f to 0.48f,
        0.67f to 0.65f,
        0.50f to 0.81f,
        0.31f to 0.96f,
        0.15f to 1.12f,
        0.05f to 1.28f,
    )

    fun build(): Mesh = MeshBuilder().apply {
        addStand()
        addWrapper()
        addCake()
        addFrosting()
        addSprinkles()
        addCandle()
    }.build()

    fun buildSparks(): FloatArray {
        val random = Random(11)
        val corners = floatArrayOf(-1f, 0f, 1f, 0f, -1f, 1f, 1f, 0f, 1f, 1f, -1f, 1f)
        val data = FloatArray(SPARK_COUNT * SPARK_VERTICES * SPARK_FLOATS_PER_VERTEX)
        var offset = 0
        repeat(SPARK_COUNT) {
            val seed = FloatArray(4) { random.nextFloat() }
            for (vertex in 0 until SPARK_VERTICES) {
                data[offset++] = corners[vertex * 2]
                data[offset++] = corners[vertex * 2 + 1]
                seed.copyInto(data, offset)
                offset += seed.size
            }
        }
        return data
    }

    private fun wrapperRadius(v: Float) = 0.62f + 0.27f * v

    private fun MeshBuilder.addWrapper() {
        surface(
            columns = PLEATS * 12,
            rows = 36,
            material = Material.PAPER,
            color = { u, v ->
                val contact = (0.5f - 0.5f * cos(u * TAU * PLEATS)).pow(1.3f)
                val fade = 1f - ((v - 0.55f) / 0.4f).coerceIn(0f, 1f)
                val base = ((0.12f - v) / 0.12f).coerceIn(0f, 1f)
                val visible = ((0.30f + 0.62f * contact) * fade + 0.3f * base).coerceIn(0f, 1f)
                Vec3.lerp(paperColor, bakedColor, visible)
            },
        ) { u, v ->
            val angle = u * TAU
            val pleat = cos(angle * PLEATS)
            val flare = 0.012f + 0.02f * v
            val radius = wrapperRadius(v) + flare * pleat
            val top = WRAPPER_TOP + 0.025f * pleat + 0.012f * sin(angle * 5f)
            Vec3(cos(angle) * radius, BASE_HEIGHT + (top - BASE_HEIGHT) * v, sin(angle) * radius)
        }
    }

    private fun MeshBuilder.addCake() {
        revolve(
            center = Vec3(0f, 0f, 0f),
            axis = Vec3.Up,
            columns = 72,
            rows = 16,
            material = Material.CAKE,
            color = { _, _ -> cakeColor },
            radius = { v -> 0.815f * sqrt(1f - v * v * 0.98f) },
            height = { v -> -0.06f + 0.36f * v },
        )
    }

    private fun profile(v: Float): Pair<Float, Float> {
        val scaled = v * (frostingProfile.size - 1)
        val index = scaled.toInt().coerceAtMost(frostingProfile.size - 2)
        val t = scaled - index
        val points = (index - 1..index + 2).map { frostingProfile[it.coerceIn(frostingProfile.indices)] }
        fun blend(a: Float, b: Float, c: Float, d: Float) =
            0.5f * (2f * b + (c - a) * t + (2f * a - 5f * b + 4f * c - d) * t * t + (3f * b - a - 3f * c + d) * t * t * t)
        val (a, b, c, d) = points
        return blend(a.first, b.first, c.first, d.first) to blend(a.second, b.second, c.second, d.second)
    }

    private fun foldHeight(u: Float): Float {
        val position = u * FOLDS
        val local = position - floor(position)
        return sin(PI.toFloat() * local.pow(1.45f)).coerceAtLeast(0f).pow(0.62f)
    }

    private fun frosting(u: Float, v: Float): Vec3 {
        val (radius, height) = profile(v)
        val fold = foldHeight(u)
        val variation = 1f + 0.16f * sin(floor(u * FOLDS) * 2.4f)
        val depth = (radius * 0.38f).coerceAtMost(0.2f)
        val angle = u * TAU + FOLD_TWIST * (1f - v).pow(1.5f) - 0.07f * fold
        val distance = radius - depth * 0.62f + depth * variation * fold
        val wave = 0.010f * sin(angle * 5f + v * 17f) + 0.007f * sin(angle * 11f - v * 29f)
        val lift = 0.05f * (fold - 0.5f) * (1f - v)
        return Vec3(cos(angle) * (distance + wave * radius), height + lift, sin(angle) * (distance + wave * radius))
    }

    private fun MeshBuilder.addFrosting() {
        surface(
            columns = FOLDS * 56,
            rows = 120,
            material = Material.CREAM,
            color = { u, v ->
                val exposure = foldHeight(u).pow(0.8f) * (0.55f + 0.45f * (v / 0.2f).coerceAtMost(1f))
                Vec3.lerp(frostingShade, frostingColor, (0.04f + exposure).coerceAtMost(1f))
            },
            position = ::frosting,
        )
    }

    private fun MeshBuilder.addSprinkles() {
        val random = Random(23)
        val placed = mutableListOf<Vec3>()
        var attempts = 0
        while (placed.size < SPRINKLE_COUNT && attempts++ < 4000) {
            val fold = random.nextInt(FOLDS)
            val u = (fold + 0.38f + 0.4f * random.nextFloat()) / FOLDS
            val v = 0.2f + 0.62f * random.nextFloat()
            val point = frosting(u, v)
            if (placed.any { (it - point).length() < SPRINKLE_SPACING }) continue
            val along = (frosting(u, v + 0.02f) - frosting(u, v - 0.02f)).normalized()
            val across = frosting(u + 0.004f, v) - frosting(u - 0.004f, v)
            val normal = along.cross(across).normalized()
            val side = normal.cross(along)
            val spin = (random.nextFloat() - 0.5f) * 2.2f
            val color = sprinkleColors[placed.size % sprinkleColors.size]
            placed += point
            revolve(
                center = point + normal * 0.016f,
                axis = (along * cos(spin) + side * sin(spin)).normalized(),
                columns = 14,
                rows = 16,
                material = Material.CANDY,
                color = { _, _ -> color },
                radius = { v2 -> 0.026f * (1f - abs(2f * v2 - 1f).pow(7)).coerceAtLeast(0f).pow(0.5f) },
                height = { v2 -> 0.18f * (v2 - 0.5f) },
            )
        }
    }

    private fun MeshBuilder.addStand() {
        val front = Vec3(-sin(STAND_YAW), 0f, cos(STAND_YAW))
        val right = Vec3(cos(STAND_YAW), 0f, sin(STAND_YAW))
        val halfHeight = (BASE_HEIGHT - STAND_BOTTOM) / 2f
        val halfSizes = listOf(right to STAND_HALF_SIZE, Vec3.Up to halfHeight, front to STAND_HALF_SIZE)
        val center = Vec3.Up * (BASE_HEIGHT - halfHeight)
        for (axis in halfSizes.indices) {
            val (vertical, verticalSize) = halfSizes[(axis + 1) % 3]
            for (direction in listOf(1f, -1f)) {
                val normal = halfSizes[axis].first * direction
                val horizontal = normal.cross(vertical)
                val horizontalSize = halfSizes[(axis + 2) % 3].second
                surface(
                    columns = 30,
                    rows = 30,
                    material = Material.STAND,
                    color = { _, _ -> standColor },
                ) { u, v ->
                    val (flatU, bevelU) = bevel(u, horizontalSize)
                    val (flatV, bevelV) = bevel(v, verticalSize)
                    val corner = (normal + horizontal * bevelU + vertical * bevelV).normalized() * STAND_BEVEL
                    center + normal * (halfSizes[axis].second - STAND_BEVEL) +
                        horizontal * flatU + vertical * flatV + corner
                }
            }
        }
    }

    private fun bevel(position: Float, halfSize: Float): Pair<Float, Float> {
        val inner = halfSize - STAND_BEVEL
        val flat = ((position - 0.2f) / 0.6f).coerceIn(0f, 1f) * 2f - 1f
        val curve = when {
            position < 0.2f -> position / 0.2f - 1f
            position > 0.8f -> (position - 0.8f) / 0.2f
            else -> 0f
        }
        return flat * inner to curve
    }

    private fun MeshBuilder.addCandle() {
        val shoulder = CANDLE_TIP - 0.09f
        revolve(
            center = Vec3(0f, 0f, 0f),
            axis = Vec3.Up,
            columns = 72,
            rows = 160,
            material = Material.WAX,
            color = { u, v ->
                val stripe = sin((u * 2f + v * 7f) * TAU)
                Vec3.lerp(goldColor, creamColor, (0.5f + stripe * 4f).coerceIn(0f, 1f))
            },
            radius = { CANDLE_RADIUS },
            height = { v -> CANDLE_BASE + (shoulder - CANDLE_BASE) * v },
        )
        revolve(
            center = Vec3(0f, shoulder, 0f),
            axis = Vec3.Up,
            columns = 36,
            rows = 10,
            material = Material.WAX,
            color = { _, v -> Vec3.lerp(goldColor, nozzleColor, v) },
            radius = { v -> CANDLE_RADIUS * (1.12f - 0.65f * v) },
            height = { v -> (CANDLE_TIP - shoulder) * v },
        )
    }
}
