package com.gomdev.gles

import android.opengl.Matrix
import android.util.Log

private const val TAG = GLESConfig.TAG + "_GLESTransform"
private const val DEBUG = GLESConfig.DEBUG

class GLESTransform(val owner: GLESSpatial? = null) {
    val translate = GLESVector3(0f, 0f, 0f)
    val preTranslate = GLESVector3(0f, 0f, 0f)
    private var scale = 1f
    private val rotate = GLESVector3(0f, 0f, 0f)

    private val mMatrix = FloatArray(16)

    var isSetPreTranslate = false
        private set
    var isSetTranslate = false
        private set
    var isSetScale = false
        private set
    var isSetRotate = false
        private set

    private var needToUpdate = false

    init {
        setIdentity()
    }

    fun destroy() {
    }

    // Resets every component and the matrix to identity. Leaves needToUpdate as is.
    fun setIdentity() {
        isSetTranslate = false
        translate.set(0f, 0f, 0f)

        isSetPreTranslate = false
        preTranslate.set(0f, 0f, 0f)

        isSetScale = false
        scale = 1f

        isSetRotate = false
        rotate.set(0f, 0f, 0f)

        Matrix.setIdentityM(mMatrix, 0)
    }

    fun setTranslate(x: Float, y: Float, z: Float) {
        translate.set(x, y, z)
        isSetTranslate = true
        needToUpdate = true
    }

    fun translate(x: Float, y: Float, z: Float) {
        translate.x += x
        translate.y += y
        translate.z += z

        isSetTranslate = true
        needToUpdate = true
    }

    fun setPreTranslate(x: Float, y: Float, z: Float) {
        preTranslate.set(x, y, z)

        isSetPreTranslate = true
        needToUpdate = true
    }

    fun preTranslate(x: Float, y: Float, z: Float) {
        preTranslate.x += x
        preTranslate.y += y
        preTranslate.z += z

        isSetPreTranslate = true
        needToUpdate = true
    }

    // Only one axis at a time: the first of x, y, z that is 1 is used.
    fun setRotate(angle: Float, x: Float, y: Float, z: Float) {
        if (x == 1f) {
            rotate.set(angle, 0f, 0f)
        } else if (y == 1f) {
            rotate.set(0f, angle, 0f)
        } else if (z == 1f) {
            rotate.set(0f, 0f, angle)
        } else {
            Log.e(TAG, "setRotate() not support")
        }

        isSetRotate = true
        needToUpdate = true
    }

    fun rotate(angle: Float, x: Float, y: Float, z: Float) {
        if (x == 1f) {
            rotate.x += angle
        } else if (y == 1f) {
            rotate.y += angle
        } else if (z == 1f) {
            rotate.z += angle
        } else {
            Log.e(TAG, "rotate() not support ")
        }

        isSetRotate = true
        needToUpdate = true
    }

    fun setScale(scale: Float) {
        this.scale = scale

        isSetScale = true
        needToUpdate = true
    }

    fun scale(scale: Float) {
        this.scale *= scale
        isSetScale = true
        needToUpdate = true
    }

    // Getting it rebuilds the matrix if a component changed; setting it copies the values in.
    var matrix: FloatArray
        get() {
            if (!needToUpdate) {
                return mMatrix
            }

            Matrix.setIdentityM(mMatrix, 0)

            if (isSetTranslate) {
                Matrix.translateM(mMatrix, 0, translate.x, translate.y, translate.z)
            }

            if (isSetScale) {
                Matrix.scaleM(mMatrix, 0, scale, scale, scale)
            }

            if (isSetRotate) {
                if (rotate.x != 0f) {
                    Matrix.rotateM(mMatrix, 0, rotate.x, 1f, 0f, 0f)
                }

                if (rotate.y != 0f) {
                    Matrix.rotateM(mMatrix, 0, rotate.y, 0f, 1f, 0f)
                }

                if (rotate.z != 0f) {
                    Matrix.rotateM(mMatrix, 0, rotate.z, 0f, 0f, 1f)
                }
            }

            if (isSetPreTranslate) {
                Matrix.translateM(mMatrix, 0, preTranslate.x, preTranslate.y, preTranslate.z)
            }

            needToUpdate = false

            return mMatrix
        }
        set(value) {
            value.copyInto(mMatrix, 0, 0, mMatrix.size)
        }

    fun dump(str: String) {
        if (!DEBUG) {
            return
        }

        Log.d(TAG, "dump() $str")
        Log.d(TAG, "\t Translate $translate")
        Log.d(TAG, "\t Scale $scale")
        Log.d(TAG, "\t Rotate $rotate")
    }
}
