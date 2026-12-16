package com.gomdev.gles

import android.opengl.GLES20
import android.util.Log
import java.nio.FloatBuffer

private const val TAG = GLESConfig.TAG + "_GLES20Renderer"
private const val DEBUG = GLESConfig.DEBUG

open class GLES20Renderer : GLESRenderer() {
    override fun setupVBO(shader: GLESShader, vertexInfo: GLESVertexInfo) {
        if (DEBUG) {
            Log.d(TAG, "setupVBO()")
        }
        val ids = IntArray(1)

        uploadArrayBuffer(vertexInfo, shader.positionAttribIndex, ids)

        for (attribIndex in intArrayOf(
            shader.texCoordAttribIndex,
            shader.normalAttribIndex,
            shader.colorAttribIndex
        )) {
            if (vertexInfo.useAttrib(attribIndex)) {
                uploadArrayBuffer(vertexInfo, attribIndex, ids)
            }
        }

        if (vertexInfo.useIndex) {
            GLES20.glGenBuffers(1, ids, 0)
            vertexInfo.indexVBOID = ids[0]
            GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, ids[0])
            val shortBuffer = vertexInfo.indexBuffer!!
            GLES20.glBufferData(
                GLES20.GL_ELEMENT_ARRAY_BUFFER,
                shortBuffer.capacity() * GLESConfig.SHORT_SIZE_BYTES,
                shortBuffer,
                GLES20.GL_STATIC_DRAW
            )
            GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
        }

