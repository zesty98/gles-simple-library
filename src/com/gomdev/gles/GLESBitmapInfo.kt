package com.gomdev.gles

import android.graphics.Bitmap

class GLESBitmapInfo() {
    internal var pixelWidth = 0
    internal var pixelHeight = 0

    var data: IntArray? = null
        internal set

    constructor(bitmap: Bitmap) : this() {
        pixelWidth = bitmap.width
        pixelHeight = bitmap.height

        val pixels = IntArray(pixelWidth * pixelHeight)
        bitmap.getPixels(pixels, 0, pixelWidth, 0, 0, pixelWidth, pixelHeight)
        data = pixels
    }

    constructor(info: GLESBitmapInfo) : this() {
        pixelWidth = info.pixelWidth
        pixelHeight = info.pixelHeight
        data = info.data
    }

    val width: Float
        get() = pixelWidth.toFloat()

    val height: Float
        get() = pixelHeight.toFloat()

    override fun toString(): String = "GLESBitmapInfo width=$pixelWidth height=$pixelHeight"
}
