package com.andreysales.happybirthday.cupcake

import android.content.Context
import android.graphics.PixelFormat
import android.opengl.GLSurfaceView
import javax.microedition.khronos.egl.EGL10
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.egl.EGLDisplay

class CupcakeView(context: Context) : GLSurfaceView(context) {
    private val renderer = CupcakeRenderer(context.applicationContext)
    private var stage: Stage? = null

    init {
        setEGLContextClientVersion(3)
        setEGLConfigChooser(TranslucentConfigChooser)
        holder.setFormat(PixelFormat.TRANSLUCENT)
        setZOrderOnTop(true)
        preserveEGLContextOnPause = true
        setRenderer(renderer)
    }

    fun setStage(left: Float, top: Float, right: Float, bottom: Float) {
        val value = Stage(left, top, right, bottom)
        if (value == stage) return
        stage = value
        queueEvent { renderer.setStage(value) }
    }
}

private object TranslucentConfigChooser : GLSurfaceView.EGLConfigChooser {
    private const val OPENGL_ES3_BIT = 0x40

    override fun chooseConfig(egl: EGL10, display: EGLDisplay): EGLConfig =
        listOf(4, 2, 0).firstNotNullOfOrNull { samples -> findConfig(egl, display, samples) }
            ?: error("No translucent OpenGL ES 3 configuration available")

    private fun findConfig(egl: EGL10, display: EGLDisplay, samples: Int): EGLConfig? {
        val attributes = intArrayOf(
            EGL10.EGL_RENDERABLE_TYPE, OPENGL_ES3_BIT,
            EGL10.EGL_RED_SIZE, 8,
            EGL10.EGL_GREEN_SIZE, 8,
            EGL10.EGL_BLUE_SIZE, 8,
            EGL10.EGL_ALPHA_SIZE, 8,
            EGL10.EGL_DEPTH_SIZE, 16,
            EGL10.EGL_SAMPLE_BUFFERS, if (samples > 0) 1 else 0,
            EGL10.EGL_SAMPLES, samples,
            EGL10.EGL_NONE,
        )
        val configs = arrayOfNulls<EGLConfig>(32)
        val count = IntArray(1)
        if (!egl.eglChooseConfig(display, attributes, configs, configs.size, count)) return null
        return configs.take(count[0]).filterNotNull().firstOrNull { config ->
            listOf(EGL10.EGL_RED_SIZE, EGL10.EGL_ALPHA_SIZE).all { channel ->
                val value = IntArray(1)
                egl.eglGetConfigAttrib(display, config, channel, value) && value[0] == 8
            }
        }
    }
}
