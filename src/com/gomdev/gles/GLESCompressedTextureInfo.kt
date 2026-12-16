package com.gomdev.gles

import java.nio.ByteBuffer

class GLESCompressedTextureInfo {
    var width = 0
    var height = 0
    var internalFormat = 0
    var blockSize = 0
    var data: ByteBuffer? = null
}
