package com.gomdev.gles

import android.content.Context
import android.graphics.Bitmap
import android.opengl.GLES20
import android.util.Log

private const val TAG = GLESConfig.TAG + "_GLESShader"
private const val DEBUG = GLESConfig.DEBUG

class GLESShader(private val context: Context) {
    // 0 after a failed link.
    var program: Int = GLES20.glCreateProgram()
        private set

    private val version: GLESConfig.Version

    var vertexShaderSource: String? = null
    var fragmentShaderSource: String? = null

    private var positionIndex = -1
    private var texCoordIndex = -1
    private var colorIndex = -1
    private var normalIndex = -1

    private val uniforms = HashMap<String, Int>()

    private val compileLog = StringBuilder()

    init {
        if (program == 0) {
            Log.e(TAG, "glCreateProgram() error=" + GLES20.glGetError())
            throw IllegalStateException("glCreateProgram() error=" + GLES20.glGetError())
        }

        version = GLESContext.version
    }

    // On OpenGL ES 3.0 the attributes sit at the fixed GLESConfig locations.
    val positionAttribIndex: Int
        get() = if (version == GLESConfig.Version.GLES_30) GLESConfig.POSITION_LOCATION else positionIndex

    val colorAttribIndex: Int
        get() = if (version == GLESConfig.Version.GLES_30) GLESConfig.COLOR_LOCATION else colorIndex

    val normalAttribIndex: Int
        get() = if (version == GLESConfig.Version.GLES_30) GLESConfig.NORMAL_LOCATION else normalIndex

    val texCoordAttribIndex: Int
        get() = if (version == GLESConfig.Version.GLES_30) GLESConfig.TEXCOORD_LOCATION else texCoordIndex

    fun setPositionAttribIndex(attribName: String) {
        positionIndex = GLES20.glGetAttribLocation(program, attribName)
    }

    fun setColorAttribIndex(attribName: String) {
        colorIndex = GLES20.glGetAttribLocation(program, attribName)
    }

    fun setNormalAttribIndex(attribName: String) {
        normalIndex = GLES20.glGetAttribLocation(program, attribName)
    }

    fun setTexCoordAttribIndex(attribName: String) {
        texCoordIndex = GLES20.glGetAttribLocation(program, attribName)
    }

    fun setShaderSource(vertexShaderSource: String, fragmentShaderSource: String) {
        this.vertexShaderSource = vertexShaderSource
        this.fragmentShaderSource = fragmentShaderSource
    }

    fun getAttribLocation(attribName: String): Int = GLES20.glGetAttribLocation(program, attribName)

    fun getUniformLocation(uniformName: String): Int =
        uniforms.getOrPut(uniformName) { GLES20.glGetUniformLocation(program, uniformName) }

    // Compiles and links the sources. On failure GLESContext.shaderErrorLog has the log.
    fun load(): Boolean = compileAndLink()

    // Loads the program binary cached under fileName, or compiles and caches it.
    fun load(fileName: String?): Boolean {
        if (fileName == null) {
            Log.e(TAG, "load() fileName is null")
            return load()
        }

        val filePath = GLESUtils.getShaderBinaryFilePath(context, fileName)

        if (DEBUG) {
            Log.d(TAG, "load() filePath=$filePath")
        }

        if (GLESFileUtils.isExist(filePath)) {
            if (loadProgramBinary(filePath, -1) == 1) {
                if (DEBUG) {
                    Log.d(TAG, "load() loadProgramBinary() success")
                }
                return true
            }

            if (DEBUG) {
                Log.d(TAG, "load() loadProgramBinary() fail")
            }
        } else {
            Log.d(TAG, "load() file is not exist")
        }

        Log.e(TAG, "Link Error file=$filePath Compile again")

        val result = compileAndLink()
        GLESFileUtils.delete(filePath)
        retrieveProgramBinary(filePath)

        return result
    }

