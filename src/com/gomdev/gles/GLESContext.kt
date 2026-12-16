package com.gomdev.gles

import android.annotation.SuppressLint
import android.content.Context

// Holds only the application context (see context), so no Activity leaks.
@SuppressLint("StaticFieldLeak")
object GLESContext {
    var renderer: GLESRenderer? = null

    var context: Context? = null
        set(value) {
            field = value?.applicationContext
        }

    var version: GLESConfig.Version = GLESConfig.DEFAULT_GLES_VERSION

    var shaderErrorLog: String? = null
}
