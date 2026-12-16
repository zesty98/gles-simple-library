package com.gomdev.gles

import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLUtils
import android.util.Log

private const val TAG = GLESConfig.TAG + "_GLESTexture"

open class GLESTexture2D internal constructor(
    width: Int,
    height: Int,
    private var bitmap: Bitmap? = null
) : GLESTexture() {
    init {
        this.width = width
        this.height = height
        target = GLES20.GL_TEXTURE_2D
    }

    override fun destroy() {
        if (GLES20.glIsTexture(textureID)) {
            deleteTexture()

            if (DEBUG_TEXTURE) {
                remove(this)
            }
        }
    }

    // Uploads the bitmap, or allocates an empty RGBA texture when there is none.
    override fun makeTexture() {
        generateTextureID()

        GLES20.glBindTexture(target, textureID)

        val bitmap = bitmap
        if (bitmap != null) {
            GLUtils.texImage2D(target, 0, bitmap, 0)
        } else {
            GLES20.glTexImage2D(
                target, 0, GLES20.GL_RGBA, width, height, 0,
                GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null
            )
        }

        applyParameters()

        GLES20.glBindTexture(target, 0)

        if (DEBUG_TEXTURE) {
            add(this)
        }
    }

    override fun makeSubTexture(offsetX: Int, offsetY: Int, bitmap: Bitmap?) {
        if (bitmap == null) {
            Log.e(TAG, "makeSubTexture() bitmap is null")
            return
        }

        this.bitmap = bitmap

        GLES20.glBindTexture(target, textureID)
        GLUtils.texSubImage2D(target, 0, offsetX, offsetY, bitmap)
        GLES20.glBindTexture(target, 0)
    }

    override fun makeSubTexture(offsetX: Int, offsetY: Int, bitmaps: Array<Bitmap>?) {
        Log.e(TAG, "should use makeSubTexture(..., Bitmap bitmap)")
    }

    // Same size: replaces the pixels. Otherwise the texture is created again.
    override fun changeTexture(bitmap: Bitmap?) {
        if (bitmap == null) {
            Log.e(TAG, "changeTexture() bitmap is null")
        }

        this.bitmap = bitmap

        if (!GLES20.glIsTexture(textureID)) {
            makeTexture()
            return
        }

        bitmap!!
        if (bitmap.width == width && bitmap.height == height) {
            GLES20.glBindTexture(target, textureID)
            GLUtils.texSubImage2D(target, 0, 0, 0, bitmap)
        } else {
            deleteTexture()

            makeTexture()
        }

        GLES20.glBindTexture(target, 0)
    }

    override fun changeTexture(bitmaps: Array<Bitmap>?) {
        Log.e(TAG, "should use changeTexture(..., Bitmap bitmap)")
    }

    companion object {
        private const val DEBUG_TEXTURE = false

        // Live 2D textures, tracked only while DEBUG_TEXTURE is on.
        private val textures = mutableListOf<GLESTexture2D>()

        fun clear() {
            if (DEBUG_TEXTURE) {
                textures.clear()
            }
        }

        fun add(texture: GLESTexture2D) {
            textures.add(texture)
            Log.d(TAG, "add() textureID=${texture.textureID} numOfTextures=${textures.size}")
        }

        fun remove(texture: GLESTexture2D) {
            Log.d(TAG, "remove() texturIDe=${texture.textureID}")
            textures.remove(texture)
            Log.d(TAG, "\t numOfTextures=${textures.size}")
        }
    }
}
