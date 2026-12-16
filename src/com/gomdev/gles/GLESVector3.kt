package com.gomdev.gles

import kotlin.math.sqrt

class GLESVector3(
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 0f
) {
    constructor(vector: GLESVector3) : this(vector.x, vector.y, vector.z)

    constructor(array: FloatArray) : this(array[0], array[1], array[2])

    fun set(x: Float, y: Float, z: Float) {
        this.x = x
        this.y = y
        this.z = z
    }

    fun set(vector: GLESVector3) {
        x = vector.x
        y = vector.y
        z = vector.z
    }

    fun add(vector: GLESVector3): GLESVector3 {
        x += vector.x
        y += vector.y
        z += vector.z
        return this
    }

    fun subtract(vector: GLESVector3): GLESVector3 {
        x -= vector.x
        y -= vector.y
        z -= vector.z
        return this
    }

    fun multiply(value: Float): GLESVector3 {
        x *= value
        y *= value
        z *= value
        return this
    }

    fun normalize(): GLESVector3 {
        val f = 1.0f / length()
        x *= f
        y *= f
        z *= f
        return this
    }

    fun length(): Float = sqrt(x * x + y * y + z * z)

    fun toArray(): FloatArray = floatArrayOf(x, y, z)

    override fun toString(): String = "GLESVector mX=$x mY=$y mZ=$z"

    companion object {
        fun add(vector1: GLESVector3, vector2: GLESVector3): GLESVector3 =
            GLESVector3(vector1.x + vector2.x, vector1.y + vector2.y, vector1.z + vector2.z)

        fun subtract(vector1: GLESVector3, vector2: GLESVector3): GLESVector3 =
            GLESVector3(vector1.x - vector2.x, vector1.y - vector2.y, vector1.z - vector2.z)

        fun cross(vector1: GLESVector3, vector2: GLESVector3): GLESVector3 =
            GLESVector3(
                vector1.y * vector2.z - vector1.z * vector2.y,
                vector1.z * vector2.x - vector1.x * vector2.z,
                vector1.x * vector2.y - vector1.y * vector2.x
            )

        fun dot(vector1: GLESVector3, vector2: GLESVector3): Float =
            vector1.x * vector2.x + vector1.y * vector2.y + vector1.z * vector2.z

        fun normalVector(vector1: GLESVector3, vector2: GLESVector3): GLESVector3 =
            cross(vector1, vector2).normalize()

        fun normalVector(point1: FloatArray, point2: FloatArray, point3: FloatArray): GLESVector3 =
            cross(
                GLESVector3(point2[0] - point1[0], point2[1] - point1[1], point2[2] - point1[2]),
                GLESVector3(point3[0] - point1[0], point3[1] - point1[1], point3[2] - point1[2])
            ).normalize()
    }
}
