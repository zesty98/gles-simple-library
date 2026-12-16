package com.gomdev.gles

import android.util.Log

private const val TAG = GLESConfig.TAG + "_GLESRenderer"

abstract class GLESRenderer protected constructor() {
    protected var currentGLState: GLESGLState? = null
    protected var currentShader: GLESShader? = null
    protected var currentCamera: GLESCamera? = null

    var listener: GLESRendererListener? = null

    init {
        GLESContext.renderer = this
    }

    fun reset() {
        currentGLState = null
    }

    fun updateScene(sm: GLESSceneManager) {
        sm.rootNode!!.update(0.0, true)
    }

    fun drawScene(sm: GLESSceneManager) {
        sm.rootNode!!.draw(this)
    }

    internal fun draw(obj: GLESObject) {
        applyCamera(obj)
        applyTransform(obj)
        setGLState(obj)
        bindTexture(obj)
        drawPrimitive(obj)
    }

    private fun drawPrimitive(obj: GLESObject) {
        val shader = obj.shader!!

        shader.useProgram()

        if (obj.useVBO && !obj.isVBOSetup) {
            setupVBO(shader, obj.vertexInfo!!)
            obj.setupVBO(true)
        }

        if (obj.useVAO && obj.useVBO && !obj.isVAOSetup) {
            setupVAO(shader, obj.vertexInfo!!)
            obj.setupVAO(true)
        }

        enableVertexAttribute(obj)

        when (obj.vertexInfo!!.renderType) {
            GLESVertexInfo.RenderType.DRAW_ARRAYS -> drawArrays(obj)
            GLESVertexInfo.RenderType.DRAW_ELEMENTS -> drawElements(obj)
            GLESVertexInfo.RenderType.DRAW_ARRAYS_INSTANCED -> drawArraysInstanced(obj)
            GLESVertexInfo.RenderType.DRAW_ELEMENTS_INSTANCED -> drawElementsInstanced(obj)
        }

        disableVertexAttribute(obj)
    }

    open fun setupVAO(shader: GLESShader, vertexInfo: GLESVertexInfo) {
        Log.d(TAG, "should use OpenGL ES 3.0")
    }

    abstract fun setupVBO(shader: GLESShader, vertexInfo: GLESVertexInfo)

    protected abstract fun applyCamera(obj: GLESObject)

    protected abstract fun applyTransform(obj: GLESObject)

    protected abstract fun setGLState(obj: GLESObject)

    protected abstract fun bindTexture(obj: GLESObject)

    protected abstract fun enableVertexAttribute(obj: GLESObject)

    protected abstract fun drawArrays(obj: GLESObject)

    protected abstract fun drawElements(obj: GLESObject)

    protected abstract fun drawArraysInstanced(obj: GLESObject)

    protected abstract fun drawElementsInstanced(obj: GLESObject)

    protected abstract fun disableVertexAttribute(obj: GLESObject)

    companion object {
        // Picks the renderer for GLESContext.version; null for versions without one.
        fun createRenderer(): GLESRenderer? =
            when (GLESContext.version) {
                GLESConfig.Version.GLES_20 -> GLES20Renderer()
                GLESConfig.Version.GLES_30 -> GLES30Renderer()
                else -> {
                    Log.e(TAG, "createRenderer() you should select version!!!")
                    null
                }
            }
    }
}
