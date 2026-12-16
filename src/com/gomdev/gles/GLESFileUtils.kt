package com.gomdev.gles

import android.graphics.Bitmap
import android.graphics.Bitmap.CompressFormat
import android.os.Environment
import android.util.Log
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException

private const val TAG = GLESConfig.TAG + "_GLESFileUtils"

// Text is read and written as UTF-8.
object GLESFileUtils {
    fun isExternalStorageWritable(): Boolean =
        Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED

    // Creates the parent directory (one level) if it is missing.
    fun write(path: String, str: String): Boolean {
        File(getParentDirectoryPath(path)).mkdir()

        try {
            FileOutputStream(File(path)).use { fos ->
                val data = str.toByteArray(Charsets.UTF_8)
                fos.write(data, 0, data.size)
            }
        } catch (e: FileNotFoundException) {
            Log.e(TAG, "write() File is not existed!!!")
            e.printStackTrace()
            return false
        } catch (e: IOException) {
            Log.d(TAG, "write() write fails")
            e.printStackTrace()
            return false
        }

        return true
    }

    fun getParentDirectoryPath(path: String): String = path.substring(0, path.lastIndexOf(File.separator))

    // null when the file is missing or cannot be read.
    fun read(path: String): String? {
        try {
            FileInputStream(path).use { fis ->
                val size = fis.available()
                val data = ByteArray(size)
                var length = 0
                while (length < size) {
                    val bytesRead = fis.read(data, length, size - length)
                    if (bytesRead == -1) {
                        break
                    }
                    length += bytesRead
                }
                return String(data, 0, length, Charsets.UTF_8)
            }
        } catch (e: FileNotFoundException) {
            Log.d(TAG, "read() file is not existed!!!")
            e.printStackTrace()
            return null
        } catch (e: IOException) {
            Log.d(TAG, "read() read fails")
            e.printStackTrace()
            return null
        }
    }

    fun isExist(path: String): Boolean = File(path).exists()

    fun delete(path: String) {
        val file = File(path)
        if (file.exists()) {
            file.delete()
        }
    }

    // Saves at quality 100. Returns false when the file cannot be written or encoded.
    fun saveImageFile(path: String, format: CompressFormat, bitmap: Bitmap): Boolean {
        try {
            FileOutputStream(File(path)).use { out ->
                return bitmap.compress(format, 100, out)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return false
    }
}
