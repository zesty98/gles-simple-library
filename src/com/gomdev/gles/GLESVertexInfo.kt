package com.gomdev.gles

import android.opengl.GLES20
import android.util.Log
import android.util.SparseArray
import java.nio.Buffer
import java.nio.ShortBuffer

private const val TAG = GLESConfig.TAG + "_GLESVertexInfo"

class GLESVertexInfo {
    enum class PrimitiveMode(internal val glMode: Int) {
        TRIANGLES(GLES20.GL_TRIANGLES),
        TRIANGLE_STRIP(GLES20.GL_TRIANGLE_STRIP),
        TRIANGLE_FAN(GLES20.GL_TRIANGLE_FAN),
        LINES(GLES20.GL_LINES),
        LINE_STRIP(GLES20.GL_LINE_STRIP),
        LINE_LOOP(GLES20.GL_LINE_LOOP),
        POINTS(GLES20.GL_POINTS)
    }

    enum class RenderType {
        DRAW_ELEMENTS,
        DRAW_ARRAYS,
        DRAW_ELEMENTS_INSTANCED,
        DRAW_ARRAYS_INSTANCED
    }

    private class AttributeInfo(
        var buffer: Buffer?,
        val numOfElements: Int
    ) {
        var vboID = -1
    }

    private val attribs = SparseArray<AttributeInfo>()

    var primitiveMode = PrimitiveMode.TRIANGLES
    var renderType = RenderType.DRAW_ELEMENTS

    var numOfVertex = 0
    var numOfInstance = 0

    var useIndex = false
        private set

    var indexBuffer: ShortBuffer? = null
        private set

    var indexVBOID = -1

    var vaoID = -1

    fun setBuffer(index: Int, data: FloatArray, numOfElements: Int) {
        attribs.append(index, AttributeInfo(GLESUtils.makeFloatBuffer(data), numOfElements))
    }

    // Replaces the buffer of an attribute set before with setBuffer(index, data, numOfElements).
    fun setBuffer(index: Int, buffer: Buffer) {
        val attribInfo = findAttrib("setBuffer() index=$index", index) ?: return
        attribInfo.buffer = buffer
    }

    fun getBuffer(index: Int): Buffer? =
        findAttrib("getBuffer() index=$index", index)?.buffer

    fun getNumOfElements(index: Int): Int =
        findAttrib("getNumOfElements() index=$index", index)?.numOfElements ?: 0

    fun setVBOID(index: Int, vboID: Int) {
        val attribInfo = findAttrib("setVBOID() index=$index vboID=$vboID", index) ?: return
        attribInfo.vboID = vboID
    }

    fun getVBOID(index: Int): Int =
        findAttrib("getBuffer() index=$index", index)?.vboID ?: -1

    fun useAttrib(index: Int): Boolean = attribs.get(index) != null

    fun setIndexBuffer(index: ShortArray) {
        indexBuffer = GLESUtils.makeShortBuffer(index)
        useIndex = true
    }

    private fun findAttrib(caller: String, index: Int): AttributeInfo? {
        val attribInfo = attribs.get(index)
        if (attribInfo == null) {
            Log.e(TAG, "$caller attribInfo is null")
            Exception().printStackTrace()
        }
        return attribInfo
    }
}
