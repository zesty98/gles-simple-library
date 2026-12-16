package com.gomdev.gles

import android.opengl.GLES20
import android.util.Log
import com.gomdev.gles.GLESVertexInfo.PrimitiveMode
import com.gomdev.gles.GLESVertexInfo.RenderType

private const val TAG = GLESConfig.TAG + "_GLESMeshUtils"
private const val DEBUG = GLESConfig.DEBUG

// Builds GLESVertexInfo for basic shapes centered on the origin. The color arguments
// fill the color attribute and are used only with useColor.
object GLESMeshUtils {
    fun createTriangle(
        shader: GLESShader,
        width: Float,
        height: Float,
        useNormal: Boolean,
        useTexCoord: Boolean,
        useColor: Boolean,
        useIndex: Boolean,
        red: Float = 1f,
        green: Float = 0f,
        blue: Float = 0f
    ): GLESVertexInfo {
        val right = width * 0.5f
        val left = -right
        val top = height * 0.5f
        val bottom = -top
        val center = 0f
        val z = 0.0f

        val vertexInfo = GLESVertexInfo()

        vertexInfo.setBuffer(
            shader.positionAttribIndex,
            floatArrayOf(
                left, bottom, z,
                right, bottom, z,
                center, top, z
            ),
            3
        )

        if (useTexCoord) {
            vertexInfo.setBuffer(
                shader.texCoordAttribIndex,
                floatArrayOf(
                    0f, 1f,
                    1f, 1f,
                    0.5f, 0f
                ),
                2
            )
        }

        if (useNormal) {
            vertexInfo.setBuffer(shader.normalAttribIndex, repeatValues(3, 0f, 0f, 1f), 3)
        }

        if (useColor) {
            vertexInfo.setBuffer(shader.colorAttribIndex, repeatValues(3, red, green, blue, 1f), 4)
        }

        if (useIndex) {
            vertexInfo.setIndexBuffer(shortArrayOf(0, 1, 2))
            vertexInfo.renderType = RenderType.DRAW_ELEMENTS
        } else {
            vertexInfo.renderType = RenderType.DRAW_ARRAYS
        }
        vertexInfo.primitiveMode = PrimitiveMode.TRIANGLES

        return vertexInfo
    }

    // A grid of triangles; resolution is the number of cells along the longer side, plus 2.
    fun createPlaneMesh(
        shader: GLESShader,
        width: Float,
        height: Float,
        resolution: Int,
        useTexCoord: Boolean,
        useNormal: Boolean
    ): GLESVertexInfo {
        val hResolution = resolution + 2
        val wResolution = if (height > width) {
            (resolution * width / height).toInt() + 2
        } else {
            (resolution * height / width).toInt() + 2
        }

        if (DEBUG) {
            Log.d(TAG, "createMesh() hResolution=$hResolution wResolution=$wResolution")
        }

        val numOfVertics = (wResolution + 1) * (hResolution + 1)

        val vertices = FloatArray(numOfVertics * GLESConfig.NUM_OF_VERTEX_ELEMENT)
        val normal = if (useNormal) FloatArray(numOfVertics * GLESConfig.NUM_OF_NORMAL_ELEMENT) else null
        val texCoord = if (useTexCoord) FloatArray(numOfVertics * GLESConfig.NUM_OF_TEXCOORD_ELEMENT) else null

        val halfWidth = width * 0.5f
        val halfHeight = height * 0.5f

        var vertexIndex = 0
        var texCoordIndex = 0
        var normalIndex = 0
        for (y in 0..hResolution) {
            val normalizedY = y.toFloat() / hResolution
            val yOffset = (1.0f - normalizedY) * height
            for (x in 0..wResolution) {
                val normalizedX = x.toFloat() / wResolution
                val xOffset = normalizedX * width

                vertices[vertexIndex++] = xOffset - halfWidth
                vertices[vertexIndex++] = yOffset - halfHeight
                vertices[vertexIndex++] = 0f

                if (normal != null) {
                    normal[normalIndex++] = 0f
                    normal[normalIndex++] = 0f
                    normal[normalIndex++] = 1f
                }

                if (texCoord != null) {
                    texCoord[texCoordIndex++] = normalizedX
                    texCoord[texCoordIndex++] = normalizedY
                }
            }
        }

        val vertexInfo = GLESVertexInfo()

        vertexInfo.setBuffer(shader.positionAttribIndex, vertices, 3)

        if (texCoord != null) {
            vertexInfo.setBuffer(shader.texCoordAttribIndex, texCoord, 2)
        }

        if (normal != null) {
            vertexInfo.setBuffer(shader.normalAttribIndex, normal, 3)
        }

        val indices = ShortArray(hResolution * wResolution * GLESConfig.NUM_OF_INDEX_ELEMENT)

        var idx = 0
        for (y in 0 until hResolution) {
            val curY = y * (wResolution + 1)
            val belowY = (y + 1) * (wResolution + 1)
            for (x in 0 until wResolution) {
                val curV = curY + x
                val belowV = belowY + x

                indices[idx++] = curV.toShort()
                indices[idx++] = belowV.toShort()
                indices[idx++] = (curV + 1).toShort()

                indices[idx++] = belowV.toShort()
                indices[idx++] = (belowV + 1).toShort()
                indices[idx++] = (curV + 1).toShort()
            }
        }

        vertexInfo.setIndexBuffer(indices)

        vertexInfo.renderType = RenderType.DRAW_ELEMENTS
        vertexInfo.primitiveMode = PrimitiveMode.TRIANGLES

        return vertexInfo
    }

