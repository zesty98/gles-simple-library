package com.gomdev.gles

import android.opengl.Matrix
import android.util.Log

private const val TAG = GLESConfig.TAG + "_GLESSpatial"

abstract class GLESSpatial(val name: String? = null) {
    var isVisible = true
        protected set

    var parent: GLESSpatial? = null

    val worldTransform = GLESTransform(this)
    val transform = GLESTransform(this)

    private var dirty = true

    protected val isUpdateNeeded: Boolean
        get() = dirty

    abstract fun update(applicationTime: Double, parentHasChanged: Boolean)

    abstract fun draw(renderer: GLESRenderer)

    fun updateWorldData(applicationTime: Double) {
        if (!dirty) {
            return
        }

        val parent = parent
        if (parent != null) {
            val tempMatrix = GLESMatrixPool.getMatrix()

            Matrix.multiplyMM(tempMatrix, 0, parent.worldTransform.matrix, 0, transform.matrix, 0)
            worldTransform.matrix = tempMatrix

            GLESMatrixPool.releaseMatrix(tempMatrix)
        } else {
            worldTransform.matrix = transform.matrix
        }

        dirty = false
    }

    fun needToUpdate() {
        dirty = true
    }

    fun show() {
        isVisible = true
    }

    fun hide() {
        isVisible = false
    }

    open fun dump() {
        Log.d(TAG, "GLESSpatial($name)")
    }
}
