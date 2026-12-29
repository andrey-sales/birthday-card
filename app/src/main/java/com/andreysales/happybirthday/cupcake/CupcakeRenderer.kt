package com.andreysales.happybirthday.cupcake

import android.content.Context
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.SystemClock
import com.andreysales.happybirthday.R
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.sin
import kotlin.math.tan

class CupcakeRenderer(private val context: Context) : GLSurfaceView.Renderer {
    private var indexCount = 0
    private val tip = Vec3(0f, CupcakeModel.CANDLE_TIP, 0f)
    private val projection = FloatArray(16)
    private val view = FloatArray(16)
    private val viewProjection = FloatArray(16)
    private var eye = Vec3(0f, 0f, 0f)
    private var surfaceWidth = 0
    private var surfaceHeight = 0
    private var stage: Stage? = null
    private var aspect = 1f
    private var seconds = 0f
    private var lastFrame = 0L
    private var cupcakeArray = 0
    private var sparkArray = 0
    private var glowArray = 0
    private lateinit var cupcakeProgram: GlProgram
    private lateinit var sparkProgram: GlProgram
    private lateinit var glowProgram: GlProgram

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        cupcakeProgram = GlProgram(context, R.raw.cupcake_vertex, R.raw.cupcake_fragment)
        sparkProgram = GlProgram(context, R.raw.spark_vertex, R.raw.spark_fragment)
        glowProgram = GlProgram(context, R.raw.glow_vertex, R.raw.glow_fragment)

        val arrays = IntArray(3)
        GLES30.glGenVertexArrays(arrays.size, arrays, 0)
        cupcakeArray = arrays[0]
        sparkArray = arrays[1]
        glowArray = arrays[2]

        GLES30.glClearColor(0f, 0f, 0f, 0f)
        GLES30.glBlendFunc(GLES30.GL_ONE, GLES30.GL_ONE_MINUS_SRC_ALPHA)
        lastFrame = 0L
        indexCount = 0
        CupcakeGeometry.getOrNull()?.let(::uploadGeometry)
    }

    private fun uploadGeometry(geometry: CupcakeGeometry) {
        GLES30.glBindVertexArray(cupcakeArray)
        uploadVertices(geometry.mesh.vertices, 3, 3, 3, 2)
        uploadIndices(geometry.mesh.indices)
        GLES30.glBindVertexArray(sparkArray)
        uploadVertices(geometry.sparks, 2, 4)
        GLES30.glBindVertexArray(0)
        indexCount = geometry.mesh.indices.size
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
        surfaceWidth = width
        surfaceHeight = height
        updateCamera()
    }

    fun setStage(value: Stage) {
        stage = value
        updateCamera()
    }

    private fun updateCamera() {
        if (surfaceWidth == 0 || surfaceHeight == 0) return
        aspect = surfaceWidth / surfaceHeight.toFloat()
        val slope = tan(Math.toRadians(FIELD_OF_VIEW / 2.0)).toFloat()
        val (distance, shiftX, shiftY) = Framing.fit(surfaceWidth, surfaceHeight, stage, slope)
        eye = Vec3(0f, Framing.FOCUS_HEIGHT + distance * 0.32f, distance * 0.947f)
        Matrix.perspectiveM(projection, 0, FIELD_OF_VIEW, aspect, 0.5f, distance + 10f)
        projection[8] = -shiftX
        projection[9] = -shiftY
        Matrix.setLookAtM(view, 0, eye.x, eye.y, eye.z, 0f, Framing.FOCUS_HEIGHT, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(viewProjection, 0, projection, 0, view, 0)
    }

    override fun onDrawFrame(gl: GL10?) {
        advanceClock()
        val flicker = 0.85f + 0.1f * sin(seconds * 31f) + 0.05f * sin(seconds * 73f)
        GLES30.glDepthMask(true)
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        if (indexCount == 0) {
            CupcakeGeometry.getOrNull()?.let(::uploadGeometry)
            return
        }

        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        val ground = Vec3(0f, CupcakeModel.STAND_BOTTOM, 0f)
        drawGlow(ground, 1.75f, 0.62f) { set("uColor", 0f, 0.04f, 0.09f, 0.75f) }

        GLES30.glDisable(GLES30.GL_BLEND)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        cupcakeProgram.use()
        cupcakeProgram.set("uViewProjection", viewProjection)
        cupcakeProgram.set("uEye", eye)
        cupcakeProgram.set("uTip", tip)
        cupcakeProgram.set("uFlicker", flicker)
        GLES30.glBindVertexArray(cupcakeArray)
        GLES30.glDrawElements(GLES30.GL_TRIANGLES, indexCount, GLES30.GL_UNSIGNED_INT, 0)

        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glDepthMask(false)
        drawGlow(tip, 0.75f * flicker, 0.75f * flicker) { set("uColor", 0.95f, 0.6f, 0.2f, 0.6f) }
        sparkProgram.use()
        sparkProgram.set("uViewProjection", viewProjection)
        sparkProgram.set("uTip", tip)
        sparkProgram.set("uTime", seconds)
        sparkProgram.set("uAspect", aspect)
        GLES30.glBindVertexArray(sparkArray)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, CupcakeModel.SPARK_COUNT * CupcakeModel.SPARK_VERTICES)
        GLES30.glBindVertexArray(0)
    }

    private fun drawGlow(center: Vec3, width: Float, height: Float, color: GlProgram.() -> Unit) {
        glowProgram.use()
        glowProgram.set("uViewProjection", viewProjection)
        glowProgram.set("uCenter", center)
        glowProgram.set("uSize", width * projection[5], height * projection[5])
        glowProgram.set("uAspect", aspect)
        glowProgram.color()
        GLES30.glBindVertexArray(glowArray)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)
    }

    private fun advanceClock() {
        val now = SystemClock.elapsedRealtimeNanos()
        if (lastFrame != 0L) {
            val elapsed = ((now - lastFrame) / 1e9f).coerceAtMost(0.1f)
            seconds = (seconds + elapsed) % CLOCK_PERIOD
        }
        lastFrame = now
    }

    private fun uploadVertices(data: FloatArray, vararg sizes: Int) {
        val buffer = ByteBuffer.allocateDirect(data.size * Float.SIZE_BYTES).order(ByteOrder.nativeOrder())
        buffer.asFloatBuffer().put(data)
        bindNewBuffer(GLES30.GL_ARRAY_BUFFER, buffer)
        val stride = sizes.sum() * Float.SIZE_BYTES
        var offset = 0
        sizes.forEachIndexed { index, size ->
            GLES30.glEnableVertexAttribArray(index)
            GLES30.glVertexAttribPointer(index, size, GLES30.GL_FLOAT, false, stride, offset)
            offset += size * Float.SIZE_BYTES
        }
    }

    private fun uploadIndices(data: IntArray) {
        val buffer = ByteBuffer.allocateDirect(data.size * Int.SIZE_BYTES).order(ByteOrder.nativeOrder())
        buffer.asIntBuffer().put(data)
        bindNewBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, buffer)
    }

    private fun bindNewBuffer(target: Int, data: ByteBuffer) {
        val buffers = IntArray(1)
        GLES30.glGenBuffers(1, buffers, 0)
        GLES30.glBindBuffer(target, buffers[0])
        GLES30.glBufferData(target, data.capacity(), data, GLES30.GL_STATIC_DRAW)
    }

    private companion object {
        const val FIELD_OF_VIEW = 32f
        const val CLOCK_PERIOD = 600f
    }
}