    fun createPlane(
        shader: GLESShader,
        width: Float,
        height: Float,
        useNormal: Boolean,
        useTexCoord: Boolean,
        useColor: Boolean,
        useIndex: Boolean,
        red: Float = 1f,
        green: Float = 0f,
        blue: Float = 0f
    ): GLESVertexInfo =
        createPlane(
            shader, width, height, 0f,
            useNormal, useTexCoord, useColor, useIndex,
            red, green, blue
        )

    // A quad at z = depth: two indexed triangles with useIndex, else a triangle strip.
    fun createPlane(
        shader: GLESShader,
        width: Float,
        height: Float,
        depth: Float,
        useNormal: Boolean,
        useTexCoord: Boolean,
        useColor: Boolean,
        useIndex: Boolean,
        red: Float = 1f,
        green: Float = 0f,
        blue: Float = 0f
    ): GLESVertexInfo {
        val right = width * 0.5f
        val left = -right
        val top = height * 0.5f
        val bottom = -top
        val z = depth

        val vertexInfo = GLESVertexInfo()

        vertexInfo.setBuffer(
            shader.positionAttribIndex,
            floatArrayOf(
                left, bottom, z,
                right, bottom, z,
                left, top, z,
                right, top, z
            ),
            3
        )

        if (useTexCoord) {
            vertexInfo.setBuffer(
                shader.texCoordAttribIndex,
                floatArrayOf(
                    0f, 1f,
                    1f, 1f,
                    0f, 0f,
                    1f, 0f
                ),
                2
            )
        }

        if (useNormal) {
            vertexInfo.setBuffer(shader.normalAttribIndex, repeatValues(4, 0f, 0f, 1f), 3)
        }

        if (useColor) {
            vertexInfo.setBuffer(shader.colorAttribIndex, repeatValues(4, red, green, blue, 1f), 4)
        }

        if (useIndex) {
            vertexInfo.setIndexBuffer(
                shortArrayOf(
                    0, 1, 2,
                    2, 1, 3
                )
            )

            vertexInfo.renderType = RenderType.DRAW_ELEMENTS
            vertexInfo.primitiveMode = PrimitiveMode.TRIANGLES
        } else {
            vertexInfo.renderType = RenderType.DRAW_ARRAYS
            vertexInfo.primitiveMode = PrimitiveMode.TRIANGLE_STRIP
        }

        return vertexInfo
    }

