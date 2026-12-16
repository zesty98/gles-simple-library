package com.gomdev.gles

class GLESRect(
    var x: Int = 0,
    var y: Int = 0,
    var width: Int = 0,
    var height: Int = 0
) {
    fun set(x: Int, y: Int, width: Int, height: Int) {
        this.x = x
        this.y = y
        this.width = width
        this.height = height
    }

    override fun toString(): String =
        "GLESRect [mX=$x, mY=$y, mWidth=$width, mHeight=$height]"
}
