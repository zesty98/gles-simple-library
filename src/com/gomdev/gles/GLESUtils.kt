package com.gomdev.gles

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.pm.PackageManager.NameNotFoundException
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.opengl.GLES20
import android.opengl.GLUtils
import android.os.Environment
import android.util.Log
import android.view.View
import android.view.Window
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer

private const val TAG = GLESConfig.TAG + "_GLESUtils"

object GLESUtils {
    private const val NUM_OF_FRAME = 16

    private var dpiConvertUnit = 0f

    private var frameCount = 0
    private var startTick = -1L
    private var totalTime = 0L
    private var fps = 0f

    private var widthPixels = 0f
    private var heightPixels = 0f
    private var titleBarHeight = 0
    private var statusBarHeight = 0

    // A 16x16 transparent bitmap in place of null.
    fun checkAndReplaceBitmap(bitmap: Bitmap?): Bitmap {
        if (bitmap == null) {
            Log.e(TAG, "checkAndReplaceBitmap() Bitmap is null. Replace with transparent bitmap")
            return makeBitmap(16, 16, Bitmap.Config.ARGB_8888, 0)
        }
        return bitmap
    }

    // Call once a frame: logs the frame rate every NUM_OF_FRAME frames.
    fun checkFPS() {
        countFrame()?.let { Log.d(TAG, "checkFPS() fps=$it") }
    }

    // Call once a frame: the frame rate measured over the last NUM_OF_FRAME frames.
    fun getFPS(): Float {
        countFrame()?.let { fps = it }
        return fps
    }

    // Counts a frame; returns the frame rate when NUM_OF_FRAME frames have passed.
    private fun countFrame(): Float? {
        if (startTick < 0L) {
            startTick = System.nanoTime()
            frameCount = 0
            return null
        }

        ++frameCount

        if (frameCount < NUM_OF_FRAME) {
            return null
        }

        val currentTick = System.nanoTime()
        totalTime = currentTick - startTick
        val measured = frameCount.toFloat() * 1000000000 / totalTime

        frameCount = 0
        startTick = currentTick
        totalTime = 0L
        return measured
    }

    fun makeFloatBuffer(array: FloatArray): FloatBuffer {
        val buffer = ByteBuffer
            .allocateDirect(array.size * GLESConfig.FLOAT_SIZE_BYTES)
            .order(ByteOrder.nativeOrder()).asFloatBuffer()
        buffer.put(array).position(0)
        return buffer
    }

    fun makeShortBuffer(array: ShortArray): ShortBuffer {
        val buffer = ByteBuffer
            .allocateDirect(array.size * GLESConfig.SHORT_SIZE_BYTES)
            .order(ByteOrder.nativeOrder()).asShortBuffer()
        buffer.put(array).position(0)
        return buffer
    }

    // The display size is read once and cached.
    fun getWidthPixels(context: Context): Float {
        if (widthPixels == 0f) {
            readDisplaySize(context)
        }
        return widthPixels
    }

    fun getHeightPixels(context: Context): Float {
        if (heightPixels == 0f) {
            readDisplaySize(context)
        }
        return heightPixels
    }

    private fun readDisplaySize(context: Context) {
        val metric = context.resources.displayMetrics
        widthPixels = metric.widthPixels.toFloat()
        heightPixels = metric.heightPixels.toFloat()
    }

    fun getPixelFromDpi(context: Context, dpi: Float): Int = (dpi * getDpiConvertUnit(context)).toInt()

    fun getDpiFromPixel(context: Context, pixel: Int): Float = pixel.toFloat() / getDpiConvertUnit(context)

    private fun getDpiConvertUnit(context: Context): Float {
        if (dpiConvertUnit == 0f) {
            dpiConvertUnit = context.resources.displayMetrics.densityDpi / 160.0f
        }
        return dpiConvertUnit
    }

    fun getPixelsFromPercentage(percentage: Float, total: Float): Float = total * (0.01f * percentage)