    // The outline of a quad as a line loop. Sets the GL line width to 4.
    fun createPlaneForDebug(
        shader: GLESShader,
        width: Float,
        height: Float,
        useNormal: Boolean,
        useTexCoord: Boolean,
        useColor: Boolean,
        useIndex: Boolean,
        red: Float = 1f,
        green: Float = 0f,
        blue: Float = 0f
    ): GLESVertexInfo {
        val right = width * 0.5f
        val left = -right
        val top = height * 0.5f
        val bottom = -top
        val z = 0.0f

        val vertexInfo = GLESVertexInfo()

        vertexInfo.setBuffer(
            shader.positionAttribIndex,
            floatArrayOf(
                left, bottom, z,
                right, bottom, z,
                right, top, z,
                left, top, z
            ),
            3
        )

        if (useTexCoord) {
            vertexInfo.setBuffer(
                shader.texCoordAttribIndex,
                floatArrayOf(
                    0f, 1f,
                    1f, 1f,
                    1f, 0f,
                    0f, 0f
                ),
                2
            )
        }

        if (useNormal) {
            vertexInfo.setBuffer(shader.normalAttribIndex, repeatValues(4, 0f, 0f, 1f), 3)
        }

        if (useColor) {
            vertexInfo.setBuffer(shader.colorAttribIndex, repeatValues(4, red, green, blue, 1f), 4)
        }

        GLES20.glLineWidth(4.0f)

        if (useIndex) {
            vertexInfo.setIndexBuffer(shortArrayOf(0, 1, 2, 3))
            vertexInfo.renderType = RenderType.DRAW_ELEMENTS
        } else {
            vertexInfo.renderType = RenderType.DRAW_ARRAYS
        }
        vertexInfo.primitiveMode = PrimitiveMode.LINE_LOOP

        return vertexInfo
    }

    // Each face has its own four vertices, so normals, texture coordinates and colors are per face.
    fun createCube(
        shader: GLESShader,
        cubeSize: Float,
        useNormal: Boolean,
        useTexCoord: Boolean,
        useColor: Boolean
    ): GLESVertexInfo {
        val half = cubeSize * 0.5f

        val vertex = floatArrayOf(
            // front
            -half, -half, half,
            half, -half, half,
            half, half, half,
            -half, half, half,

            // left
            -half, -half, -half,
            -half, -half, half,
            -half, half, half,
            -half, half, -half,

            // back
            half, -half, -half,
            -half, -half, -half,
            -half, half, -half,
            half, half, -half,

            // right
            half, -half, half,
            half, -half, -half,
            half, half, -half,
            half, half, half,

            // top
            -half, half, half,
            half, half, half,
            half, half, -half,
            -half, half, -half,

            // bottom
            -half, -half, -half,
            half, -half, -half,
            half, -half, half,
            -half, -half, half
        )

        val vertexInfo = GLESVertexInfo()

        vertexInfo.setBuffer(shader.positionAttribIndex, vertex, 3)

        vertexInfo.setIndexBuffer(
            shortArrayOf(
                0, 1, 3, 1, 2, 3,
                4, 5, 7, 5, 6, 7,
                8, 9, 11, 9, 10, 11,
                12, 13, 15, 13, 14, 15,
                16, 17, 19, 17, 18, 19,
                20, 21, 23, 21, 22, 23
            )
        )

        if (useNormal) {
            val normal = repeatValues(4, 0f, 0f, 1f) + // front
                repeatValues(4, -1f, 0f, 0f) + // left
                repeatValues(4, 0f, 0f, -1f) + // back
                repeatValues(4, 1f, 0f, 0f) + // right
                repeatValues(4, 0f, 1f, 0f) + // top
                repeatValues(4, 0f, -1f, 0f) // bottom

            vertexInfo.setBuffer(shader.normalAttribIndex, normal, 3)
        }

        if (useTexCoord) {
            // The same corners on every face.
            val texCoord = repeatValues(
                6,
                0.0f, 1.0f,
                1.0f, 1.0f,
                1.0f, 0.0f,
                0.0f, 0.0f
            )

            vertexInfo.setBuffer(shader.texCoordAttribIndex, texCoord, 2)
        }

        if (useColor) {
            val color = repeatValues(4, 0f, 0f, 1f, 1f) + // front
                repeatValues(4, 1f, 1f, 0f, 1f) + // left
                repeatValues(4, 0f, 1f, 1f, 1f) + // back
                repeatValues(4, 1f, 0f, 1f, 1f) + // right
                repeatValues(4, 0f, 1f, 0f, 1f) + // top
                repeatValues(4, 1f, 0f, 0f, 1f) // bottom

            vertexInfo.setBuffer(shader.colorAttribIndex, color, 4)
        }

        vertexInfo.renderType = RenderType.DRAW_ELEMENTS
        vertexInfo.primitiveMode = PrimitiveMode.TRIANGLES

        return vertexInfo
    }

