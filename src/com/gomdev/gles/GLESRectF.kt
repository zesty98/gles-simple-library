package com.gomdev.gles

class GLESRectF(
    var x: Float = 0f,
    var y: Float = 0f,
    var width: Float = 0f,
    var height: Float = 0f
) {
    fun set(x: Float, y: Float, width: Float, height: Float) {
        this.x = x
        this.y = y
        this.width = width
        this.height = height
    }

    override fun toString(): String =
        "GLESRectF [mX=$x, mY=$y, mWidth=$width, mHeight=$height]"
}
