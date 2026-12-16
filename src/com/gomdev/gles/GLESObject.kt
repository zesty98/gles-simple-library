package com.gomdev.gles

open class GLESObject(name: String? = null) : GLESSpatial(name) {
    var shader: GLESShader? = null
        private set

    var texture: GLESTexture? = null
        private set

    var camera: GLESCamera? = null
    var glState: GLESGLState? = null
    var listener: GLESObjectListener? = null

    var vertexInfo: GLESVertexInfo? = null
        private set

    var useVBO = true
        private set
    var isVBOSetup = false
        private set

    // Backing state for the VAO; only GLES30Object reports it.
    protected var vaoRequested = false
    protected var vaoReady = false

    open val useVAO: Boolean
        get() = false

    open val isVAOSetup: Boolean
        get() = false

    // Overrides of the three-argument form also run for the short form.
    open fun setVertexInfo(vertexInfo: GLESVertexInfo, useVBO: Boolean = true, useVAO: Boolean = false) {
        this.vertexInfo = vertexInfo
        this.useVBO = useVBO
        vaoRequested = false
        isVBOSetup = false
        vaoReady = false
    }

    fun setupVBO(isVBOSetup: Boolean) {
        this.isVBOSetup = isVBOSetup
    }

    open fun setupVAO(isVAOSetup: Boolean) {
        vaoReady = false
    }

    fun setShader(shader: GLESShader) {
        this.shader = shader
        shader.useProgram()

        getUniformLocations()
    }

    fun setTexture(texture: GLESTexture) {
        this.texture = texture
    }

    fun changeTexture(texture: GLESTexture) {
        this.texture = texture
    }

    protected open fun update() {
    }

    protected open fun getUniformLocations() {
    }

    override fun update(applicationTime: Double, parentHasChanged: Boolean) {
        if (!isVisible) {
            return
        }

        if (parentHasChanged) {
            needToUpdate()
        }

        listener?.update(this)

        updateWorldData(applicationTime)
    }

    override fun draw(renderer: GLESRenderer) {
        if (!isVisible) {
            return
        }

        shader!!.useProgram()

        listener?.apply(this)

        renderer.draw(this)
    }
}
