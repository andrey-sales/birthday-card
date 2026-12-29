package com.andreysales.happybirthday.cupcake

import java.util.concurrent.FutureTask
import kotlin.concurrent.thread

class CupcakeGeometry private constructor(val mesh: Mesh, val sparks: FloatArray) {
    companion object {
        private val task = FutureTask {
            CupcakeGeometry(CupcakeModel.build(), CupcakeModel.buildSparks())
        }.also { thread(name = "cupcake-geometry", block = it::run) }

        fun getOrNull(): CupcakeGeometry? = if (task.isDone) task.get() else null
    }
}
