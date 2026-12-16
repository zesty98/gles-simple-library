package com.gomdev.gles

import android.util.Log
import android.view.animation.Interpolator
import android.view.animation.LinearInterpolator

private const val TAG = GLESConfig.TAG + "_GLESAnimator"

class GLESAnimator {
    private val callback: GLESAnimatorCallback?

    // LinearInterpolator when none is set.
    var interpolator: Interpolator? = null

    private val current = GLESVector3(0f, 0f, 0f)
    private val distance = GLESVector3(0f, 0f, 0f)

    private var duration = 1000L

    private var from: GLESVector3? = null
    private var fromValue = 0f

    var isFinished = false
        private set
    var isRepeat = false

    private var isSetValue = false
    private var isStarted = false

    private var startOffset = 0L
    private var startTick = 0L

    private var useVector = true

    // Animates one value; the callback gets it as current.x.
    constructor(fromValue: Float, toValue: Float, callback: GLESAnimatorCallback?) {
        this.callback = callback
        setValues(fromValue, toValue)
    }

    // Values must be given later with setValues() or start(from, to).
    constructor(callback: GLESAnimatorCallback?) {
        this.callback = callback
    }

    constructor(from: GLESVector3, to: GLESVector3, callback: GLESAnimatorCallback?) {
        this.callback = callback
        setValues(from, to)
    }

    fun cancel() {
        isFinished = true
        isStarted = false
        callback?.onCancel()
    }

    fun destroy() {
        interpolator = null
    }

    // Advances one frame and calls back. Returns false once the animation is over.
    fun doAnimation(): Boolean {
        if (!isStarted) {
            return false
        }

        if (isFinished && callback != null) {
            callback.onFinished()
            isStarted = false
            return false
        }

        val currentTick = System.currentTimeMillis()
        if (currentTick - startTick < startOffset) {
            return true
        }

        var normalizedDuration = (currentTick - (startTick + startOffset)).toFloat() / duration

        if (normalizedDuration >= 1.0f) {
            normalizedDuration = 1.0f

            if (isRepeat) {
                startTick = System.currentTimeMillis()
            } else {
                isFinished = true
            }
        }

        updateCurrent(normalizedDuration)

        callback?.onAnimation(current)

        return true
    }

    // The value for now without calling back; null before the start offset or once finished.
    fun getCurrentValue(): GLESVector3? {
        if (isFinished) {
            return null
        }

        val currentTick = System.currentTimeMillis()

        if (currentTick - startTick < startOffset) {
            return null
        }

        var normalizedDuration = (currentTick - (startTick + startOffset)).toFloat() / duration

        if (normalizedDuration >= 1.0f) {
            normalizedDuration = 1.0f
            isFinished = true
        }

        updateCurrent(normalizedDuration)

        return current
    }

    private fun updateCurrent(normalizedDuration: Float) {
        val interpolator = interpolator ?: LinearInterpolator().also { interpolator = it }
        val fraction = interpolator.getInterpolation(normalizedDuration)

        if (useVector) {
            val from = from!!
            current.x = from.x + distance.x * fraction
            current.y = from.y + distance.y * fraction
            current.z = from.z + distance.z * fraction
        } else {
            current.x = fromValue + distance.x * fraction
            current.y = 0f
            current.z = 0f
        }
    }

    // start and end are milliseconds after start().
    fun setDuration(start: Long, end: Long) {
        if (start < 0L) {
            Log.e(TAG, "setDuration() start=$start is invalid")
            return
        }

        startOffset = start
        duration = end - start
    }

    fun setValues(from: GLESVector3, to: GLESVector3) {
        assignValues(from, to)
        isSetValue = true
    }

    fun setValues(from: Float, to: Float) {
        assignValues(from, to)
        isSetValue = true
    }

    // Needs values from a constructor or setValues().
    fun start() {
        check(isSetValue) { "quilt GLESAnimatorstart() should use start(from, to)" }

        begin()
    }

    // Unlike setValues(), these do not make a later start() legal (kept as in 1.x).
    fun start(fromValue: Float, toValue: Float) {
        assignValues(fromValue, toValue)
        begin()
    }

    fun start(from: GLESVector3, to: GLESVector3) {
        assignValues(from, to)
        begin()
    }

    private fun assignValues(from: GLESVector3, to: GLESVector3) {
        useVector = true
        this.from = from
        distance.set(to.x - from.x, to.y - from.y, to.z - from.z)
    }

    private fun assignValues(from: Float, to: Float) {
        useVector = false
        fromValue = from
        distance.set(to - from, 0.0f, 0.0f)
    }

    private fun begin() {
        isFinished = false
        isStarted = true
        startTick = System.currentTimeMillis()
    }
}
