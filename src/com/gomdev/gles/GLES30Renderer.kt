package com.gomdev.gles

import android.opengl.GLES30

// setupVBO() is inherited: GLES30 has the same buffer calls as GLES20.
class GLES30Renderer : GLES20Renderer() {
    override fun setupVAO(shader: GLESShader, vertexInfo: GLESVertexInfo) {
        val vaoIDs = IntArray(1)
        GLES30.glGenVertexArrays(1, vaoIDs, 0)
        vertexInfo.vaoID = vaoIDs[0]
        GLES30.glBindVertexArray(vaoIDs[0])

        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, vertexInfo.indexVBOID)

        setupVAOAttribute(vertexInfo, shader.positionAttribIndex, GLESConfig.POSITION_LOCATION)

        val optional = intArrayOf(
            shader.texCoordAttribIndex, GLESConfig.TEXCOORD_LOCATION,
            shader.normalAttribIndex, GLESConfig.NORMAL_LOCATION,
            shader.colorAttribIndex, GLESConfig.COLOR_LOCATION
        )
        for (i in optional.indices step 2) {
            if (vertexInfo.useAttrib(optional[i])) {
                setupVAOAttribute(vertexInfo, optional[i], optional[i + 1])
            }
        }

        listener?.setupVAO(shader, vertexInfo)

        GLES30.glBindVertexArray(vaoIDs[0])
    }

    private fun setupVAOAttribute(vertexInfo: GLESVertexInfo, attribIndex: Int, location: Int) {
        val numOfElements = vertexInfo.getNumOfElements(attribIndex)
        GLES30.glEnableVertexAttribArray(location)

        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, vertexInfo.getVBOID(attribIndex))
        GLES30.glVertexAttribPointer(
            location,
            numOfElements, GLES30.GL_FLOAT, false,
            numOfElements * GLESConfig.FLOAT_SIZE_BYTES,
            0
        )
    }

    override fun enableVertexAttribute(obj: GLESObject) {
        val vertexInfo = obj.vertexInfo!!
        val shader = obj.shader!!

        val useVBO = obj.useVBO
        if (obj.useVAO) {
            GLES30.glBindVertexArray(vertexInfo.vaoID)
            return
        }

        val positionIndex = shader.positionAttribIndex
        // Without VBOs the position is optional too.
        if (useVBO || vertexInfo.useAttrib(positionIndex)) {
            enableAttribute(vertexInfo, positionIndex, GLESConfig.POSITION_LOCATION, useVBO)
        }

        val optional = intArrayOf(
            shader.normalAttribIndex, GLESConfig.NORMAL_LOCATION,
            shader.texCoordAttribIndex, GLESConfig.TEXCOORD_LOCATION,
            shader.colorAttribIndex, GLESConfig.COLOR_LOCATION
        )
        for (i in optional.indices step 2) {
            if (vertexInfo.useAttrib(optional[i])) {
                enableAttribute(vertexInfo, optional[i], optional[i + 1], useVBO)
            }
        }

        if (useVBO) {
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
        }

        listener?.enableVertexAttribute(obj)
    }

    override fun disableVertexAttribute(obj: GLESObject) {
        val vertexInfo = obj.vertexInfo!!
        val shader = obj.shader!!

        if (obj.useVAO) {
            GLES30.glBindVertexArray(0)
            return
        }

        GLES30.glDisableVertexAttribArray(GLESConfig.POSITION_LOCATION)

        val optional = intArrayOf(
            shader.normalAttribIndex, GLESConfig.NORMAL_LOCATION,
            shader.texCoordAttribIndex, GLESConfig.TEXCOORD_LOCATION,
            shader.colorAttribIndex, GLESConfig.COLOR_LOCATION
        )
        for (i in optional.indices step 2) {
            if (vertexInfo.useAttrib(optional[i])) {
                GLES30.glDisableVertexAttribArray(optional[i + 1])
            }
        }

        listener?.disableVertexAttribute(obj)
    }

    override fun drawArraysInstanced(obj: GLESObject) {
        val vertexInfo = obj.vertexInfo!!
        val positionIndex = obj.shader!!.positionAttribIndex
        val mode = vertexInfo.primitiveMode.glMode
        val instanceCount = vertexInfo.numOfInstance

        val numOfVertex = vertexInfo.getBuffer(positionIndex)!!.capacity() /
            vertexInfo.getNumOfElements(positionIndex)

        GLES30.glDrawArraysInstanced(mode, 0, numOfVertex, instanceCount)
    }

    override fun drawElementsInstanced(obj: GLESObject) {
        val vertexInfo = obj.vertexInfo!!
        val mode = vertexInfo.primitiveMode.glMode
        val instanceCount = vertexInfo.numOfInstance

        if (obj.useVBO) {
            GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, vertexInfo.indexVBOID)

            val indexBuffer = vertexInfo.indexBuffer!!
            GLES30.glDrawElementsInstanced(
                mode, indexBuffer.capacity(), GLES30.GL_UNSIGNED_SHORT, 0, instanceCount
            )

            GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, 0)
        } else {
            val indexBuffer = vertexInfo.indexBuffer!!
            GLES30.glDrawElementsInstanced(
                mode, indexBuffer.capacity(), GLES30.GL_UNSIGNED_SHORT, indexBuffer, instanceCount
            )
        }
    }
}
