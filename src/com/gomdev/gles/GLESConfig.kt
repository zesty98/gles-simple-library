package com.gomdev.gles

object GLESConfig {
    const val DEBUG = false
    const val TAG = "gomdev"

    enum class Version {
        GLES_10,
        GLES_11,
        GLES_20,
        GLES_30,
        GLES_31
    }

    val DEFAULT_GLES_VERSION = Version.GLES_20

    const val GL_ATC_RGB_AMD = 0x8C92
    const val GL_ATC_RGBA_EXPLICIT_ALPHA_AMD = 0x8C93
    const val GL_ATC_RGBA_INTERPOLATED_ALPHA_AMD = 0x87EE
    const val GL_ETC1_RGB8_OES = 0x8D64
    const val GL_COMPRESSED_RGBA8_ETC2_EAC = 0x9278
    const val GL_COMPRESSED_RGB8_ETC2 = 0x9274
    const val GL_COMPRESSED_RGB8_PUNCHTHROUGH_ALPHA1_ETC2 = 0x9276
    const val GL_COMPRESSED_RGBA_S3TC_DXT1_EXT = 0x83F1
    const val GL_COMPRESSED_RGBA_S3TC_DXT3_EXT = 0x83F2
    const val GL_COMPRESSED_RGBA_S3TC_DXT5_EXT = 0x83F3

    const val POSITION_LOCATION = 0
    const val TEXCOORD_LOCATION = 1
    const val NORMAL_LOCATION = 2
    const val COLOR_LOCATION = 3
    const val POINTSIZE_LOCATION = 4

    const val NUM_OF_VERTEX_ELEMENT = 3
    const val NUM_OF_VERTEX_ELEMENT_WITH_W = 4
    const val NUM_OF_TEXCOORD_ELEMENT = 2
    const val NUM_OF_NORMAL_ELEMENT = 3
    const val NUM_OF_COLOR_ELEMENT = 4
    const val NUM_OF_INDEX_ELEMENT = 6

    const val SHORT_SIZE_BYTES = 2
    const val FLOAT_SIZE_BYTES = 4
}
