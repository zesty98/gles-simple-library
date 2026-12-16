package com.gomdev.gles

import kotlin.math.sqrt

class GLESVector4(
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 0f,
    var w: Float = 1f
) {
    constructor(vector: GLESVector4) : this(vector.x, vector.y, vector.z, vector.w)

    constructor(array: FloatArray) : this(array[0], array[1], array[2], array[3])

    fun set(x: Float, y: Float, z: Float, w: Float) {
        this.x = x
        this.y = y
        this.z = z
        this.w = w
    }

    // w is clamped to 1 so a point stays a point.
    fun add(vector: GLESVector4): GLESVector4 {
        x += vector.x
        y += vector.y
        z += vector.z
        w += vector.w
        if (w >= 1.0f) {
            w = 1.0f
        }
        return this
    }

    // w is added, not subtracted, and clamped to 1 (kept as in 1.x).
    fun subtract(vector: GLESVector4): GLESVector4 {
        x -= vector.x
        y -= vector.y
        z -= vector.z
        w += vector.w
        if (w >= 1.0f) {
            w = 1.0f
        }
        return this
    }

    fun multiply(value: Float): GLESVector4 {
        x *= value
        y *= value
        z *= value
        return this
    }

    fun normalize(): GLESVector4 {
        val f = 1.0f / length()
        x *= f
        y *= f
        z *= f
        return this
    }

    fun length(): Float = sqrt(x * x + y * y + z * z)

    fun toArray(): FloatArray = floatArrayOf(x, y, z, w)

    override fun toString(): String = "GLESVector mX=$x mY=$y mZ=$z mW=$w"

    companion object {
        fun add(vector1: GLESVector4, vector2: GLESVector4): GLESVector4 {
            val result = GLESVector4(
                vector1.x + vector2.x,
                vector1.y + vector2.y,
                vector1.z + vector2.z,
                vector1.w + vector2.w
            )
            if (result.w >= 1f) {
                result.w = 1f
            }
            return result
        }

        // w is added, not subtracted, and clamped to 1 (kept as in 1.x).
        fun subtract(vector1: GLESVector4, vector2: GLESVector4): GLESVector4 {
            val result = GLESVector4(
                vector1.x - vector2.x,
                vector1.y - vector2.y,
                vector1.z - vector2.z,
                vector1.w + vector2.w
            )
            if (result.w >= 1.0f) {
                result.w = 1.0f
            }
            return result
        }

        fun cross(vector1: GLESVector4, vector2: GLESVector4): GLESVector4 =
            GLESVector4(
                vector1.y * vector2.z - vector1.z * vector2.y,
                vector1.z * vector2.x - vector1.x * vector2.z,
                vector1.x * vector2.y - vector1.y * vector2.x,
                0f
            )

        fun dot(vector1: GLESVector4, vector2: GLESVector4): Float =
            vector1.x * vector2.x + vector1.y * vector2.y + vector1.z * vector2.z

        fun normalVector(vector1: GLESVector4, vector2: GLESVector4): GLESVector4 =
            cross(vector1, vector2).normalize()

        fun normalVector(point1: FloatArray, point2: FloatArray, point3: FloatArray): GLESVector4 =
            cross(
                GLESVector4(point2[0] - point1[0], point2[1] - point1[1], point2[2] - point1[2], 0f),
                GLESVector4(point3[0] - point1[0], point3[1] - point1[1], point3[2] - point1[2], 0f)
            ).normalize()
    }
}
