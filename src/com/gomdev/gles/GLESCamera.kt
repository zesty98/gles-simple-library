package com.gomdev.gles

import android.opengl.Matrix
import android.util.Log

private const val TAG = GLESConfig.TAG + "_GLESCamera"
private const val DEBUG = GLESConfig.DEBUG

class GLESCamera {
    // Both are null after destroy().
    private var pMatrix: FloatArray? = FloatArray(16)
    private var vMatrix: FloatArray? = FloatArray(16)

    var viewport: GLESRect? = null

    val projectionMatrix: FloatArray?
        get() {
            if (pMatrix == null) {
                Log.e(TAG, "getProjectionMatrix() mPMatrix is null.")
            }
            return pMatrix
        }

    val viewMatrix: FloatArray?
        get() {
            if (vMatrix == null) {
                Log.e(TAG, "getViewMatrix() mVMatrix is null.")
            }
            return vMatrix
        }

    // projection * view, in a new array each time; null after destroy().
    val pvMatrix: FloatArray?
        get() {
            val p = pMatrix ?: return null
            val v = vMatrix ?: return null
            val vpMatrix = FloatArray(16)
            Matrix.multiplyMM(vpMatrix, 0, p, 0, v, 0)
            return vpMatrix
        }

    fun destroy() {
        pMatrix = null
        vMatrix = null
    }

    fun setFrustum(fovy: Float, aspect: Float, near: Float, far: Float) {
        val matrix = FloatArray(16)
        pMatrix = matrix
        Matrix.perspectiveM(matrix, 0, fovy, aspect, near, far)
    }

    fun setFrustum(left: Float, right: Float, bottom: Float, top: Float, near: Float, far: Float) {
        Matrix.frustumM(pMatrix!!, 0, left, right, bottom, top, near, far)
    }

    fun setOrtho(left: Float, right: Float, bottom: Float, top: Float, near: Float, far: Float) {
        Matrix.orthoM(pMatrix!!, 0, left, right, bottom, top, near, far)
    }

    fun setLookAt(
        eyeX: Float, eyeY: Float, eyeZ: Float,
        centerX: Float, centerY: Float, centerZ: Float,
        upX: Float, upY: Float, upZ: Float
    ) {
        Matrix.setLookAtM(vMatrix!!, 0, eyeX, eyeY, eyeZ, centerX, centerY, centerZ, upX, upY, upZ)
    }

    fun dump(str: String) {
        if (!DEBUG) {
            return
        }

        Log.d(TAG, "$str mPMatrix : ")
        dumpMatrix(pMatrix!!)

        Log.d(TAG, "$str mVMatrix : ")
        dumpMatrix(vMatrix!!)
    }

    private fun dumpMatrix(m: FloatArray) {
        for (i in m.indices step 4) {
            Log.d(TAG, "\t [ ${m[i]}, ${m[i + 1]}, ${m[i + 2]}, ${m[i + 3]} ]")
        }
    }
}