        listener?.setupVBO(shader, vertexInfo)
    }

    private fun uploadArrayBuffer(vertexInfo: GLESVertexInfo, attribIndex: Int, ids: IntArray) {
        GLES20.glGenBuffers(1, ids, 0)
        vertexInfo.setVBOID(attribIndex, ids[0])
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, ids[0])
        val floatBuffer = vertexInfo.getBuffer(attribIndex) as FloatBuffer
        GLES20.glBufferData(
            GLES20.GL_ARRAY_BUFFER,
            floatBuffer.capacity() * GLESConfig.FLOAT_SIZE_BYTES,
            floatBuffer,
            GLES20.GL_STATIC_DRAW
        )
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
    }

    override fun applyCamera(obj: GLESObject) {
        if (DEBUG) {
            Log.d(TAG, "applyCamera() object=${obj.name}")
        }

        val shader = obj.shader
        val camera = obj.camera

        if (shader === currentShader && camera === currentCamera) {
            return
        }

        shader!!
        camera!!

        val viewport = camera.viewport!!
        GLES20.glViewport(viewport.x, viewport.y, viewport.width, viewport.height)

        var handle = shader.getUniformLocation(GLESShaderConstant.UNIFORM_PROJ_MATRIX)
        GLES20.glUniformMatrix4fv(handle, 1, false, camera.projectionMatrix, 0)

        handle = shader.getUniformLocation(GLESShaderConstant.UNIFORM_VIEW_MATRIX)
        GLES20.glUniformMatrix4fv(handle, 1, false, camera.viewMatrix, 0)

        currentShader = shader
        currentCamera = camera
    }

    override fun applyTransform(obj: GLESObject) {
        val shader = obj.shader!!
        val matrix = obj.worldTransform.matrix

        GLES20.glUniformMatrix4fv(
            shader.getUniformLocation(GLESShaderConstant.UNIFORM_MODEL_MATRIX),
            1, false, matrix, 0
        )
    }

    override fun setGLState(obj: GLESObject) {
        val glState = obj.glState!!
        val current = currentGLState

        if (current == null || glState.blendState != current.blendState) {
            if (glState.blendState) {
                GLES20.glEnable(GLES20.GL_BLEND)

                val blendFunc = glState.blendFunc!!
                GLES20.glBlendFuncSeparate(
                    blendFunc.srcColor,
                    blendFunc.dstColor,
                    blendFunc.srcAlpha,
                    blendFunc.dstAlpha
                )
            } else {
                GLES20.glDisable(GLES20.GL_BLEND)
            }
        }

        if (current == null
            || glState.depthState != current.depthState
            || glState.depthFunc != current.depthFunc
        ) {
            if (glState.depthState) {
                GLES20.glEnable(GLES20.GL_DEPTH_TEST)

                GLES20.glDepthFunc(glState.depthFunc)
            } else {
                GLES20.glDisable(GLES20.GL_DEPTH_TEST)
            }
        }

        if (current == null || glState.cullFaceState != current.cullFaceState) {
            if (glState.cullFaceState) {
                GLES20.glEnable(GLES20.GL_CULL_FACE)

                GLES20.glCullFace(glState.cullFace)
            } else {
                GLES20.glDisable(GLES20.GL_CULL_FACE)
            }
        }

        (current ?: GLESGLState().also { currentGLState = it }).set(glState)
    }

    override fun bindTexture(obj: GLESObject) {
        val texture = obj.texture ?: return

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        val textureID = texture.textureID
        GLES20.glBindTexture(texture.target, textureID)
        if (!GLES20.glIsTexture(textureID)) {
            Log.e(TAG, "bindTexture() object=${obj.name} textureID is invalid")
        }
    }

    override fun enableVertexAttribute(obj: GLESObject) {
        val vertexInfo = obj.vertexInfo!!
        val shader = obj.shader!!
        val useVBO = obj.useVBO

        val positionIndex = shader.positionAttribIndex
        enableAttribute(vertexInfo, positionIndex, positionIndex, useVBO)

        for (attribIndex in intArrayOf(
            shader.normalAttribIndex,
            shader.texCoordAttribIndex,
            shader.colorAttribIndex
        )) {
            if (vertexInfo.useAttrib(attribIndex)) {
                enableAttribute(vertexInfo, attribIndex, attribIndex, useVBO)
            }
        }

        if (useVBO) {
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        }

        listener?.enableVertexAttribute(obj)
    }

    // Points the shader location at the attribute: its VBO if useVBO, else its client buffer.
    protected fun enableAttribute(
        vertexInfo: GLESVertexInfo,
        attribIndex: Int,
        location: Int,
        useVBO: Boolean
    ) {
        if (useVBO) {
            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vertexInfo.getVBOID(attribIndex))

            val numOfElements = vertexInfo.getNumOfElements(attribIndex)
            GLES20.glVertexAttribPointer(
                location,
                numOfElements, GLES20.GL_FLOAT, false,
                numOfElements * GLESConfig.FLOAT_SIZE_BYTES,
                0
            )
        } else {
            val numOfElements = vertexInfo.getNumOfElements(attribIndex)
            GLES20.glVertexAttribPointer(
                location,
                numOfElements, GLES20.GL_FLOAT, false,
                numOfElements * GLESConfig.FLOAT_SIZE_BYTES,
                vertexInfo.getBuffer(attribIndex)
            )
        }
        GLES20.glEnableVertexAttribArray(location)
    }

    override fun drawArrays(obj: GLESObject) {
        val vertexInfo = obj.vertexInfo!!
        val positionIndex = obj.shader!!.positionAttribIndex

        val numOfElements = vertexInfo.getNumOfElements(positionIndex)
        val numOfVertex = if (numOfElements == 0) {
            vertexInfo.numOfVertex
        } else {
            vertexInfo.getBuffer(positionIndex)!!.capacity() / numOfElements
        }

        if (numOfVertex == 0) {
            throw IllegalArgumentException("${obj.name} numOfVertex is 0")
        }

        GLES20.glDrawArrays(vertexInfo.primitiveMode.glMode, 0, numOfVertex)
    }

    override fun drawElements(obj: GLESObject) {
        val vertexInfo = obj.vertexInfo!!
        val mode = vertexInfo.primitiveMode.glMode

        if (obj.useVBO) {
            GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, vertexInfo.indexVBOID)

            val indexBuffer = vertexInfo.indexBuffer!!
            GLES20.glDrawElements(mode, indexBuffer.capacity(), GLES20.GL_UNSIGNED_SHORT, 0)

            GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
        } else {
            val indexBuffer = vertexInfo.indexBuffer!!
            GLES20.glDrawElements(mode, indexBuffer.capacity(), GLES20.GL_UNSIGNED_SHORT, indexBuffer)
        }
    }

    override fun drawArraysInstanced(obj: GLESObject) {
        throw IllegalStateException("this feature is available in OpenGL ES 3.0")
    }

    override fun drawElementsInstanced(obj: GLESObject) {
        throw IllegalStateException("this feature is available in OpenGL ES 3.0")
    }

    override fun disableVertexAttribute(obj: GLESObject) {
        val vertexInfo = obj.vertexInfo!!
        val shader = obj.shader!!

        GLES20.glDisableVertexAttribArray(shader.positionAttribIndex)

        for (attribIndex in intArrayOf(
            shader.normalAttribIndex,
            shader.texCoordAttribIndex,
            shader.colorAttribIndex
        )) {
            if (vertexInfo.useAttrib(attribIndex)) {
                GLES20.glDisableVertexAttribArray(attribIndex)
            }
        }

        listener?.disableVertexAttribute(obj)
    }
}
