package com.gomdev.gles

open class GLES30Object(name: String? = null) : GLESObject(name) {
    override fun setVertexInfo(vertexInfo: GLESVertexInfo, useVBO: Boolean, useVAO: Boolean) {
        super.setVertexInfo(vertexInfo, useVBO, useVAO)

        // A VAO needs VBOs.
        vaoRequested = useVAO && useVBO
    }

    override val useVAO: Boolean
        get() = vaoRequested

    override val isVAOSetup: Boolean
        get() = vaoReady

    override fun setupVAO(isVAOSetup: Boolean) {
        vaoReady = isVAOSetup
    }
}
