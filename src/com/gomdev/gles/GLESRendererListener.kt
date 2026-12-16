package com.gomdev.gles

interface GLESRendererListener {
    fun setupVBO(shader: GLESShader, vertexInfo: GLESVertexInfo)

    fun setupVAO(shader: GLESShader, vertexInfo: GLESVertexInfo)

    fun enableVertexAttribute(obj: GLESObject)

    fun disableVertexAttribute(obj: GLESObject)
}
