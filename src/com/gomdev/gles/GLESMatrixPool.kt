package com.gomdev.gles

internal object GLESMatrixPool {
    private val matrices = ArrayDeque<FloatArray>()

    fun getMatrix(): FloatArray = matrices.removeLastOrNull() ?: FloatArray(16)

    fun releaseMatrix(matrix: FloatArray) {
        matrices.addLast(matrix)
    }
}
