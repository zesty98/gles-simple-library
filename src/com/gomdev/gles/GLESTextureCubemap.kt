package com.gomdev.gles

import android.graphics.Bitmap
import android.opengl.GLES20
import android.opengl.GLUtils
import android.util.Log

private const val TAG = GLESConfig.TAG + "_GLESTexture"

// Face order of the six bitmaps.
private val CUBE_FACES = intArrayOf(
    GLES20.GL_TEXTURE_CUBE_MAP_POSITIVE_X,
    GLES20.GL_TEXTURE_CUBE_MAP_NEGATIVE_X,
    GLES20.GL_TEXTURE_CUBE_MAP_POSITIVE_Y,
    GLES20.GL_TEXTURE_CUBE_MAP_NEGATIVE_Y,
    GLES20.GL_TEXTURE_CUBE_MAP_POSITIVE_Z,
    GLES20.GL_TEXTURE_CUBE_MAP_NEGATIVE_Z
)

class GLESTextureCubemap internal constructor(
    width: Int,
    height: Int,
    private var bitmaps: Array<Bitmap>? = null
) : GLESTexture() {
    init {
        this.width = width
        this.height = height
        target = GLES20.GL_TEXTURE_CUBE_MAP
        wrapMode = GLES20.GL_REPEAT
    }

    override fun destroy() {
        if (GLES20.glIsTexture(textureID)) {
            deleteTexture()
        }
    }

    override fun makeTexture() {
        val bitmaps = bitmaps
        if (bitmaps == null) {
            Log.e(TAG, "makeTexture() bitmaps is null")
            return
        }

        generateTextureID()

        GLES20.glBindTexture(target, textureID)

        for (i in CUBE_FACES.indices) {
            GLUtils.texImage2D(CUBE_FACES[i], 0, bitmaps[i], 0)
        }

        applyParameters()

        GLES20.glBindTexture(target, 0)
    }

    override fun makeSubTexture(offsetX: Int, offsetY: Int, bitmap: Bitmap?) {
        Log.e(TAG, "should use makeSubTexture(..., Bitmap[] bitmap)")
    }

    // Replaces all six faces; the offsets are not used.
    override fun makeSubTexture(offsetX: Int, offsetY: Int, bitmaps: Array<Bitmap>?) {
        if (bitmaps == null) {
            Log.e(TAG, "makeSubTexture() bitmap is null")
            return
        }

        GLES20.glBindTexture(target, textureID)
        replaceFaces(bitmaps)
        GLES20.glBindTexture(target, 0)
    }

    override fun changeTexture(bitmap: Bitmap?) {
        Log.e(TAG, "should use changeTexture(..., Bitmap[] bitmap)")
    }

    // Same size: replaces the pixels. Otherwise the texture is created again.
    override fun changeTexture(bitmaps: Array<Bitmap>?) {
        if (bitmaps == null) {
            Log.e(TAG, "changeTexture() bitmap is null")
        }

        this.bitmaps = bitmaps

        if (!GLES20.glIsTexture(textureID)) {
            makeTexture()
            return
        }

        bitmaps!!
        val bitmap = bitmaps[0]
        if (bitmap.width == width && bitmap.height == height) {
            GLES20.glBindTexture(target, textureID)
            replaceFaces(bitmaps)
        } else {
            deleteTexture()

            makeTexture()
        }

        GLES20.glBindTexture(target, 0)
    }

    private fun replaceFaces(bitmaps: Array<Bitmap>) {
        for (i in CUBE_FACES.indices) {
            GLUtils.texSubImage2D(CUBE_FACES[i], 0, 0, 0, bitmaps[i])
        }
    }
}
