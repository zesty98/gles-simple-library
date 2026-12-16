package com.gomdev.gles

import android.graphics.Bitmap
import android.opengl.GLES20
import java.nio.ByteBuffer

abstract class GLESTexture protected constructor() {
    var textureID = 0
        protected set
    var width = 0
        protected set
    var height = 0
        protected set
    var target = GLES20.GL_TEXTURE_2D
        protected set

    var wrapMode = GLES20.GL_CLAMP_TO_EDGE
    var internalFormat = GLESConfig.GL_ATC_RGBA_EXPLICIT_ALPHA_AMD

    protected var minFilter = GLES20.GL_LINEAR
    protected var magFilter = GLES20.GL_LINEAR

    fun load() {
        makeTexture()
    }

    fun setFilter(minFilter: Int, magFilter: Int) {
        this.minFilter = minFilter
        this.magFilter = magFilter
    }

    abstract fun destroy()

    protected abstract fun makeTexture()

    abstract fun makeSubTexture(offsetX: Int, offsetY: Int, bitmap: Bitmap?)

    abstract fun makeSubTexture(offsetX: Int, offsetY: Int, bitmaps: Array<Bitmap>?)

    abstract fun changeTexture(bitmap: Bitmap?)

    abstract fun changeTexture(bitmaps: Array<Bitmap>?)

    // Applies wrap mode and filters to the bound texture.
    protected fun applyParameters() {
        GLES20.glTexParameteri(target, GLES20.GL_TEXTURE_WRAP_S, wrapMode)
        GLES20.glTexParameteri(target, GLES20.GL_TEXTURE_WRAP_T, wrapMode)
        GLES20.glTexParameterf(target, GLES20.GL_TEXTURE_MAG_FILTER, magFilter.toFloat())
        GLES20.glTexParameterf(target, GLES20.GL_TEXTURE_MIN_FILTER, minFilter.toFloat())
    }

    protected fun generateTextureID() {
        val textureIDs = IntArray(1)
        GLES20.glGenTextures(1, textureIDs, 0)
        textureID = textureIDs[0]
    }

    protected fun deleteTexture() {
        GLES20.glBindTexture(target, 0)
        GLES20.glDeleteTextures(1, intArrayOf(textureID), 0)
    }

    class Builder(
        private val target: Int,
        private val width: Int,
        private val height: Int
    ) {
        private var wrapMode = GLES20.GL_REPEAT
        private var minFilter = GLES20.GL_LINEAR
        private var magFilter = GLES20.GL_LINEAR
        private var internalFormat = GLESConfig.GL_ATC_RGBA_EXPLICIT_ALPHA_AMD

        constructor(info: GLESCompressedTextureInfo) : this(GLES20.GL_TEXTURE_2D, info.width, info.height)

        fun setWrapMode(wrapMode: Int): Builder = apply { this.wrapMode = wrapMode }

        fun setFilter(minFilter: Int, magFilter: Int): Builder = apply {
            this.minFilter = minFilter
            this.magFilter = magFilter
        }

        fun setInternalFormat(internalFormat: Int): Builder = apply { this.internalFormat = internalFormat }

        // An empty texture of the given size.
        fun load(): GLESTexture {
            val texture = if (target == GLES20.GL_TEXTURE_CUBE_MAP) {
                GLESTextureCubemap(width, height)
            } else {
                GLESTexture2D(width, height)
            }
            return setTextureInfo(texture)
        }

        fun load(bitmaps: Array<Bitmap>): GLESTexture {
            require(target == GLES20.GL_TEXTURE_CUBE_MAP) {
                "Should use load(Bitmap bitmap) or use GL_TEXTURE_CUBE_MAP as target"
            }
            return setTextureInfo(GLESTextureCubemap(width, height, bitmaps))
        }

        fun load(bitmap: Bitmap): GLESTexture {
            require(target == GLES20.GL_TEXTURE_2D) {
                "Should use load(Bitmap[] bitmaps) or use GL_TEXTURE_2D as target"
            }
            return setTextureInfo(GLESTexture2D(width, height, bitmap))
        }

        fun load(data: ByteBuffer): GLESTexture {
            require(target == GLES20.GL_TEXTURE_2D) {
                "Should use load(Bitmap[] bitmaps) or use GL_TEXTURE_2D as target"
            }
            return setTextureInfo(GLESCompressedTexture2D(width, height, data))
        }

        private fun setTextureInfo(texture: GLESTexture): GLESTexture {
            texture.setFilter(minFilter, magFilter)
            texture.wrapMode = wrapMode
            texture.internalFormat = internalFormat
            texture.load()
            return texture
        }
    }
}