    fun makeBitmap(width: Int, height: Int, config: Bitmap.Config, color: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, config)
        val canvas = Canvas(bitmap)
        canvas.drawColor(color)
        canvas.drawBitmap(bitmap, 0.0f, 0.0f, null)
        return bitmap
    }

    fun makeCheckerboard(width: Int, height: Int, unitSize: Int): Bitmap {
        val data = IntArray(width * height)
        for (i in 0 until height) {
            for (j in 0 until width) {
                data[i * width + j] = if ((j and unitSize) == (i and unitSize)) Color.BLACK else Color.WHITE
            }
        }

        return Bitmap.createBitmap(data, width, height, Bitmap.Config.ARGB_8888)
    }

    // "/data/data/<package>/", ending with a separator.
    fun getAppDataPathName(context: Context): String =
        buildString {
            append(Environment.getDataDirectory().absolutePath)
            append(File.separatorChar)
            append("data")
            append(File.separatorChar)
            append(context.packageName)
            append(File.separatorChar)
        }

    fun getAppVersionName(context: Context): String? {
        try {
            return context.packageManager.getPackageInfo(context.packageName, 0).versionName
        } catch (e: NameNotFoundException) {
            e.printStackTrace()
        }

        return null
    }

    fun getShaderBinaryFilePath(context: Context, prefix: String): String =
        getAppDataPathName(context) + prefix + "_" + getAppVersionName(context) + ".dat"

    // Reads a raw resource as UTF-8 text.
    fun getStringFromResource(context: Context, resourceID: Int): String {
        val data = try {
            context.resources.openRawResource(resourceID).use { it.readBytes() }
        } catch (e: IOException) {
            throw Resources.NotFoundException()
        }

        return String(data, Charsets.UTF_8)
    }

    // Uploads mipmap levels 1.. of the bound GL_TEXTURE_2D. src ends up holding the last level.
    fun generateMipmap(src: GLESBitmapInfo) {
        var level = 1

        var width = src.pixelWidth
        var height = src.pixelHeight

        val nextMipmap = GLESBitmapInfo()

        while (width > 1 && height > 1) {
            generateNextMipmap(src, nextMipmap)

            val newWidth = nextMipmap.pixelWidth
            val newHeight = nextMipmap.pixelHeight

            val bitmap = Bitmap.createBitmap(nextMipmap.data!!, newWidth, newHeight, Bitmap.Config.ARGB_8888)
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, level, bitmap, 0)
            bitmap.recycle()

            GLES20.glTexParameterf(
                GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MIN_FILTER,
                GLES20.GL_LINEAR_MIPMAP_LINEAR.toFloat()
            )

            level++

            src.pixelWidth = newWidth
            src.pixelHeight = newHeight
            src.data = nextMipmap.data

            width = newWidth
            height = newHeight
        }
    }

    // Halves src into dst with a 2x2 box filter. Alpha becomes opaque.
    private fun generateNextMipmap(src: GLESBitmapInfo, dst: GLESBitmapInfo) {
        val srcWidth = src.pixelWidth
        val srcData = src.data!!

        val dstWidth = (srcWidth / 2).coerceAtLeast(1)
        val dstHeight = (src.pixelHeight / 2).coerceAtLeast(1)
        val dstData = IntArray(dstWidth * dstHeight)

        val srcIndex = IntArray(4)
        for (y in 0 until dstHeight) {
            for (x in 0 until dstWidth) {
                var r = 0
                var g = 0
                var b = 0

                srcIndex[0] = y * 2 * srcWidth + x * 2
                srcIndex[1] = y * 2 * srcWidth + x * 2 + 1
                srcIndex[2] = (y * 2 + 1) * srcWidth + x * 2
                srcIndex[3] = (y * 2 + 1) * srcWidth + x * 2 + 1

                for (index in srcIndex) {
                    val srcColor = srcData[index]
                    r += (srcColor and 0x00FF0000) shr 16
                    g += (srcColor and 0x0000FF00) shr 8
                    b += srcColor and 0x000000FF
                }

                r /= 4
                g /= 4
                b /= 4

                dstData[y * dstWidth + x] = 0xFF000000.toInt() or (r shl 16) or (g shl 8) or b
            }
        }

        dst.pixelWidth = dstWidth
        dst.pixelHeight = dstHeight
        dst.data = dstData
    }

    // Read once and cached.
    fun getTitleBarHeight(activity: Activity): Int {
        if (titleBarHeight == 0) {
            calcTitleBarAndStatusBarHeight(activity)
        }
        return titleBarHeight
    }

    fun getStatusBarHeight(activity: Activity): Int {
        if (statusBarHeight == 0) {
            calcTitleBarAndStatusBarHeight(activity)
        }
        return statusBarHeight
    }

    private fun calcTitleBarAndStatusBarHeight(activity: Activity) {
        val rect = Rect()
        val window = activity.window
        window.decorView.getWindowVisibleDisplayFrame(rect)
        statusBarHeight = rect.top
        val contentViewTop = window.findViewById<View>(Window.ID_ANDROID_CONTENT).top
        titleBarHeight = contentViewTop - statusBarHeight
    }

    // The highest OpenGL ES version the device supports.
    fun getGLESVersion(context: Context): GLESConfig.Version {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val reqGlEsVersion = am.deviceConfigurationInfo.reqGlEsVersion

        return when {
            reqGlEsVersion >= 0x31000 -> GLESConfig.Version.GLES_31
            reqGlEsVersion >= 0x30000 -> GLESConfig.Version.GLES_30
            reqGlEsVersion >= 0x20000 -> GLESConfig.Version.GLES_20
            else -> GLESConfig.Version.GLES_10
        }
    }

    // Needs a current GL context.
    fun checkGLESExtension(extension: String): Boolean {
        val extensions = " " + GLES20.glGetString(GLES20.GL_EXTENSIONS) + " "
        return extensions.contains(extension)
    }

    // Logs and returns false when glGetError() reports an error.
    fun checkGLError(prefix: String): Boolean {
        val error = GLES20.glGetError()
        if (error != GLES20.GL_NO_ERROR) {
            Log.d(TAG, "checkGLError() $prefix 0x${Integer.toHexString(error)}")
            return false
        }

        return true
    }

    // Draws str at (x, y) on bitmap, filled white first if clearBackground. Returns bitmap.
    fun drawTextToBitmap(
        x: Int,
        y: Int,
        str: String,
        paint: Paint,
        bitmap: Bitmap,
        clearBackground: Boolean = true
    ): Bitmap {
        val canvas = Canvas(bitmap)
        if (clearBackground) {
            bitmap.eraseColor(0xFFFFFFFF.toInt())
        }

        canvas.drawText(str, x.toFloat(), y.toFloat(), paint)

        return bitmap
    }

    // A quad from (left, top) going right and down, as a triangle strip.
    fun makePositionCoord(left: Float, top: Float, width: Float, height: Float): FloatArray {
        val right = left + width
        val bottom = top - height

        return floatArrayOf(
            left, bottom, 0f,
            right, bottom, 0f,
            left, top, 0f,
            right, top, 0f
        )
    }

    fun makeTexCoord(minS: Float, minT: Float, maxS: Float, maxT: Float): FloatArray =
        floatArrayOf(
            minS, maxT,
            maxS, maxT,
            minS, minT,
            maxS, minT
        )
}
