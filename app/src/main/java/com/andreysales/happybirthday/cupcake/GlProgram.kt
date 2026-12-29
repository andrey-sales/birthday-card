package com.andreysales.happybirthday.cupcake

import android.content.Context
import android.opengl.GLES30
import androidx.annotation.RawRes

class GlProgram(context: Context, @RawRes vertexShader: Int, @RawRes fragmentShader: Int) {
    private val id = GLES30.glCreateProgram()
    private val locations = mutableMapOf<String, Int>()

    init {
        val shaders = listOf(
            compile(context, GLES30.GL_VERTEX_SHADER, vertexShader),
            compile(context, GLES30.GL_FRAGMENT_SHADER, fragmentShader),
        )
        shaders.forEach { GLES30.glAttachShader(id, it) }
        GLES30.glLinkProgram(id)
        val status = IntArray(1)
        GLES30.glGetProgramiv(id, GLES30.GL_LINK_STATUS, status, 0)
        check(status[0] == GLES30.GL_TRUE) { GLES30.glGetProgramInfoLog(id) }
        shaders.forEach(GLES30::glDeleteShader)
    }

    fun use() = GLES30.glUseProgram(id)

    fun set(name: String, value: Float) = GLES30.glUniform1f(location(name), value)

    fun set(name: String, x: Float, y: Float) = GLES30.glUniform2f(location(name), x, y)

    fun set(name: String, value: Vec3) = GLES30.glUniform3f(location(name), value.x, value.y, value.z)

    fun set(name: String, x: Float, y: Float, z: Float, w: Float) = GLES30.glUniform4f(location(name), x, y, z, w)

    fun set(name: String, matrix: FloatArray) = GLES30.glUniformMatrix4fv(location(name), 1, false, matrix, 0)

    private fun location(name: String) = locations.getOrPut(name) { GLES30.glGetUniformLocation(id, name) }

    private fun compile(context: Context, type: Int, @RawRes resource: Int): Int {
        val source = context.resources.openRawResource(resource).bufferedReader().use { it.readText() }
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, source)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        check(status[0] == GLES30.GL_TRUE) { GLES30.glGetShaderInfoLog(shader) }
        return shader
    }
}
