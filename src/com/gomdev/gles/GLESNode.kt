package com.gomdev.gles

open class GLESNode(name: String? = null) : GLESSpatial(name) {
    var listener: GLESNodeListener? = null

    private val children = ArrayList<GLESSpatial>()

    val childList: List<GLESSpatial>
        get() = children

    val numOfChild: Int
        get() = children.size

    fun addChild(spatial: GLESSpatial) {
        children.add(spatial)
        spatial.parent = this
    }

    fun removeChild(spatial: GLESSpatial) {
        children.remove(spatial)
    }

    fun removeAll() {
        children.clear()
    }

    override fun draw(renderer: GLESRenderer) {
        if (!isVisible) {
            return
        }

        val size = children.size
        for (i in 0 until size) {
            children[i].draw(renderer)
        }
    }

    override fun update(applicationTime: Double, parentHasChanged: Boolean) {
        if (!isVisible) {
            return
        }

        if (parentHasChanged) {
            needToUpdate()
        }

        listener?.update(this)

        val hasChanged = isUpdateNeeded
        updateWorldData(applicationTime)

        val size = children.size
        for (i in 0 until size) {
            children[i].update(applicationTime, hasChanged)
        }
    }

    override fun dump() {
        super.dump()

        val size = children.size
        for (i in 0 until size) {
            children[i].dump()
        }
    }
}