    // A UV sphere: numOfVerticalLine rings from pole to pole, numOfHorizontalLine segments around.
    fun createSphere(
        shader: GLESShader,
        radius: Float,
        numOfVerticalLine: Int,
        numOfHorizontalLine: Int,
        useTexCoord: Boolean,
        useNormal: Boolean,
        useColor: Boolean,
        r: Float = 1f,
        g: Float = 0f,
        b: Float = 0f,
        a: Float = 1f
    ): GLESVertexInfo {
        val vertexInfo = GLESVertexInfo()

        val numOfRing = numOfVerticalLine - 1
        val numOfSegment = numOfHorizontalLine

        val numOfVertex = (numOfRing + 1) * (numOfSegment + 1)
        val vertices = FloatArray(numOfVertex * 3)
        val normal = FloatArray(numOfVertex * 3)
        val color = FloatArray(numOfVertex * 4)
        val texCoord = FloatArray(numOfVertex * 2)

        for (i in 0..numOfRing) {
            val theta = Math.PI * (i / numOfRing.toDouble())
            val sinTheta = Math.sin(theta)
            val cosTheta = Math.cos(theta)

            val vertexStride = i * (numOfSegment + 1) * 3
            val normalStride = i * (numOfSegment + 1) * 3
            val colorStride = i * (numOfSegment + 1) * 4
            val texCoordStride = i * (numOfSegment + 1) * 2

            for (k in 0..numOfSegment) {
                val j = numOfSegment - k
                val phi = 2 * Math.PI * (j / numOfSegment.toDouble())
                val sinPhi = Math.sin(phi)
                val cosPhi = Math.cos(phi)

                val normalX = (cosPhi * sinTheta).toFloat()
                val normalY = cosTheta.toFloat()
                val normalZ = (sinPhi * sinTheta).toFloat()

                normal[normalStride + k * 3 + 0] = normalX
                normal[normalStride + k * 3 + 1] = normalY
                normal[normalStride + k * 3 + 2] = normalZ

                vertices[vertexStride + k * 3 + 0] = normalX * radius
                vertices[vertexStride + k * 3 + 1] = normalY * radius
                vertices[vertexStride + k * 3 + 2] = normalZ * radius

                color[colorStride + k * 4 + 0] = r
                color[colorStride + k * 4 + 1] = g
                color[colorStride + k * 4 + 2] = b
                color[colorStride + k * 4 + 3] = a

                texCoord[texCoordStride + k * 2 + 0] = (1 - j / numOfSegment.toDouble()).toFloat()
                texCoord[texCoordStride + k * 2 + 1] = (i / numOfRing.toDouble()).toFloat()
            }
        }

        vertexInfo.setBuffer(shader.positionAttribIndex, vertices, 3)

        if (useNormal) {
            vertexInfo.setBuffer(shader.normalAttribIndex, normal, 3)
        }

        if (useTexCoord) {
            vertexInfo.setBuffer(shader.texCoordAttribIndex, texCoord, 2)
        }

        if (useColor) {
            vertexInfo.setBuffer(shader.colorAttribIndex, color, 4)
        }

        val indices = ShortArray(numOfRing * numOfSegment * 6)

        for (i in 0 until numOfRing) {
            val stride = i * numOfSegment * 6
            for (j in 0 until numOfSegment) {
                val first = (i * (numOfSegment + 1) + j).toShort()
                val second = (first + numOfSegment + 1).toShort()

                indices[stride + j * 6 + 0] = first
                indices[stride + j * 6 + 1] = second
                indices[stride + j * 6 + 2] = (first + 1).toShort()

                indices[stride + j * 6 + 3] = second
                indices[stride + j * 6 + 4] = (second + 1).toShort()
                indices[stride + j * 6 + 5] = (first + 1).toShort()
            }
        }

        vertexInfo.setIndexBuffer(indices)

        vertexInfo.renderType = RenderType.DRAW_ELEMENTS
        vertexInfo.primitiveMode = PrimitiveMode.TRIANGLES

        return vertexInfo
    }

    // values repeated count times.
    private fun repeatValues(count: Int, vararg values: Float): FloatArray =
        FloatArray(count * values.size) { values[it % values.size] }
}
