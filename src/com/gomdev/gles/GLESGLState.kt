package com.gomdev.gles

import android.opengl.GLES20

class GLESGLState {
    class BlendFunc {
        var srcColor = 0
        var dstColor = 0
        var srcAlpha = 0
        var dstAlpha = 0
    }

    var blendState = false

    var blendFunc: BlendFunc? = null
        private set

    var depthState = false
    var depthFunc = GLES20.GL_LEQUAL

    var cullFaceState = false
    var cullFace = GLES20.GL_BACK

    fun setBlendFunc(sfactor: Int, dfactor: Int) {
        setBlendFuncSeparate(sfactor, dfactor, sfactor, dfactor)
    }

    fun setBlendFuncSeparate(srcColor: Int, dstColor: Int, srcAlpha: Int, dstAlpha: Int) {
        val func = blendFunc ?: BlendFunc().also { blendFunc = it }
        func.srcColor = srcColor
        func.dstColor = dstColor
        func.srcAlpha = srcAlpha
        func.dstAlpha = dstAlpha
    }

    fun set(state: GLESGLState) {
        blendState = state.blendState

        state.blendFunc?.let {
            setBlendFuncSeparate(it.srcColor, it.dstColor, it.srcAlpha, it.dstAlpha)
        }

        depthState = state.depthState
        depthFunc = state.depthFunc

        cullFaceState = state.cullFaceState
        cullFace = state.cullFace
    }
}
