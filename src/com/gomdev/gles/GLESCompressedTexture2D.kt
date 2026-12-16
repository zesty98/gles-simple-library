package com.gomdev.gles

import android.graphics.Bitmap
import android.opengl.GLES20
import java.nio.ByteBuffer

class GLESCompressedTexture2D internal constructor(
    width: Int,
    height: Int,
    private val data: ByteBuffer
) : GLESTexture2D(width, height) {
    private val imageSize = data.remaining()

    override fun makeTexture() {
        generateTextureID()

        GLES20.glBindTexture(target, textureID)

        GLES20.glCompressedTexImage2D(target, 0, internalFormat, width, height, 0, imageSize, data)

        applyParameters()

        GLES20.glBindTexture(target, 0)
    }

    override fun makeSubTexture(offsetX: Int, offsetY: Int, bitmap: Bitmap?) {
        throw IllegalStateException("glCompressedTexSubImage2D() is not supported")
    }

    override fun makeSubTexture(offsetX: Int, offsetY: Int, bitmaps: Array<Bitmap>?) {
        throw IllegalStateException("glCompressedTexSubImage2D() is not supported")
    }

    override fun changeTexture(bitmap: Bitmap?) {
        throw IllegalStateException("changeTexture() is not supported")
    }

    override fun changeTexture(bitmaps: Array<Bitmap>?) {
        throw IllegalStateException("changeTexture() is not supported")
    }
}
