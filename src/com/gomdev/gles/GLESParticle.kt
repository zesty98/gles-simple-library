package com.gomdev.gles

open class GLESParticle(
    var x: Float,
    var y: Float,
    var z: Float
) {
    var r = 1f
    var g = 1f
    var b = 1f
    var a = 1f

    var size = 1f

    val velocity = GLESVector3(1f, 1f, 1f)

    private var duration = 1f

    open var velocityX: Float
        get() = velocity.x
        set(value) {
            velocity.x = value

            if (velocity.x != 1.0f) {
                duration = 1f / velocity.x
            }
        }

    open val normalizedDuration: Float
        get() = duration

    fun setVelocity(x: Float, y: Float, z: Float) {
        velocity.set(x, y, z)
    }
}