    private fun compileAndLink(): Boolean {
        GLESContext.shaderErrorLog = null

        val vertexSource = vertexShaderSource
        val fragmentSource = fragmentShaderSource
        if (vertexSource == null || fragmentSource == null) {
            Log.e(TAG, "compileAndLink() shader source is not set!!!")
            return false
        }

        // Compile both before giving up, so the log has the errors of both.
        val vertexCompiled = setShaderFromString(GLES20.GL_VERTEX_SHADER, vertexSource)
        val fragmentCompiled = setShaderFromString(GLES20.GL_FRAGMENT_SHADER, fragmentSource)

        if (!vertexCompiled || !fragmentCompiled || !linkProgram()) {
            GLESContext.shaderErrorLog = compileLog.toString()
            return false
        }

        return true
    }

    private fun setShaderFromString(shaderType: Int, source: String): Boolean {
        val shader = GLES20.glCreateShader(shaderType)
        if (shader != 0) {
            GLES20.glShaderSource(shader, source)
            GLES20.glCompileShader(shader)

            val compiled = IntArray(1)
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, compiled, 0)
            if (compiled[0] == 0) {
                Log.e(TAG, "Could not compile shader $shaderType:")

                val log = nGetShaderInfoLog(shader)
                Log.e(TAG, log)
                compileLog.append(log)

                GLES20.glDeleteShader(shader)
                return false
            }
        }

        GLES20.glAttachShader(program, shader)

        return true
    }

    fun linkProgram(): Boolean {
        GLES20.glLinkProgram(program)

        val linkStatus = IntArray(1)
        GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, linkStatus, 0)
        if (linkStatus[0] != GLES20.GL_TRUE) {
            Log.e(TAG, "Could not link program: ")

            val log = nGetProgramInfoLog(program)
            Log.e(TAG, log)
            compileLog.append(log)

            GLES20.glDeleteProgram(program)
            program = 0
            return false
        }

        GLES20.glUseProgram(program)

        return true
    }

    // binaryFormat: the value returned by retrieveProgramBinary(), or -1 to use
    // the format of the binary retrieved last in this process.
    fun loadProgramBinary(fileName: String, binaryFormat: Int): Int =
        nLoadProgramBinary(program, binaryFormat, fileName)

    // Returns the binary format to pass to loadProgramBinary(), or 0 on failure.
    fun retrieveProgramBinary(fileName: String): Int = nRetrieveProgramBinary(program, fileName)

    fun useProgram() {
        GLES20.glUseProgram(program)
    }

    fun texSubImage2D(
        target: Int, level: Int, xoffset: Int, yoffset: Int,
        width: Int, height: Int, format: Int, type: Int, offset: Int
    ) {
        nTexSubImage2D(target, level, xoffset, yoffset, width, height, format, type, offset)
    }

    fun mapBufferRange(size: Int) {
        nMapBufferRange(size)
    }

    fun uploadBuffer(bitmap: Bitmap, stride: Int, x: Int, y: Int, width: Int, height: Int) {
        nUploadBuffer(bitmap, stride, x, y, width, height)
    }

    fun unmapBuffer() {
        nUnmapBuffer()
    }

    // Implemented in jni/com_gomdev_gles_GLESShader.cpp (libgomdev.so).
    private external fun nTexSubImage2D(
        target: Int, level: Int, xoffset: Int, yoffset: Int,
        width: Int, height: Int, format: Int, type: Int, offset: Int
    )

    private external fun nMapBufferRange(size: Int)

    private external fun nUploadBuffer(bitmap: Bitmap, stride: Int, x: Int, y: Int, width: Int, height: Int)

    private external fun nUnmapBuffer()

    private external fun nLoadProgramBinary(program: Int, binaryFormat: Int, fileName: String): Int

    private external fun nRetrieveProgramBinary(program: Int, fileName: String): Int

    private external fun nGetShaderInfoLog(shader: Int): String

    private external fun nGetProgramInfoLog(program: Int): String

    companion object {
        init {
            System.loadLibrary("gomdev")
        }
    }
}
