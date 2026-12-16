package com.gomdev.gles

import android.util.Log
import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max
import kotlin.math.min

private const val TAG = GLESConfig.TAG + "_GLESDDSDecoder"
private const val DEBUG = GLESConfig.DEBUG

// Four characters packed little-endian, as DDS stores a FourCC.
private fun fourCC(a: Char, b: Char, c: Char, d: Char): Int =
    a.code or (b.code shl 8) or (c.code shl 16) or (d.code shl 24)

private val FOURCC_S3TC_DXT1_RGBA8 = fourCC('D', 'X', 'T', '1')
private val FOURCC_S3TC_DXT3_RGBA8 = fourCC('D', 'X', 'T', '3')
private val FOURCC_S3TC_DXT5_RGBA8 = fourCC('D', 'X', 'T', '5')
private val FOURCC_ATC_RGB8 = fourCC('A', 'T', 'C', ' ')
private val FOURCC_ATC_RGBA8_EXPLICIT = fourCC('A', 'T', 'C', 'A')
private val FOURCC_ATC_RGBA8_INTERPOLATED = fourCC('A', 'T', 'C', 'I')
private val FOURCC_ETC1_RGB8 = fourCC('E', 'T', 'C', '1')
private val FOURCC_ETC2_RGBA8 = fourCC('E', 'T', '2', 'A')
private val FOURCC_ETC2_RGB8 = fourCC('E', 'T', 'C', '2')
private val FOURCC_ETC2_RGB8_A1 = fourCC('E', 'T', '2', 'P')

// Reads the first mip level of a compressed DDS texture.
object GLESDDSDecoder {
    const val DDS_MAGIC_NUMBER = 0x20534444 // 'DDS '
    const val DDS_MAGIC_NUMBER_SIZE = 4
    const val DDS_HEADER_SIZE = 124

    const val DDS_HEADER_WIDTH_OFFSET = 3 * 4
    const val DDS_HEADER_HEIGHT_OFFSET = 2 * 4
    const val DDS_HEADER_ENCODED_SIZE_OFFSET = 4 * 4
    const val PIXELFORMAT_FLAGS_OFFSET = 19 * 4
    const val PIXELFORMAT_FOURCC_OFFSET = 20 * 4

    // null when input is not a DDS file. An unknown FourCC gives internalFormat and blockSize 0.
    @Throws(IOException::class)
    fun decode(input: InputStream): GLESCompressedTextureInfo? {
        val textureInfo = GLESCompressedTextureInfo()

        val ioBuffer = ByteArray(4096)

        if (input.read(ioBuffer, 0, DDS_MAGIC_NUMBER_SIZE) != DDS_MAGIC_NUMBER_SIZE) {
            throw IOException("Unable to read DDS file header.")
        }

        val magicNumBuffer = ByteBuffer.allocateDirect(DDS_MAGIC_NUMBER_SIZE).order(ByteOrder.nativeOrder())
        magicNumBuffer.put(ioBuffer, 0, DDS_MAGIC_NUMBER_SIZE).position(0)

        if (magicNumBuffer.getInt(0) != DDS_MAGIC_NUMBER) {
            Log.e(TAG, "This file is not DDS file")
            return null
        }

        if (input.read(ioBuffer, 0, DDS_HEADER_SIZE) != DDS_HEADER_SIZE) {
            throw IOException("Unable to read DDS file header.")
        }

        val headerBuffer = ByteBuffer.allocateDirect(DDS_HEADER_SIZE).order(ByteOrder.nativeOrder())
        headerBuffer.put(ioBuffer, 0, DDS_HEADER_SIZE).position(0)

        val width = headerBuffer.getInt(DDS_HEADER_WIDTH_OFFSET)
        val height = headerBuffer.getInt(DDS_HEADER_HEIGHT_OFFSET)

        textureInfo.width = width
        textureInfo.height = height

        // The FourCC is read even when the pixel format flags do not mark it
        // (works around files from the Qualcomm tools).
        parseFourCC(headerBuffer.getInt(PIXELFORMAT_FOURCC_OFFSET), textureInfo)

        // The size in the header is not trusted: compute it from 4x4 blocks.
        val encodedSize = max(1, (width + 3) shr 2) * max(1, (height + 3) shr 2) * textureInfo.blockSize

        val dataBuffer = ByteBuffer.allocateDirect(encodedSize).order(ByteOrder.nativeOrder())
        var i = 0
        while (i < encodedSize) {
            val chunkSize = min(ioBuffer.size, encodedSize - i)
            if (input.read(ioBuffer, 0, chunkSize) != chunkSize) {
                throw IOException("Unable to read compressed data.")
            }
            dataBuffer.put(ioBuffer, 0, chunkSize)
            i += chunkSize
        }
        dataBuffer.position(0)

        textureInfo.data = dataBuffer

        return textureInfo
    }

    private fun parseFourCC(fourcc: Int, textureInfo: GLESCompressedTextureInfo) {
        var bytesPerBlock = 0
        var internalFormat = 0

        when (fourcc) {
            FOURCC_S3TC_DXT1_RGBA8 -> {
                internalFormat = GLESConfig.GL_COMPRESSED_RGBA_S3TC_DXT1_EXT
                bytesPerBlock = 8
            }
            FOURCC_S3TC_DXT3_RGBA8 -> {
                internalFormat = GLESConfig.GL_COMPRESSED_RGBA_S3TC_DXT3_EXT
                bytesPerBlock = 16
            }
            FOURCC_S3TC_DXT5_RGBA8 -> {
                internalFormat = GLESConfig.GL_COMPRESSED_RGBA_S3TC_DXT5_EXT
                bytesPerBlock = 16
            }
            FOURCC_ATC_RGB8 -> {
                internalFormat = GLESConfig.GL_ATC_RGB_AMD
                bytesPerBlock = 8
            }
            FOURCC_ATC_RGBA8_EXPLICIT -> {
                internalFormat = GLESConfig.GL_ATC_RGBA_EXPLICIT_ALPHA_AMD
                bytesPerBlock = 16
            }
            FOURCC_ATC_RGBA8_INTERPOLATED -> {
                internalFormat = GLESConfig.GL_ATC_RGBA_INTERPOLATED_ALPHA_AMD
                bytesPerBlock = 16
            }
            FOURCC_ETC1_RGB8 -> {
                internalFormat = GLESConfig.GL_ETC1_RGB8_OES
                bytesPerBlock = 8
            }
            FOURCC_ETC2_RGBA8 -> {
                internalFormat = GLESConfig.GL_COMPRESSED_RGBA8_ETC2_EAC
                bytesPerBlock = 16
            }
            FOURCC_ETC2_RGB8 -> {
                internalFormat = GLESConfig.GL_COMPRESSED_RGB8_ETC2
                bytesPerBlock = 8
            }
            FOURCC_ETC2_RGB8_A1 -> {
                internalFormat = GLESConfig.GL_COMPRESSED_RGB8_PUNCHTHROUGH_ALPHA1_ETC2
                bytesPerBlock = 8
            }
        }

        textureInfo.internalFormat = internalFormat
        textureInfo.blockSize = bytesPerBlock

        if (DEBUG) {
            val first = (fourcc and 0xFF).toChar()
            val second = ((fourcc and 0xFF00) shr 8).toChar()
            val third = ((fourcc and 0xFF0000) shr 16).toChar()
            val forth = ((fourcc and 0xFF000000.toInt()) shr 24).toChar()

            Log.d(TAG, "parseFourCC() first=$first second=$second third=$third forth=$forth")
        }
    }
}
