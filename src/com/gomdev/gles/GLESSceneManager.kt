package com.gomdev.gles

class GLESSceneManager private constructor() {
    var rootNode: GLESNode? = null
        private set

    fun createRootNode(name: String): GLESNode {
        val node = GLESNode(name)
        rootNode = node
        return node
    }

    fun createNode(name: String): GLESNode = GLESNode(name)

    fun createObject(name: String): GLESObject =
        when (GLESContext.version) {
            GLESConfig.Version.GLES_30 -> GLES30Object(name)
            else -> GLESObject(name)
        }

    companion object {
        fun createSceneManager(): GLESSceneManager = GLESSceneManager()
    }
}
